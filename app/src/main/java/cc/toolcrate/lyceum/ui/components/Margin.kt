package cc.toolcrate.lyceum.ui.components

import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cc.toolcrate.lyceum.ui.theme.LyceumTheme

/**
 * Lyceum's motif (docs/family-look.md, "Each app's own"): a 44 dp margin column with a hairline on
 * its right, holding short lines in mono (the date, the word count, the days of a week). It is the
 * app's only ornament.
 */
val MarginWidth = 44.dp

/** The space between the margin's rule and the writing beside it. */
val MarginGap = 16.dp

/**
 * A stretch of the page with its margin: [margin] in the 44 dp column, [content] beside it. The
 * rule runs the full height of the pair, so a long page keeps its margin all the way down.
 */
@Composable
fun MarginRow(
    modifier: Modifier = Modifier,
    margin: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val rule = LyceumTheme.paper.line
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        modifier.drawBehind {
            val x = if (rtl) size.width - MarginWidth.toPx() else MarginWidth.toPx()
            drawLine(rule, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
        },
    ) {
        Column(Modifier.width(MarginWidth), content = margin)
        Spacer(Modifier.width(MarginGap))
        Column(Modifier.weight(1f), content = content)
    }
}

/**
 * True when the phone's animations are off (Settings › Accessibility › Remove animations, or the
 * animator scale set to 0). Lyceum's one signature motion then happens at once.
 */
@Composable
fun animationsOff(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
