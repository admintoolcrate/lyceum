package cc.toolcrate.lyceum.ui.editor

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import cc.toolcrate.lyceum.ui.components.animationsOff
import cc.toolcrate.lyceum.ui.components.PassageLine
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cc.toolcrate.lyceum.domain.GoalRef
import cc.toolcrate.lyceum.domain.Mood
import cc.toolcrate.lyceum.ui.components.Gap
import cc.toolcrate.lyceum.ui.components.Hairline
import cc.toolcrate.lyceum.ui.components.AppHeader
import cc.toolcrate.lyceum.ui.components.LyceumIdentity
import androidx.compose.ui.unit.sp
import cc.toolcrate.lyceum.ui.theme.ButtonLabel
import cc.toolcrate.lyceum.ui.theme.PageStyle
import cc.toolcrate.lyceum.ui.theme.ScreenTitle
import cc.toolcrate.lyceum.ui.theme.capped
import androidx.compose.ui.semantics.heading
import cc.toolcrate.lyceum.ui.components.LyceumTopBar
import cc.toolcrate.lyceum.ui.components.PageColumn
import cc.toolcrate.lyceum.ui.components.PaperChip
import cc.toolcrate.lyceum.ui.components.SectionLabel
import cc.toolcrate.lyceum.ui.components.long
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import cc.toolcrate.lyceum.ui.theme.PassageStyle

/**
 * Writes or edits one day's page. On the Today tab [onBack] is null and Settings sits in the top bar;
 * opened for a past day it has a back arrow and returns once the quote is dismissed.
 */
@Composable
fun EditorScreen(
    onBack: (() -> Unit)?,
    onOpenSettings: () -> Unit,
    goalSlot: @Composable (goal: GoalRef?, onPick: (GoalRef?) -> Unit) -> Unit = { goal, onPick -> GoalChip(goal, onPick) },
    viewModel: EditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val known by viewModel.knownTags.collectAsStateWithLifecycle()
    val paper = LyceumTheme.paper
    var confirmLeave by remember { mutableStateOf(false) }
    // Leaving a past page with changes not yet saved asks first; Today keeps its draft while you look around.
    val back: (() -> Unit)? = onBack?.let { leave -> { if (state.dirty) confirmLeave = true else leave() } }
    BackHandler(enabled = onBack != null && state.dirty) { confirmLeave = true }

    Column(Modifier.fillMaxSize()) {
        // Today starts with the family's header row: the mark and name, Settings
        // (docs/family-look.md, "The header and the opening"); the screen title comes under it.
        if (onBack == null) {
            AppHeader(LyceumIdentity) {
                IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, "Settings") }
            }
        } else {
            LyceumTopBar(title = "Edit page", onBack = back)
        }
        PageColumn(Modifier.imePadding()) {
            if (onBack == null) {
                Text("Today", Modifier.semantics { heading() }, style = ScreenTitle.capped(), color = paper.ink)
            } else {
                Text(state.date.long(state.today), style = MaterialTheme.typography.headlineSmall, color = paper.ink)
            }
            Gap(16)
            // Kept: the page has just been kept and not touched since. The words step back to
            // muted, a hairline draws and the passage answers below (docs/family-look.md,
            // "Each app's own"): 200 ms, no bounce, at once when the phone's animations are off.
            val kept = state.quote != null && !state.dirty
            val still = animationsOff()
            val words by animateColorAsState(
                if (kept) paper.muted else paper.ink,
                if (still) snap() else tween(KEEP_MILLIS, easing = FastOutSlowInEasing),
                label = "words",
            )
            val pageField: @Composable () -> Unit = {
                Gap(16)
                OutlinedTextField(
                    value = state.body,
                    onValueChange = viewModel::setBody,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp).semantics { contentDescription = "The page" },
                    shape = MaterialTheme.shapes.medium,
                    placeholder = { Text("A few lines are plenty.", style = PageStyle, color = paper.muted) },
                    textStyle = PageStyle.copy(color = words),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = paperFieldColors(),
                )
            }
            if (onBack == null) {
                PageMargin(state.date, state.body) {
                    Text(state.prompt, style = PassageStyle.copy(fontSize = 28.sp, lineHeight = 34.sp), color = paper.ink)
                    pageField()
                }
            } else {
                PassageLine { Text(state.prompt, style = PassageStyle, color = paper.ink) }
                pageField()
            }
            Gap(28)
            SectionLabel("Mood · optional")
            Gap(8)
            MoodRow(state.mood, viewModel::toggleMood)
            Gap(24)
            SectionLabel("One thing I learned · optional")
            Gap(8)
            OutlinedTextField(
                shape = MaterialTheme.shapes.medium,
                value = state.learned,
                onValueChange = viewModel::setLearned,
                // Named for TalkBack, since the hint disappears once something is typed.
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "One thing I learned" },
                singleLine = true,
                placeholder = { Text("In a line", color = paper.muted) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = words),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                colors = paperFieldColors(),
            )
            Gap(24)
            SectionLabel("Tags · optional")
            Gap(8)
            TagEditor(
                tags = state.tags,
                input = state.tagInput,
                suggestions = known.filter { k -> state.tags.none { it.equals(k, ignoreCase = true) } }.take(8),
                onInput = viewModel::setTagInput,
                onAdd = { viewModel.addTag(it) },
                onRemove = viewModel::removeTag,
            )
            Gap(20)
            goalSlot(state.goal, viewModel::setGoal)
            Gap(28)
            Hairline()
            Gap(16)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    shape = MaterialTheme.shapes.medium,
                    onClick = viewModel::save,
                    enabled = state.canSave && (state.dirty || !state.existing),
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = paper.accent, contentColor = paper.onAccent),
                ) { Text("Keep this page", style = ButtonLabel) }
                if (state.existing && !state.dirty) {
                    Text("Kept.", Modifier.padding(start = 16.dp), style = MaterialTheme.typography.bodyMedium, color = paper.muted)
                }
            }
            Gap(24)
            KeptPassage(
                quote = state.quote,
                shown = kept,
                motion = if (still) snap() else tween(KEEP_MILLIS, easing = FastOutSlowInEasing),
                // A past day's page closes once its passage is read; Today's passage stays.
                onDone = onBack?.let { leave -> { viewModel.dismissQuote(); leave() } },
            )
            Gap(40)
        }
    }

    if (confirmLeave && onBack != null) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text("Leave without saving?") },
            text = { Text("Your changes to this page haven't been saved.") },
            confirmButton = { TextButton(onClick = { confirmLeave = false; viewModel.discard(); onBack() }) { Text("Leave") } },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Keep writing") } },
            containerColor = paper.card,
        )
    }
}

