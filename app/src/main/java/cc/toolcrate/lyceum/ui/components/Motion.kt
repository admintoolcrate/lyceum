package cc.toolcrate.lyceum.ui.components

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * True when the phone's animations are off (Accessibility › Remove animations, or the animator
 * scale set to 0). Lyceum's one signature motion, keeping a page, then happens at once.
 */
@Composable
fun animationsOff(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
