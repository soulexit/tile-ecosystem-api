package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaTimeline.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/**
 * A place in a video or song: a flat track in the accent, tapped or dragged to move, the time now
 * and the whole length under it. [onSeek] gets the new place in milliseconds.
 */
@Composable
fun CandeaTimeline(position: Long, duration: Long, modifier: Modifier = Modifier, onSeek: (Long) -> Unit) {
    val colors = CandeaTheme.colors
    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(duration) {
                    if (duration <= 0) return@pointerInput
                    detectTapGestures { onSeek((it.x / size.width * duration).toLong().coerceIn(0, duration)) }
                }
                .pointerInput(duration) {
                    if (duration <= 0) return@pointerInput
                    detectHorizontalDragGestures { change, _ ->
                        onSeek((change.position.x / size.width * duration).toLong().coerceIn(0, duration))
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(Modifier.fillMaxWidth().height(4.dp).background(colors.control))
            val fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
            Box(Modifier.fillMaxWidth(fraction).height(4.dp).background(colors.accentAcross))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(timelineTime(position), fontFamily = CandeaFontFamily, fontSize = 13.sp, color = colors.textSecondary)
            Text(timelineTime(duration), fontFamily = CandeaFontFamily, fontSize = 13.sp, color = colors.textSecondary)
        }
    }
}

/** 1:05, or 1:02:05 past an hour. */
fun timelineTime(ms: Long): String {
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}
