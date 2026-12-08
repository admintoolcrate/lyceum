package cc.toolcrate.lyceum.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

/**
 * Light or dark. `System` is only the starting value: until you choose, the app follows the phone.
 * Settings offers just Light and Dark ([ThemeMode.choices]).
 */
enum class ThemeMode(val label: String) {
    System("Auto"), Light("Light"), Dark("Dark");

    companion object {
        val choices = listOf(Light, Dark)
    }
}

private fun Paper.scheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent, onPrimary = onAccent,
        primaryContainer = accentSoft, onPrimaryContainer = ink,
        secondary = ink, onSecondary = page,
        secondaryContainer = accentSoft, onSecondaryContainer = ink,
        tertiary = accent, onTertiary = onAccent,
        background = page, onBackground = ink,
        surface = page, onSurface = ink,
        surfaceVariant = card, onSurfaceVariant = muted,
        surfaceContainerLowest = page, surfaceContainerLow = card,
        surfaceContainer = card, surfaceContainerHigh = card, surfaceContainerHighest = accentSoft,
        surfaceTint = page,
        outline = muted, outlineVariant = hairline,
        inverseSurface = ink, inverseOnSurface = page,
    )
}

/** Family shapes (docs/family-look.md): Material's small parts, 24 dp cards, 28 dp sheets. */
private val LyceumShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LyceumTheme(mode: ThemeMode = ThemeMode.System, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val paper = if (dark) PaperDark else PaperLight
    CompositionLocalProvider(LocalPaper provides paper) {
        MaterialTheme(
            colorScheme = paper.scheme(),
            typography = LyceumTypography,
            shapes = LyceumShapes,
        ) {
            // Icons and text drawn outside a Surface use ink too, not Material's default black.
            CompositionLocalProvider(LocalContentColor provides paper.ink, content = content)
        }
    }
}

object LyceumTheme {
    val paper: Paper @Composable get() = LocalPaper.current
}
