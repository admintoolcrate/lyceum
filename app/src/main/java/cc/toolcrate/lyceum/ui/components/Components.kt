package cc.toolcrate.lyceum.ui.components

import cc.toolcrate.lyceum.ui.theme.BarTitle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Horizontal page padding used everywhere: the family's 20 dp phone margins. */
val PagePadding = 20.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyceumTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val paper = LyceumTheme.paper
    Column {
        TopAppBar(
            title = { Text(title, Modifier.semantics { heading() }, style = BarTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = paper.page,
                titleContentColor = paper.ink,
                navigationIconContentColor = paper.ink,
                actionIconContentColor = paper.muted,
            ),
        )
    }
}

/**
 * A passage (a prompt, a quotation) with a 2 dp accent line down its left side, 14 dp from the text
 * (docs/family-look.md, "Tally ticks, not accent lines").
 */
@Composable
fun PassageLine(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(modifier.height(IntrinsicSize.Min)) {
        Box(Modifier.width(2.dp).fillMaxHeight().background(LyceumTheme.paper.accent))
        Spacer(Modifier.width(14.dp))
        Box(Modifier.weight(1f)) { content() }
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) = HorizontalDivider(modifier, thickness = 1.dp, color = LyceumTheme.paper.hairline)

/**
 * A group's name, in `titleSmall` ink. No rule above it: its size and weight carry it, and no
 * letter-spaced capitals (docs/family-look.md).
 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.titleSmall, color = LyceumTheme.paper.ink)
}

/**
 * Progress with no natural count (a backup on its way): a 4 dp bar, the accent on `off`
 * (docs/family-look.md, "Tally ticks"). Without [fraction] it runs on its own.
 */
@Composable
fun ProgressBar(modifier: Modifier = Modifier, fraction: Float? = null) {
    val paper = LyceumTheme.paper
    val shape = MaterialTheme.shapes.extraSmall
    if (fraction == null) {
        androidx.compose.material3.LinearProgressIndicator(
            modifier.fillMaxWidth().height(4.dp).clip(shape), color = paper.accent, trackColor = paper.off,
            gapSize = 0.dp,
        )
    } else {
        androidx.compose.material3.LinearProgressIndicator(
            progress = { fraction }, modifier = modifier.fillMaxWidth().height(4.dp).clip(shape),
            color = paper.accent, trackColor = paper.off, gapSize = 0.dp, drawStopIndicator = {},
        )
    }
}

/** A scrolling page column with the standard margins. */
@Composable
fun PageColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PagePadding, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        content = content,
    )
}

@Composable
fun Gap(height: Int) = Spacer(Modifier.height(height.dp))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val paper = LyceumTheme.paper
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = paper.page,
            labelColor = paper.muted,
            selectedContainerColor = paper.accentSoft,
            selectedLabelColor = paper.ink,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = paper.outline, selectedBorderColor = paper.outline,
        ),
    )
}

@Composable
fun EmptyNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.fillMaxWidth().padding(vertical = 32.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = LyceumTheme.paper.muted,
    )
}

/** "Tuesday, 10 March" style. */
val LongDate: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM")
val LongDateYear: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")
val ShortDate: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM")
/** For mono meta, lower-cased where it is shown: "mon 14 dec". */
val MetaDate: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM")

fun LocalDate.long(today: LocalDate): String =
    format(if (year == today.year) LongDate else LongDateYear)
