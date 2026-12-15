package cc.toolcrate.lyceum.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cc.toolcrate.lyceum.data.drafts.Draft
import cc.toolcrate.lyceum.data.drafts.DraftStore
import cc.toolcrate.lyceum.data.repo.EntryRepository
import cc.toolcrate.lyceum.data.repo.PromptRepository
import cc.toolcrate.lyceum.domain.Entry
import cc.toolcrate.lyceum.domain.GoalRef
import cc.toolcrate.lyceum.domain.Mood
import cc.toolcrate.lyceum.domain.QuoteChooser
import cc.toolcrate.lyceum.domain.Tags
import cc.toolcrate.lyceum.quotes.Quote
import cc.toolcrate.lyceum.stagira.PendingGoal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import cc.toolcrate.lyceum.widget.TodayWidgets
import javax.inject.Inject

data class EditorState(
    val date: LocalDate,
    val today: LocalDate,
    val loaded: Boolean = false,
    val existing: Boolean = false,
    val prompt: String = "",
    val body: String = "",
    val mood: Mood? = null,
    val learned: String = "",
    val tags: List<String> = emptyList(),
    val tagInput: String = "",
    val goal: GoalRef? = null,
    val dirty: Boolean = false,
    val saving: Boolean = false,
    /** Set after a save: the passage to show. */
    val quote: Quote? = null,
) {
    val canSave: Boolean get() = loaded && !saving && (body.isNotBlank() || learned.isNotBlank())
}

