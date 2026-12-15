package cc.toolcrate.lyceum.ui

import cc.toolcrate.lyceum.widget.TodayWidgets
import androidx.test.core.app.ApplicationProvider
import android.os.Looper
import androidx.lifecycle.SavedStateHandle
import cc.toolcrate.lyceum.TestClock
import cc.toolcrate.lyceum.data.DbTest
import cc.toolcrate.lyceum.data.repo.EntryRepository
import cc.toolcrate.lyceum.data.repo.PromptRepository
import cc.toolcrate.lyceum.domain.GoalRef
import cc.toolcrate.lyceum.domain.Mood
import cc.toolcrate.lyceum.stagira.PendingGoal
import cc.toolcrate.lyceum.ui.editor.EditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import cc.toolcrate.lyceum.data.drafts.DraftStore
import cc.toolcrate.lyceum.domain.Entry
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * A half-written page survives Android stopping the app in the background, the app being closed
 * (the draft on disk), and midnight.
 */
@RunWith(RobolectricTestRunner::class)
class EditorDraftTest : DbTest() {
    private val clock = TestClock(Instant.parse("2026-11-19T20:00:00Z"), ZoneOffset.UTC)

    private val draftDir = Files.createTempDirectory("drafts").toFile()
    private val drafts = DraftStore(draftDir)

