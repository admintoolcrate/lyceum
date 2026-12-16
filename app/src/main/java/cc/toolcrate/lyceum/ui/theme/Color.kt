package cc.toolcrate.lyceum.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The palette: the ToolCrate family look (docs/family-look.md, "Colour"). Black on white, or white
 * on true black, with neutral greys; colour comes only from the accent theme the person chooses
 * (Mono, where the accent is the ink itself, until they do). Text stays ink.
 */
@Immutable
data class Paper(
    val page: Color,
    val card: Color,
    /** Pressed and selected containers. */
    val raised: Color,
    val ink: Color,
    val muted: Color,
    /** Outlines: chips, fields, secondary buttons. */
    val line: Color,
    val hairline: Color,
    /** An empty progress bar. */
    val off: Color,
    val accent: Color,
    /** The tint: a soft fill for a chosen or kept thing. */
    val accentSoft: Color,
    /** Text and icons on the accent: the page colour. */
    val onAccent: Color,
    val isDark: Boolean,
    /**
     * The edge of a control you can type in or choose (fields, chips, choices): at least 3:1 against
     * the page and card, as WCAG asks of component boundaries. [line] stays for quiet rules.
     */
    val outline: Color = line,
)

/** The five accent themes, the same in every ToolCrate app (docs/family-look.md, "Accent themes"). */
enum class Accent(val label: String, val day: Long, val night: Long, val tintDay: Long, val tintNight: Long) {
    Mono("Mono", 0xFF111111, 0xFFEDEDED, 0xFFE7E7E7, 0xFF262626),
    Slate("Slate", 0xFF3D5A73, 0xFF9FB3C6, 0xFFECEEF1, 0xFF191D20),
    Sage("Sage", 0xFF4C6A55, 0xFFA5BFAB, 0xFFEDF0EE, 0xFF1A1F1B),
    Dusk("Dusk", 0xFF5A5675, 0xFFB4B0CC, 0xFFEEEEF1, 0xFF1D1C21),
    Tide("Tide", 0xFF2E6A6C, 0xFF8EC3C2, 0xFFEAF0F0, 0xFF171F1F);

    fun accent(dark: Boolean) = Color(if (dark) night else day)
    fun tint(dark: Boolean) = Color(if (dark) tintNight else tintDay)

    companion object {
        /** The stored name, or the home accent when there is none (or it is one we no longer have). */
        fun of(name: String?): Accent = entries.firstOrNull { it.name == name } ?: Home

        /**
         * Lyceum's home accent, Mono (the ink itself): the one it starts on until the person picks another
         * (docs/family-look.md, "Each app's own"). Appearance still offers all five.
         */
        val Home = Mono
    }
}

fun paper(dark: Boolean, accent: Accent = Accent.Mono): Paper =
    if (dark) {
        Paper(
            page = Color(0xFF000000), card = Color(0xFF0E0E0E), raised = Color(0xFF171717),
            ink = Color(0xFFEDEDED), muted = Color(0xFF8E8E8E), line = Color(0xFF363636),
            hairline = Color(0xFF1C1C1C), off = Color(0xFF1E1E1E),
            accent = accent.accent(true), accentSoft = accent.tint(true), onAccent = Color(0xFF000000),
            isDark = true, outline = Color(0xFF636363),
        )
    } else {
        Paper(
            page = Color(0xFFFFFFFF), card = Color(0xFFF7F7F7), raised = Color(0xFFF0F0F0),
            ink = Color(0xFF111111), muted = Color(0xFF6E6E6E), line = Color(0xFFD0D0D0),
            hairline = Color(0xFFEAEAEA), off = Color(0xFFEBEBEB),
            accent = accent.accent(false), accentSoft = accent.tint(false), onAccent = Color(0xFFFFFFFF),
            isDark = false, outline = Color(0xFF8E8E8E),
        )
    }

val PaperLight = paper(dark = false)
val PaperDark = paper(dark = true)

val LocalPaper = staticCompositionLocalOf { PaperLight }
