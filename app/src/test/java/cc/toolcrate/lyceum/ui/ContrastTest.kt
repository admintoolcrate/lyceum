package cc.toolcrate.lyceum.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import cc.toolcrate.lyceum.ui.theme.Accent
import cc.toolcrate.lyceum.ui.theme.paper
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Text stays readable in every theme: WCAG AA, 4.5:1 for text and 3:1 for the accent where it marks
 * what you press or have chosen. Run for light and dark and all five accents.
 */
class ContrastTest {
    private fun ratio(a: Color, b: Color): Double {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun check(what: String, fg: Color, bg: Color, min: Double) {
        val r = ratio(fg, bg)
        assertTrue("$what is %.2f:1, below %.1f:1".format(r, min), r >= min)
    }

    @Test
    fun everyThemeMeetsAA() {
        for (dark in listOf(false, true)) for (accent in Accent.entries) {
            val p = paper(dark, accent)
            val name = "${accent.label} ${if (dark) "dark" else "light"}"
            for ((bgName, bg) in listOf("page" to p.page, "card" to p.card)) {
                check("$name: ink on $bgName", p.ink, bg, 4.5)
                check("$name: muted on $bgName", p.muted, bg, 4.5)
                check("$name: accent on $bgName", p.accent, bg, 3.0)
                check("$name: control outline on $bgName", p.outline, bg, 3.0)
            }
            check("$name: ink on the tint", p.ink, p.accentSoft, 4.5)
            check("$name: text on the accent", p.onAccent, p.accent, 4.5)
        }
    }
}
