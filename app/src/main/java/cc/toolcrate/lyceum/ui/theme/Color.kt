package cc.toolcrate.lyceum.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The palette: the ToolCrate family look (docs/family-look.md). Black on white, true black at
 * night. Lyceum's own colours are its cover's: navy cloth `#141B30` and silver foil `#C9D3EA`. By
 * day the accent is the cloth with foil on it; at night, the foil (softened a fifth toward the cloth)
 * with cloth on it. `accentSoft` is
 * a foil wash by day and the cloth at night. Text stays ink.
 */
@Immutable
data class Paper(
    val page: Color,
    val card: Color,
    val ink: Color,
    val muted: Color,
    val hairline: Color,
    val accent: Color,
    val accentSoft: Color,
    /** Text and icons on the accent: the foil on the cloth, or the cloth on the foil. */
    val onAccent: Color,
    val isDark: Boolean,
)

val PaperLight = Paper(
    page = Color(0xFFFFFFFF),
    card = Color(0xFFF7F7F6),
    ink = Color(0xFF111111),
    muted = Color(0xFF6E6E6E),
    hairline = Color(0xFFEAEAE8),
    accent = Color(0xFF141B30),
    accentSoft = Color(0xFFECF0F8),
    onAccent = Color(0xFFC9D3EA),
    isDark = false,
)

val PaperDark = Paper(
    page = Color(0xFF000000),
    card = Color(0xFF0E0E0D),
    // Softer at night: a warm off-white, and the foil mixed a fifth toward the cloth.
    ink = Color(0xFFEBE8E3),
    muted = Color(0xFF8F8C87),
    hairline = Color(0xFF1D1C1A),
    accent = Color(0xFFA5AEC5),
    accentSoft = Color(0xFF141B30),
    onAccent = Color(0xFF141B30),
    isDark = true,
)

val LocalPaper = staticCompositionLocalOf { PaperLight }
