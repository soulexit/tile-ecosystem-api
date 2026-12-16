package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaZoom.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/** How far a picture is zoomed, moved and turned; see [candeaZoomable]. */
@Stable
class CandeaZoomState {
    var scale by mutableFloatStateOf(1f)
        private set
    var offset by mutableStateOf(Offset.Zero)
        private set
    internal var size = IntSize.Zero

    /**
     * Width over height of the picture, fitted inside the zoomed area, so a zoomed picture moves
     * only as far as its own edges, not into the bars beside it. 0 when unknown: the area's edges.
     */
    var contentAspect by mutableFloatStateOf(0f)

    /** Degrees clockwise, while two fingers turn the picture (and as it settles). */
    var rotation by mutableFloatStateOf(0f)
        private set

    /** Goes up each time a turn is saved, so [CandeaPicture] reads the picture again. */
    var revision by mutableIntStateOf(0)
        private set

    private var twisted = 0f
    private var awaitingPicture = false

    val zoomed: Boolean get() = scale > 1.01f

    /** How much smaller the picture draws while turned, so a turned picture still fits the area. */
    internal fun turnedFit(): Float {
        if (rotation == 0f || size.width == 0 || size.height == 0) return 1f
        val w = size.width.toFloat()
        val h = size.height.toFloat()
        val fittedW = if (contentAspect > 0f) minOf(w, h * contentAspect) else w
        val fittedH = if (contentAspect > 0f) fittedW / contentAspect else h
        val quarter = minOf(w / fittedH, h / fittedW)
        return 1f + (quarter - 1f) * abs(sin(Math.toRadians(rotation.toDouble()))).toFloat()
    }

    /** Two fingers turning; small turns are ignored, so pinching doesn't wobble the picture. */
    internal fun twist(degrees: Float) {
        twisted += degrees
        rotation = if (abs(twisted) < TWIST_DEAD_ZONE) 0f else twisted
    }

    /**
     * Fingers up: the picture settles on the nearest quarter turn. A turn other than none or a whole
     * one goes to [save]; if that saves it, the picture is read again and the turn stays until it
     * shows, else the picture turns back.
     */
    internal suspend fun settle(save: suspend (quarterTurns: Int) -> Boolean) {
        twisted = 0f
        if (rotation == 0f) return
        val quarters = (rotation / 90f).roundToInt()
        animate(rotation, quarters * 90f) { v, _ -> rotation = v }
        val turn = ((quarters % 4) + 4) % 4
        if (turn == 0) { rotation = 0f; return }
        if (save(turn)) {
            scale = 1f
            offset = Offset.Zero
            awaitingPicture = true
            revision++
        } else {
            animate(rotation, 0f) { v, _ -> rotation = v }
        }
    }

    /** The picture read for [shown] is on screen: a saved turn no longer needs drawing. */
    fun pictureShown(shown: Int) {
        if (awaitingPicture && shown == revision) {
            awaitingPicture = false
            rotation = 0f
        }
    }

    fun reset() {
        scale = 1f
        offset = Offset.Zero
    }

    /** Scales by [factor] about [centroid] (keeping that point under the fingers), then moves by [pan]. */
    internal fun zoomBy(factor: Float, centroid: Offset, pan: Offset) {
        val target = (scale * factor).coerceIn(1f, MAX_SCALE)
        val (s, o) = about(target, centroid)
        scale = s
        offset = clamp(o + pan, s)
    }

    /** Moves the zoomed picture; returns what's left over at its edges. */
    internal fun panBy(pan: Offset): Offset {
        val wanted = offset + pan
        val moved = clamp(wanted, scale)
        offset = moved
        return wanted - moved
    }

    /** Double tap: in to [DOUBLE_TAP_SCALE] at [point], or back out. */
    internal suspend fun toggle(point: Offset) {
        val fromScale = scale
        val fromOffset = offset
        val (toScale, toOffset) = if (zoomed) 1f to Offset.Zero else about(DOUBLE_TAP_SCALE, point)
        animate(0f, 1f) { t, _ ->
            scale = fromScale + (toScale - fromScale) * t
            offset = fromOffset + (toOffset - fromOffset) * t
        }
    }

    // Drawn scaled about the centre c and moved by o, a point p shows at c + (p - c) * s + o.
    private fun about(target: Float, point: Offset): Pair<Float, Offset> {
        val centre = Offset(size.width / 2f, size.height / 2f)
        val f = target / scale
        return target to clamp(offset * f + (point - centre) * (1 - f), target)
    }

    private fun clamp(o: Offset, s: Float): Offset {
        val w = size.width.toFloat()
        val h = size.height.toFloat()
        val fittedW = if (contentAspect > 0f) minOf(w, h * contentAspect) else w
        val fittedH = if (contentAspect > 0f) fittedW / contentAspect else h
        val maxX = ((s * fittedW - w) / 2).coerceAtLeast(0f)
        val maxY = ((s * fittedH - h) / 2).coerceAtLeast(0f)
        return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
    }

    companion object {
        const val MAX_SCALE = 5f
        const val DOUBLE_TAP_SCALE = 2.5f
        const val TWIST_DEAD_ZONE = 12f
    }
}

@Composable
fun rememberCandeaZoomState(): CandeaZoomState = remember { CandeaZoomState() }

/** The zoom around the current picture, for [CandeaPicture] to report its shape to. */
val LocalCandeaZoom = staticCompositionLocalOf<CandeaZoomState?> { null }

/**
 * Pinch to zoom a picture, drag to move it while zoomed, double tap to zoom in or back out. At the
 * zoomed picture's edges, sideways drags are left alone, so a pager around it turns the page.
 * [onTap] gets single taps (they wait a moment, to tell them from double taps).
 *
 * With [onTurn], two fingers also turn the picture; let go and it settles on the nearest quarter
 * turn, which [onTurn] saves (quarter turns clockwise, 1 to 3), answering whether it could.
 */
fun Modifier.candeaZoomable(
    state: CandeaZoomState,
    onTap: (() -> Unit)? = null,
    onTurn: (suspend (quarterTurns: Int) -> Boolean)? = null,
): Modifier = this
    .onSizeChanged { state.size = it }
    .pointerInput(state, onTap) {
        coroutineScope {
            detectTapGestures(
                onTap = onTap?.let { tap -> { _: Offset -> tap() } },
                onDoubleTap = { point -> launch { state.toggle(point) } },
            )
        }
    }
    .pointerInput(state, onTurn) {
        coroutineScope {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            do {
                val event = awaitPointerEvent()
                if (event.changes.count { it.pressed } >= 2) {
                    state.zoomBy(event.calculateZoom(), event.calculateCentroid(), event.calculatePan())
                    if (onTurn != null) state.twist(event.calculateRotation())
                    event.changes.forEach { it.consume() }
                } else if (state.zoomed) {
                    val pan = event.calculatePan()
                    val left = state.panBy(pan)
                    // Keep the drag only while the picture moves; at its edges the pager gets it.
                    if ((pan - left).getDistance() > 0.01f) event.changes.forEach { it.consume() }
                }
            } while (event.changes.any { it.pressed })
            if (onTurn != null) launch { state.settle(onTurn) }
        }
        }
    }
    .graphicsLayer {
        val fit = state.turnedFit()
        scaleX = state.scale * fit
        scaleY = state.scale * fit
        rotationZ = state.rotation
        translationX = state.offset.x
        translationY = state.offset.y
    }
