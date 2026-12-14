package cc.toolcrate.lyceum.ui.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import cc.toolcrate.lyceum.security.AppLock
import cc.toolcrate.lyceum.security.PinResult
import cc.toolcrate.lyceum.ui.components.Gap
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Covers the whole app until the PIN or a fingerprint opens it. */
@Composable
fun LockScreen(lock: AppLock, biometric: Boolean) {
    val paper = LyceumTheme.paper
    val activity = LocalContext.current as? FragmentActivity
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var waitUntil by remember { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(biometric) {
        if (biometric && activity != null && AppLock.biometricAvailable(activity)) lock.promptBiometric(activity) {}
    }
    LaunchedEffect(waitUntil) {
        while (System.currentTimeMillis() < waitUntil) {
            now = System.currentTimeMillis()
            delay(500)
        }
        now = System.currentTimeMillis()
    }
    val waiting = now < waitUntil

    // Centred when it fits; scrolls when it doesn't (large text, landscape), so Enter is always reachable.
    BoxWithConstraints(Modifier.fillMaxSize().background(paper.page).safeDrawingPadding()) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Lyceum", style = MaterialTheme.typography.displaySmall, color = paper.ink)
        Gap(8)
        Text(
            when {
                waiting -> "Try again in ${((waitUntil - now) / 1000) + 1} s."
                message != null -> message!!
                else -> "Enter your PIN"
            },
            style = MaterialTheme.typography.bodyMedium, color = paper.muted,
            // A wrong PIN is announced; the countdown itself is not read out every second.
            modifier = if (waiting) Modifier else Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Gap(32)
        PinPad(
            pin = pin,
            onPin = { pin = it; message = null },
            enabled = !waiting,
            onSubmit = {
                val attempt = pin
                pin = ""
                scope.launch {
                    when (val r = lock.tryPin(attempt)) {
                        PinResult.Ok -> Unit
                        PinResult.Wrong -> message = "That isn't it. Try again."
                        is PinResult.Wait -> waitUntil = System.currentTimeMillis() + r.millis
                    }
                }
            },
            extraKey = if (biometric && activity != null && AppLock.biometricAvailable(activity)) {
                { TextButton(onClick = { lock.promptBiometric(activity) {} }) { Text("Use fingerprint or face", color = paper.accent) } }
            } else null,
        )
    }
    }
}