/** How long keeping a page takes to settle: 200 ms, no bounce. */
const val KEEP_MILLIS = 200

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoodRow(selected: Mood?, onToggle: (Mood) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Mood.entries.forEach { mood -> PaperChip(mood.label, selected == mood, onClick = { onToggle(mood) }) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagEditor(
    tags: List<String>,
    input: String,
    suggestions: List<String>,
    onInput: (String) -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    val paper = LyceumTheme.paper
    if (tags.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tags.forEach { tag ->
                InputChip(
                    shape = MaterialTheme.shapes.extraSmall,
                    selected = true,
                    onClick = { onRemove(tag) },
                    label = { Text(tag) },
                    trailingIcon = { Icon(Icons.Filled.Close, "Remove $tag", Modifier.size(16.dp)) },
                    colors = InputChipDefaults.inputChipColors(
                        selectedContainerColor = paper.accentSoft, selectedLabelColor = paper.ink,
                        selectedTrailingIconColor = paper.muted,
                    ),
                    border = null,
                )
            }
        }
        Gap(8)
    }
    OutlinedTextField(
        shape = MaterialTheme.shapes.medium,
        value = input,
        onValueChange = onInput,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Add a tag" },
        singleLine = true,
        placeholder = { Text("Add a tag", color = paper.muted) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onAdd(input) }),
        colors = paperFieldColors(),
    )
    if (suggestions.isNotEmpty()) {
        Gap(8)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            suggestions.forEach { PaperChip(it, selected = false, onClick = { onAdd(it) }) }
        }
    }
}

/** Shows a linked Stagira goal with a way to remove it. The picker is added where Stagira is installed. */
@Composable
fun GoalChip(goal: GoalRef?, onPick: (GoalRef?) -> Unit) {
    if (goal == null) return
    val paper = LyceumTheme.paper
    Column {
        SectionLabel("Stagira goal")
        Gap(8)
        InputChip(
            shape = MaterialTheme.shapes.extraSmall,
            selected = true,
            onClick = { onPick(null) },
            label = { Text(goal.title.ifBlank { "A goal" }) },
            trailingIcon = { Icon(Icons.Filled.Close, "Unlink goal", Modifier.size(16.dp)) },
            colors = InputChipDefaults.inputChipColors(selectedContainerColor = paper.card, selectedLabelColor = paper.ink),
        )
    }
}

@Composable
fun paperFieldColors() = LyceumTheme.paper.let { paper ->
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = paper.accent,
        unfocusedBorderColor = paper.outline,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        cursorColor = paper.accent,
        focusedTextColor = paper.ink,
        unfocusedTextColor = paper.ink,
    )
}
