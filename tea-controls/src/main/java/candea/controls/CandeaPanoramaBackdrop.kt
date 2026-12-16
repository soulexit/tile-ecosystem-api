package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaPanoramaBackdrop.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.launch
import candea.core.CandeaTheme

/**
 * What shows behind a panorama: the app's own pictures, as in the classic design (an album's cover
 * behind Music, a photo behind Photos). Text stays readable over either.
 */
@Immutable
sealed interface PanoramaBackdrop {
    /** One picture, blurred and toned down: what's playing, say. */
    data class Blurred(val image: ImageBitmap) : PanoramaBackdrop

    /**
     * Pictures taking turns, faint, each slowly zooming and drifting (a Ken Burns pan) before the
     * next fades in: an album wall while nothing plays.
     */
    data class Drifting(val images: List<ImageBitmap>) : PanoramaBackdrop
}

/** How long each drifting picture stays, and how long the next takes to fade in. */
private const val DRIFT_MS = 9000
private const val FADE_MS = 1800

/**
 * How much of the theme's background lies over the pictures (darker on dark, lighter on light),
 * so they stay in the back and text reads over them; drifting ones, with nothing playing, fainter.
 */
private const val BLURRED_VEIL = 0.62f
private const val DRIFT_VEIL = 0.78f

/**
 * Draws [backdrop] filling its space. [position] is the panorama's scroll (in sections, read
 * every frame); the picture slides with it, slower than the title, for depth.
 */
@Composable
internal fun PanoramaBackdropLayer(backdrop: PanoramaBackdrop, position: () -> Float, sections: Int) {
    val colors = CandeaTheme.colors
    Box(Modifier.fillMaxSize().clipToBounds()) {
        // Wider than the screen, so there's room to slide.
        val slide = Modifier.fillMaxSize().graphicsLayer {
            val lap = if (sections > 1) (position().mod(sections.toFloat())) / sections else 0f
            scaleX = 1.25f
            scaleY = 1.25f
            translationX = size.width * 0.1f - lap * size.width * 0.2f
        }
        // One background fades into the next (a cover into the drifting covers, say).
        androidx.compose.animation.Crossfade(backdrop, animationSpec = tween(FADE_MS), label = "backdrop") { backdrop ->
        when (backdrop) {
            is PanoramaBackdrop.Blurred -> {
                val soft = remember(backdrop.image) { blurredForBackdrop(backdrop.image) }
                Image(soft, null, contentScale = ContentScale.Crop, filterQuality = FilterQuality.High, modifier = slide)
                Box(Modifier.fillMaxSize().background(colors.background.copy(alpha = BLURRED_VEIL)))
            }
            is PanoramaBackdrop.Drifting -> {
                val soft = remember(backdrop.images) { backdrop.images.map(::blurredForBackdrop) }
                Box(slide) { Drift(soft) }
                Box(Modifier.fillMaxSize().background(colors.background.copy(alpha = DRIFT_VEIL)))
            }
        }
        }
    }
}

@Composable
private fun Drift(images: List<ImageBitmap>) {
    if (images.isEmpty()) return
    var shown by remember(images) { mutableIntStateOf(0) }
    // The picture on its way out stays under the new one while it fades in.
    var previous by remember(images) { mutableIntStateOf(-1) }
    val fade = remember(images) { Animatable(1f) }
    val pan = remember(images) { Animatable(0f) }
    // Still, as Candea Settings > battery asks (moving backgrounds off, or while saving).
    val still = candea.core.CandeaTheme.look.stillTiles
    LaunchedEffect(images, still) {
        if (still) return@LaunchedEffect
        while (true) {
            launch { fade.snapTo(0f); fade.animateTo(1f, tween(FADE_MS, easing = LinearEasing)) }
            pan.snapTo(0f)
            pan.animateTo(1f, tween(DRIFT_MS, easing = LinearEasing))
            if (images.size < 2) continue
            previous = shown
            shown = (shown + 1) % images.size
        }
    }
    if (previous >= 0 && previous < images.size) {
        KenBurns(images[previous], index = previous, progress = { 1f }, alpha = { 1f - fade.value })
    }
    KenBurns(images[shown], index = shown, progress = { pan.value }, alpha = { fade.value })
}

/** One picture slowly zooming in and drifting; each turn goes a different way. */
@Composable
private fun KenBurns(image: ImageBitmap, index: Int, progress: () -> Float, alpha: () -> Float) {
    Image(
        image, null, contentScale = ContentScale.Crop, filterQuality = FilterQuality.High,
        modifier = Modifier.fillMaxSize().graphicsLayer {
            val p = progress()
            val zoom = 1.05f + 0.15f * p
            scaleX = zoom
            scaleY = zoom
            val dx = if (index % 2 == 0) 1f else -1f
            val dy = if (index % 3 == 0) 1f else -1f
            translationX = dx * size.width * 0.04f * (p - 0.5f)
            translationY = dy * size.height * 0.03f * (p - 0.5f)
            this.alpha = alpha()
        },
    )
}

/**
 * Blurred well enough to fill a screen without blocks or stripes: shrunk to a small copy, then
 * three box blurs each way (close to a Gaussian), done by hand so it works on every Android
 * version (Compose's blur needs Android 12). Scaled up smoothly when drawn.
 */
fun blurredForBackdrop(image: ImageBitmap): ImageBitmap {
    val src = image.asAndroidBitmap().let { if (it.config == Bitmap.Config.HARDWARE) it.copy(Bitmap.Config.ARGB_8888, false) else it }
    val scale = BLUR_SIZE.toFloat() / maxOf(src.width, src.height)
    val w = (src.width * scale).toInt().coerceAtLeast(1)
    val h = (src.height * scale).toInt().coerceAtLeast(1)
    val small = Bitmap.createScaledBitmap(src, w, h, true)
    val pixels = IntArray(w * h).also { small.getPixels(it, 0, w, 0, 0, w, h) }
    val spare = IntArray(w * h)
    repeat(3) {
        boxBlur(pixels, spare, w, h, BLUR_RADIUS, horizontal = true)
        boxBlur(spare, pixels, w, h, BLUR_RADIUS, horizontal = false)
    }
    return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
}

// The small copy's longest side, and how far each blur pass reaches (in its pixels).
private const val BLUR_SIZE = 120
private const val BLUR_RADIUS = 3

// One box blur pass along rows (or columns), edges held: a running sum per channel.
private fun boxBlur(from: IntArray, to: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) {
    val lines = if (horizontal) h else w
    val length = if (horizontal) w else h
    val size = 2 * r + 1
    for (line in 0 until lines) {
        fun at(i: Int): Int {
            val k = i.coerceIn(0, length - 1)
            return from[if (horizontal) line * w + k else k * w + line]
        }
        var a = 0; var red = 0; var g = 0; var b = 0
        for (i in -r..r) {
            val c = at(i)
            a += c ushr 24; red += (c shr 16) and 0xff; g += (c shr 8) and 0xff; b += c and 0xff
        }
        for (i in 0 until length) {
            to[if (horizontal) line * w + i else i * w + line] = ((a / size) shl 24) or ((red / size) shl 16) or ((g / size) shl 8) or (b / size)
            val out = at(i - r)
            val into = at(i + r + 1)
            a += (into ushr 24) - (out ushr 24)
            red += ((into shr 16) and 0xff) - ((out shr 16) and 0xff)
            g += ((into shr 8) and 0xff) - ((out shr 8) and 0xff)
            b += (into and 0xff) - (out and 0xff)
        }
    }
}
