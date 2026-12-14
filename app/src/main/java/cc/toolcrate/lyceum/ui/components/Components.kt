package cc.toolcrate.lyceum.ui.components

import cc.toolcrate.lyceum.ui.theme.ScreenTitle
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Horizontal page padding used everywhere. */
val PagePadding = 24.dp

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
            title = { Text(title, Modifier.semantics { heading() }, style = ScreenTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
        AccentRule(Modifier.fillMaxWidth())
    }
}

/**
 * An accent line (docs/family-look.md, "Accent lines"): under the top bar, above a section name,
 * beside a prompt or quotation. Item dividers stay [Hairline].
 */
@Composable
fun AccentRule(modifier: Modifier = Modifier, strong: Boolean = false) =
    HorizontalDivider(modifier, thickness = if (strong) 1.5.dp else 0.75.dp, color = LyceumTheme.paper.accent.copy(alpha = if (strong) 1f else 0.6f))

/** A passage (a prompt, a quotation) with Lyceum's accent line down its left side. */
@Composable
fun AccentPassage(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(modifier.height(IntrinsicSize.Min)) {
        Box(Modifier.width(2.dp).fillMaxHeight().background(LyceumTheme.paper.accent))
        Spacer(Modifier.width(14.dp))
        Box(Modifier.weight(1f)) { content() }
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) = HorizontalDivider(modifier, thickness = 0.5.dp, color = LyceumTheme.paper.hairline)

/** A group's name, with a short accent rule above it, as on the family's covers. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    // Said in plain words, as a heading would be: no letter-spaced capitals (docs/family-look.md).
    Column(modifier) {
        AccentRule(Modifier.width(20.dp), strong = true)
        Spacer(Modifier.height(8.dp))
        Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleSmall, color = LyceumTheme.paper.ink)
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
        colors = FilterChipDefaults.filterChipColors(
            containerColor = paper.page,
            labelColor = paper.muted,
            selectedContainerColor = paper.accentSoft,
            selectedLabelColor = paper.ink,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = paper.hairline, selectedBorderColor = paper.accent.copy(alpha = 0.5f),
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

fun LocalDate.long(today: LocalDate): String =
    format(if (year == today.year) LongDate else LongDateYear)