    private fun editor(saved: SavedStateHandle, at: TestClock = clock) =
        EditorViewModel(saved, EntryRepository(db, at), PromptRepository(db), PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()), drafts, at)

    private fun settle(until: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000
        while (!until()) {
            check(System.currentTimeMillis() < deadline) { "timed out" }
            // Moves the main looper's clock too, so the short pause before a draft is written passes.
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            Thread.sleep(10)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun aFailedWriteRetriesWithoutAnotherKeystroke() {
        val day = LocalDate.now(clock)
        val saved = SavedStateHandle()
        val vm = editor(saved)
        settle { vm.state.value.loaded }
        // Opening a directory as a file fails. Cleanup removes it before the retry.
        val obstruction = draftDir.resolve("$day.json.tmp")
        assertTrue(obstruction.mkdir())
        vm.setBody("Still here")
        settle { !obstruction.exists() }
        assertEquals("Still here", saved.get<String>("draft_body"))
        settle { runBlocking { drafts.get(day) }?.body == "Still here" }
        assertTrue(vm.state.value.dirty)
    }

    @Test
    fun leavingDuringARetryDoesNotRestoreTheDiscardedPage() {
        val day = LocalDate.now(clock)
        val vm = editor(SavedStateHandle())
        settle { vm.state.value.loaded }
        val obstruction = draftDir.resolve("$day.json.tmp")
        assertTrue(obstruction.mkdir())
        vm.setBody("Let this go")
        settle { !obstruction.exists() }
        vm.discard()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(600))
        assertNull(runBlocking { drafts.get(day) })
    }

    @Test
    fun anUnsavedDraftComesBackAfterTheProcessIsRecreated() {
        val saved = SavedStateHandle()
        val first = editor(saved)
        settle { first.state.value.loaded }
        first.setBody("Half a thought")
        first.toggleMood(Mood.Low)
        first.setLearned("Rest")
        first.addTag("night")
        first.setGoal(GoalRef("g1", "Sleep earlier"))
        settle { saved.get<String>("draft_body") == "Half a thought" && saved.get<String>("draft_goal_id") != null }

        // Android keeps only the saved state; the view model is built anew.
        val second = editor(SavedStateHandle(saved.keys().associateWith { saved.get<Any>(it) }))
        settle { second.state.value.loaded }
        val s = second.state.value
        assertEquals("Half a thought", s.body)
        assertEquals(Mood.Low, s.mood)
        assertEquals("Rest", s.learned)
        assertEquals(listOf("night"), s.tags)
        assertEquals(GoalRef("g1", "Sleep earlier"), s.goal)
        assertTrue(s.dirty)
    }

    @Test
    fun savingClearsTheDraft() {
        val saved = SavedStateHandle()
        val vm = editor(saved)
        settle { vm.state.value.loaded }
        vm.setBody("Done for today")
        settle { saved.get<String>("draft_body") != null }
        vm.save()
        settle { vm.state.value.quote != null }
        settle { saved.get<String>("draft_body") == null }
        assertNull(saved.get<String>("draft_body"))
        assertFalse(vm.state.value.dirty)
    }

    @Test
    fun aDraftOnDiskComesBackAfterTheAppWasClosed() {
        val first = editor(SavedStateHandle())
        settle { first.state.value.loaded }
        first.setBody("Written on the bus")
        first.toggleMood(Mood.Good)
        first.addTag("travel")
        settle { runBlocking { drafts.get(LocalDate.of(2026, 11, 19)) }?.body == "Written on the bus" }

        // Swiped away: nothing of the saved state is left, only what is on disk.
        val second = editor(SavedStateHandle())
        settle { second.state.value.loaded }
        val s = second.state.value
        assertEquals("Written on the bus", s.body)
        assertEquals(Mood.Good, s.mood)
        assertEquals(listOf("travel"), s.tags)
        assertTrue(s.dirty)
    }

    @Test
    fun savingRemovesTheDraftOnDisk() {
        val vm = editor(SavedStateHandle())
        settle { vm.state.value.loaded }
        vm.setBody("Kept")
        settle { runBlocking { drafts.get(LocalDate.of(2026, 11, 19)) } != null }
        vm.save()
        settle { vm.state.value.quote != null }
        settle { runBlocking { drafts.get(LocalDate.of(2026, 11, 19)) } == null }

        val again = editor(SavedStateHandle())
        settle { again.state.value.loaded }
        assertEquals("Kept", again.state.value.body)
        assertFalse(again.state.value.dirty)
    }

    @Test
    fun leavingWithoutSavingLetsTheDraftGo() {
        val vm = editor(SavedStateHandle(mapOf("date" to "2026-11-10")))
        settle { vm.state.value.loaded }
        vm.setBody("Not this after all")
        settle { runBlocking { drafts.get(LocalDate.of(2026, 11, 10)) } != null }
        vm.discard()
        settle { runBlocking { drafts.get(LocalDate.of(2026, 11, 10)) } == null }
        assertFalse(vm.state.value.dirty)
    }

    @Test
    fun aDraftThatOnlyRepeatsTheSavedPageIsDropped() {
        val day = LocalDate.of(2026, 11, 18)
        runBlocking {
            EntryRepository(db, clock).save(Entry(day, "Prompt", "Already saved", Mood.Even, null, listOf("home")))
            drafts.put(day, cc.toolcrate.lyceum.data.drafts.Draft("Already saved\n", "", Mood.Even, listOf("home")))
        }
        val vm = editor(SavedStateHandle(mapOf("date" to day.toString())))
        settle { vm.state.value.loaded }
        assertFalse(vm.state.value.dirty)
        settle { runBlocking { drafts.get(day) } == null }
    }

    @Test
    fun aPageBegunBeforeMidnightKeepsItsDay() {
        val saved = SavedStateHandle()
        val evening = editor(saved)
        settle { evening.state.value.loaded }
        evening.setBody("Late thoughts")
        settle { saved.get<String>("draft_body") != null }

        // Android recreates the app after midnight.
        val after = TestClock(Instant.parse("2026-11-20T00:30:00Z"), ZoneOffset.UTC)
        val vm = editor(SavedStateHandle(saved.keys().associateWith { saved.get<Any>(it) }), after)
        settle { vm.state.value.loaded }
        assertEquals(LocalDate.of(2026, 11, 19), vm.state.value.date)
        assertEquals("Late thoughts", vm.state.value.body)
    }
}
