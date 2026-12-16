package candea.core

// Synced from Candea (candea-core/.../CandeaVolumeBar.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp

/** A flat track with the accent filled up to [level] of [max]; a tap or a drag sets it ([onTouch] on any touch). */
@Composable
fun CandeaLevelBar(level: Int, max: Int, onLevel: (Int) -> Unit, modifier: Modifier = Modifier, onTouch: () -> Unit = {}) {
    val colors = CandeaTheme.colors
    var width by remember { mutableIntStateOf(1) }
    val set by rememberUpdatedState { x: Float ->
        onTouch()
        onLevel(Math.round(x / width * max).coerceIn(0, max))
    }
    val fraction = if (max > 0) level.toFloat() / max else 0f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .onSizeChanged { width = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) { detectTapGestures { set(it.x) } }
            .pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> set(change.position.x) } }
            .drawBehind {
                val track = 8.dp.toPx()
                val top = (size.height - track) / 2
                drawRect(colors.control, topLeft = androidx.compose.ui.geometry.Offset(0f, top), size = Size(size.width, track))
                drawRect(colors.accentAcross, topLeft = androidx.compose.ui.geometry.Offset(0f, top), size = Size(size.width * fraction, track))
            },
    )
}
