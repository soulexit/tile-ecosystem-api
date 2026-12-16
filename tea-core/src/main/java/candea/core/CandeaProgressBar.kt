package candea.core

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlin.math.pow

/**
 * A thin progress bar. With a [progress] (0 to 1) the accent fills the track; without one (null),
 * five accent dots fly across from left to right, slowing in the middle, while the work's length
 * is unknown. Put it under or inside what's in progress, not in a dialog.
 */
@Composable
fun CandeaProgressBar(progress: Float?, modifier: Modifier = Modifier) {
    val colors = CandeaTheme.colors
    if (progress != null) {
        Canvas(modifier.fillMaxWidth().height(4.dp)) {
            drawRect(colors.control)
            drawRect(colors.accentAcross, size = Size(size.width * progress.coerceIn(0f, 1f), size.height))
        }
        return
    }
    val t = rememberInfiniteTransition(label = "dots").animateFloat(
        0f, 1f, infiniteRepeatable(tween(DOTS_MS, easing = LinearEasing), RepeatMode.Restart), label = "dots",
    )
    Canvas(modifier.fillMaxWidth().height(4.dp)) {
        val dot = 4.dp.toPx()
        repeat(DOTS) { i ->
            // Each dot starts a little after the one before it; fast at the edges, slow in the middle.
            val local = ((t.value * 1.6f) - i * 0.08f).coerceIn(0f, 1f)
            if (local <= 0f || local >= 1f) return@repeat
            val eased = 0.5f + 4f * (local - 0.5f).toDouble().pow(3.0).toFloat()
            drawRect(colors.accent, topLeft = Offset(eased * size.width - dot / 2, 0f), size = Size(dot, dot))
        }
    }
}

private const val DOTS = 5
private const val DOTS_MS = 2600
