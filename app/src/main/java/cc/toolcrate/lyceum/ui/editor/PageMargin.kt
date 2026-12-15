package cc.toolcrate.lyceum.ui.editor

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cc.toolcrate.lyceum.domain.pageWords
import cc.toolcrate.lyceum.ui.components.Gap
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import cc.toolcrate.lyceum.ui.theme.Meta
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spokenDate = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.ENGLISH)
private val marginDate = DateTimeFormatter.ofPattern("d\nMMM\nEEE", Locale.ENGLISH)

/** Keep the date tied to the page even when writing past midnight. */
@Composable
internal fun PageMargin(date: LocalDate, body: String, writing: @Composable () -> Unit) {
    val paper = LyceumTheme.paper
    val count = remember(body) { pageWords(body) }
    val words = if (count == 1) "1 word" else "$count words"
    val fullDate = remember(date) { date.format(spokenDate) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Leave the full width for writing when the margin would crowd the field.
        if (maxWidth < 320.dp || LocalDensity.current.fontScale > 1.1f) {
            Column {
                Text("$fullDate · $words", style = Meta, color = paper.muted)
                Gap(12)
                writing()
            }
        } else {
            Row {
                Column(Modifier.width(44.dp)) {
                    Text(
                        date.format(marginDate).lowercase(Locale.ENGLISH),
                        Modifier.clearAndSetSemantics { contentDescription = fullDate },
                        style = Meta, color = paper.muted,
                    )
                    Gap(16)
                    Text(
                        words.replace(' ', '\n'),
                        Modifier.clearAndSetSemantics { contentDescription = words },
                        style = Meta, color = paper.muted,
                    )
                }
                Column(
                    Modifier.weight(1f).drawBehind {
                        val x = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width
                        drawLine(paper.line, Offset(x, 0f), Offset(x, size.height))
                    }.padding(start = 16.dp),
                ) { writing() }
            }
        }
    }
}