@OptIn(FlowPreview::class)
@HiltViewModel
class EditorViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val entries: EntryRepository,
    private val prompts: PromptRepository,
    private val pendingGoal: PendingGoal,
    private val widgets: TodayWidgets,
    private val drafts: DraftStore,
    clock: Clock,
) : ViewModel() {
    private val today = LocalDate.now(clock)

    /**
     * The day this page belongs to. Kept in the saved state, so a page begun before midnight is still
     * that day's page when Android recreates the app after midnight.
     */
    private val date: LocalDate = (savedState.get<String>("date")?.let(LocalDate::parse) ?: today)
        .also { savedState["date"] = it.toString() }

    private val _state = MutableStateFlow(EditorState(date = date, today = today))
    val state: StateFlow<EditorState> = _state.asStateFlow()

    /** Tags used before, most used first, for one-tap adding. */
    val knownTags: StateFlow<List<String>> = entries.observeTags()
        .map { list -> list.map { it.name } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            val existing = entries.get(date)
            val prompt = existing?.prompt ?: prompts.observeToday(date).first()
            // A draft from this run of the app (Android stopped it in the background) is the newest;
            // otherwise one left on disk (the app was swiped away, crashed, or the phone restarted).
            val draft = savedDraft() ?: diskDraft(existing)
            _state.update {
                val loaded = if (existing == null) it.copy(loaded = true, prompt = prompt)
                else it.copy(
                    loaded = true, existing = true, prompt = prompt, body = existing.body, mood = existing.mood,
                    learned = existing.learned.orEmpty(), tags = existing.tags, goal = existing.goal,
                )
                if (draft != null) loaded.withDraft(draft) else loaded
            }
            // From here on, unsaved changes are kept in the saved state, so a page half-written when
            // Android stops the app in the background is still there when it comes back.
            _state.collect { keepDraft(it) }
        }
        // ...and on disk, a moment after typing pauses, so they outlive the app being closed.
        viewModelScope.launch {
            _state.filter { it.loaded && !it.saving }
                .map { if (it.dirty) it.toDraft() else null }
                .distinctUntilChanged()
                .debounce(DRAFT_DELAY_MS)
                .collect { draft ->
                    if (draft == null) {
                        withContext(NonCancellable) { drafts.clear(date) }
                    } else if (!writeIfCurrent(draft)) {
                        // A temporary storage failure must not stop later edits being saved.
                        delay(DRAFT_DELAY_MS)
                        writeIfCurrent(draft)
                    }
                }
        }
        // A goal handed over by Stagira opens on today's page, ready to keep or remove.
        if (date == today) {
            viewModelScope.launch {
                pendingGoal.goal.collect { goal ->
                    if (goal != null) {
                        _state.update { it.copy(goal = goal, dirty = true) }
                        pendingGoal.consume()
                    }
                }
            }
        }
    }

    /** Skip stale work, especially a retry after Save or Leave. */
    private suspend fun writeIfCurrent(draft: Draft): Boolean {
        val current = state.value
        if (!current.dirty || current.saving || current.toDraft() != draft) return true
        return withContext(NonCancellable) { drafts.put(date, draft) }
    }

    private fun keepDraft(s: EditorState) {
        if (!s.loaded) return
        if (!s.dirty) {
            DRAFT_KEYS.forEach { savedState.remove<Any>(it) }
            return
        }
        savedState[K_BODY] = s.body
        savedState[K_LEARNED] = s.learned
        savedState[K_MOOD] = s.mood?.value ?: 0
        savedState[K_TAGS] = ArrayList(s.tags)
        savedState[K_GOAL_ID] = s.goal?.id
        savedState[K_GOAL_TITLE] = s.goal?.title
    }

    /** The draft kept in the saved state, if there is one. */
    private fun savedDraft(): Draft? {
        val body = savedState.get<String>(K_BODY) ?: return null
        val goalId = savedState.get<String>(K_GOAL_ID)
        return Draft(
            body = body,
            learned = savedState.get<String>(K_LEARNED).orEmpty(),
            mood = Mood.of(savedState.get<Int>(K_MOOD)),
            tags = savedState.get<ArrayList<String>>(K_TAGS).orEmpty(),
            goal = goalId?.let { GoalRef(it, savedState.get<String>(K_GOAL_TITLE).orEmpty()) },
        )
    }

    /** A draft left on disk, unless it only repeats the page as saved (the app stopped just after saving). */
    private suspend fun diskDraft(existing: Entry?): Draft? {
        val draft = drafts.get(date) ?: return null
        val saved = existing?.let { Draft(it.body, it.learned.orEmpty(), it.mood, it.tags, it.goal) }
        if (saved != null && saved.sameAs(draft)) {
            drafts.clear(date)
            return null
        }
        return draft
    }

    private fun Draft.sameAs(other: Draft) =
        body.trimEnd() == other.body.trimEnd() && learned.trim() == other.learned.trim() && mood == other.mood &&
            Tags.normalize(tags) == Tags.normalize(other.tags) && goal == other.goal

    private fun EditorState.withDraft(d: Draft) =
        copy(body = d.body, learned = d.learned, mood = d.mood, tags = d.tags, goal = d.goal, dirty = true)

    private fun EditorState.toDraft() = Draft(body, learned, mood, tags, goal)

    /** Leaving without saving: the changes are let go, here and on disk. */
    fun discard() {
        _state.update { it.copy(dirty = false) }
        viewModelScope.launch { withContext(NonCancellable) { drafts.clear(date) } }
    }

    private companion object {
        const val K_BODY = "draft_body"
        const val K_LEARNED = "draft_learned"
        const val K_MOOD = "draft_mood"
        const val K_TAGS = "draft_tags"
        const val K_GOAL_ID = "draft_goal_id"
        const val K_GOAL_TITLE = "draft_goal_title"
        const val DRAFT_DELAY_MS = 400L
        val DRAFT_KEYS = listOf(K_BODY, K_LEARNED, K_MOOD, K_TAGS, K_GOAL_ID, K_GOAL_TITLE)
    }

    fun setBody(text: String) = _state.update { it.copy(body = text, dirty = true) }
    fun setLearned(text: String) = _state.update { it.copy(learned = text.replace('\n', ' '), dirty = true) }
    fun toggleMood(mood: Mood) = _state.update { it.copy(mood = if (it.mood == mood) null else mood, dirty = true) }
    fun setTagInput(text: String) {
        // A comma or Enter finishes a tag.
        if (text.endsWith(",") || text.endsWith("\n")) addTag(text.dropLast(1)) else _state.update { it.copy(tagInput = text) }
    }
    fun addTag(raw: String = state.value.tagInput) = _state.update {
        val name = Tags.clean(raw)
        if (name == null) it.copy(tagInput = "")
        else it.copy(tags = Tags.normalize(it.tags + name), tagInput = "", dirty = true)
    }
    fun removeTag(name: String) = _state.update { it.copy(tags = it.tags - name, dirty = true) }
    fun setGoal(goal: GoalRef?) = _state.update { it.copy(goal = goal, dirty = true) }

    fun save() {
        val s = state.value
        if (!s.canSave) return
        val tags = if (s.tagInput.isNotBlank()) Tags.normalize(s.tags + s.tagInput) else s.tags
        _state.update { it.copy(saving = true, tags = tags, tagInput = "") }
        viewModelScope.launch {
            // Once begun, a save finishes even if the screen is closed at that moment.
            val saved = withContext(NonCancellable) {
                entries.save(
                    Entry(
                        date = s.date, prompt = s.prompt, body = s.body.trimEnd(), mood = s.mood,
                        learned = s.learned.trim().ifEmpty { null }, tags = tags, goal = s.goal,
                    ),
                ).also { drafts.clear(s.date) }
            }
            _state.update { it.copy(saving = false, existing = true, dirty = false, quote = QuoteChooser.choose(saved)) }
            widgets.refresh()
        }
    }

    fun dismissQuote() = _state.update { it.copy(quote = null) }
}
