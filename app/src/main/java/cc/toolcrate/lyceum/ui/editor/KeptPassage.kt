package cc.toolcrate.lyceum.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cc.toolcrate.lyceum.quotes.Quote
import cc.toolcrate.lyceum.ui.components.Gap
import cc.toolcrate.lyceum.ui.components.PassageLine
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import cc.toolcrate.lyceum.ui.theme.PassageStyle

/**
 * Lyceum's signature (docs/family-look.md, "Each app's own"): once a page is kept, a hairline draws
 * across under it and the passage answers below, with its accent line and one attribution line.
 * [motion] is 200 ms with no bounce, or instant when the phone's animations are off. [onDone] is
 * given for a past day's page, which closes once read; Today's passage simply stays.
 */
@Composable
fun KeptPassage(
    quote: Quote?,
    shown: Boolean,
    motion: FiniteAnimationSpec<Float>,
    onDone: (() -> Unit)?,
) {
    val paper = LyceumTheme.paper
    val drawn by animateFloatAsState(if (shown) 1f else 0f, motion, label = "hairline")
    val bring = remember { BringIntoViewRequester() }
    LaunchedEffect(shown) {
        if (shown) {
            // Once the passage has been laid out (and again once it has finished appearing), scroll
            // it into view: "Keep this page" sits at the foot of the page, the passage below it.
            withFrameNanos { }
            bring.bringIntoView()
            delay(KEEP_MILLIS.toLong() + 50)
            bring.bringIntoView()
        }
    }
    Column(Modifier.bringIntoViewRequester(bring)) {
        // The hairline, drawn from the margin side across the page.
        Box(
            Modifier.fillMaxWidth().height(1.dp).drawBehind {
                if (drawn > 0f) drawLine(paper.line, Offset(0f, 0f), Offset(size.width * drawn, 0f), strokeWidth = size.height)
            },
        )
        AnimatedVisibility(visible = shown && quote != null, enter = fadeIn(motion), exit = fadeOut(motion)) {
            if (quote != null) {
                Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                    Gap(24)
                    QuoteContent(quote, onDone)
                }
            }
        }
    }
}

/** The passage itself: in inverted commas beside its accent line, then its attribution. */
@Composable
fun QuoteContent(quote: Quote, onDone: (() -> Unit)? = null) {
    val paper = LyceumTheme.paper
    Column(Modifier.fillMaxWidth()) {
        PassageLine { Text("“${quote.text}”", style = PassageStyle, color = paper.ink) }
        Gap(12)
        Text(quote.attribution, style = MaterialTheme.typography.bodySmall, color = paper.muted)
        if (onDone != null) {
            Gap(8)
            TextButton(onClick = onDone, modifier = Modifier.align(Alignment.End)) {
                Text("Done", color = paper.accent)
            }
        }
    }
}
