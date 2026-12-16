package cc.toolcrate.lyceum.ui.week

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cc.toolcrate.lyceum.domain.WeekReview
import cc.toolcrate.lyceum.ui.theme.Meta
import java.util.Locale
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cc.toolcrate.lyceum.domain.WeekRange
import cc.toolcrate.lyceum.ui.components.EmptyNote
import cc.toolcrate.lyceum.ui.components.Gap
import cc.toolcrate.lyceum.ui.components.Hairline
import cc.toolcrate.lyceum.ui.components.LyceumTopBar
import cc.toolcrate.lyceum.ui.components.PageColumn
import cc.toolcrate.lyceum.ui.components.SectionLabel
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DayName = DateTimeFormatter.ofPattern("EEEE")
private val DayMonth = DateTimeFormatter.ofPattern("d MMMM")

private fun WeekRange.title(): String =
    if (start.month == end.month) "${start.dayOfMonth} – ${end.format(DayMonth)}"
    else "${start.format(DayMonth)} – ${end.format(DayMonth)}"

/** The week's pages read together: what was written, what was learned, the words for how it felt. */
@Composable
fun WeekScreen(onOpen: (LocalDate) -> Unit, viewModel: WeekViewModel = hiltViewModel()) {
    val review by viewModel.review.collectAsStateWithLifecycle()
    val paper = LyceumTheme.paper

    Column(Modifier.fillMaxSize()) {
        LyceumTopBar("Week")
        PageColumn {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (viewModel.isThisWeek(review.week)) {
                        Text("This week", style = MaterialTheme.typography.labelMedium, color = paper.muted)
                    }
                    Text(review.week.title(), style = MaterialTheme.typography.headlineSmall, color = paper.ink)
                }
                IconButton(onClick = { viewModel.shift(-1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous week") }
                IconButton(onClick = { viewModel.shift(1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next week") }
            }
            Gap(16)
            if (review.entries.isEmpty()) {
                Hairline()
                EmptyNote("No pages this week. Whenever you like, there's room for a few lines.")
                return@PageColumn
            }
            WeekMargin(review, viewModel.today, onOpen)
            Gap(28)
            if (review.learned.isNotEmpty()) {
                SectionLabel("What you learned")
                Gap(8)
                review.learned.forEach { (day, line) ->
                    Text("${day.format(DayName)}  ·  $line", style = MaterialTheme.typography.bodyLarge, color = paper.ink)
                    Gap(4)
                }
                Gap(16)
            }
            if (review.moods.isNotEmpty()) {
                SectionLabel("How the days felt")
                Gap(8)
                Text(
                    review.moods.joinToString("  ·  ") { (day, mood) -> "${day.format(DateTimeFormatter.ofPattern("EEE"))} ${mood.label.lowercase()}" },
                    style = MaterialTheme.typography.bodyMedium, color = paper.ink,
                )
                Gap(16)
            }
            if (review.tags.isNotEmpty()) {
                SectionLabel("Threads")
                Gap(8)
                Text(review.tags.joinToString("  ·  "), style = MaterialTheme.typography.bodyMedium, color = paper.accent)
                Gap(16)
            }
            Gap(24)
        }
    }
}

private val MarginWeekday = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)
private val SpokenDay = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH)

/**
 * The week lives in the margin (docs/family-look.md, "Each app's own"): each day in mono in the
 * 44 dp margin column, the first words of its page beside it and the page's word count on the
 * right. A past day without a page says so plainly; days still to come are left blank. With large
 * text or a narrow screen the day moves above its words, as on Today.
 */
@Composable
private fun WeekMargin(review: WeekReview, today: LocalDate, onOpen: (LocalDate) -> Unit) {
    val paper = LyceumTheme.paper
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth < 320.dp || LocalDensity.current.fontScale > 1.1f
        Column {
            review.days.forEach { day ->
                val entry = day.entry
                val day3 = day.date.format(MarginWeekday).lowercase(Locale.ENGLISH)
                val spoken = day.date.format(SpokenDay)
                val words = if (day.words == 1) "1 word" else "${day.words} words"
                val note = when {
                    entry != null -> null
                    day.date.isAfter(today) -> ""
                    day.date == today -> "Nothing yet today."
                    else -> "No page."
                }
                val description = if (entry != null) "$spoken: ${day.opening}, $words" else "$spoken. ${note.orEmpty()}".trim()
                val row = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .then(if (entry != null) Modifier.clickable(onClickLabel = "Open the page") { onOpen(day.date) } else Modifier)
                    .clearAndSetSemantics { contentDescription = description }
                val writing: @Composable RowScope.() -> Unit = {
                    Text(
                        day.opening ?: note.orEmpty(),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (entry != null) paper.ink else paper.muted,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    if (entry != null) {
                        Text(day.words.toString(), Modifier.padding(start = 12.dp), style = Meta, color = paper.muted)
                    }
                }
                if (stacked) {
                    Column(row.padding(vertical = 8.dp)) {
                        Text("$day3 ${day.date.dayOfMonth}", style = Meta, color = if (day.date == today) paper.ink else paper.muted)
                        Gap(2)
                        Row(verticalAlignment = Alignment.Top, content = writing)
                    }
                } else {
                    Row(row) {
                        Column(Modifier.width(44.dp).padding(vertical = 10.dp)) {
                            Text(day3, style = Meta, color = paper.muted)
                            Text(day.date.dayOfMonth.toString(), style = Meta, color = if (day.date == today) paper.ink else paper.muted)
                        }
                        Row(
                            Modifier.weight(1f).drawBehind {
                                val x = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width
                                drawLine(paper.line, Offset(x, 0f), Offset(x, size.height))
                            }.padding(start = 16.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.Top,
                            content = writing,
                        )
                    }
                }
            }
        }
    }
}
