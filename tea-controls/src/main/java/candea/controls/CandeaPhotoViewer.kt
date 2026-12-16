package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaPhotoViewer.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.content.ContentResolver
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import candea.core.CandeaFontFamily
import candea.core.CandeaSystemBars
import candea.core.CandeaStatusBarHidden
import candea.core.CandeaTheme

/**
 * Pictures full screen, as Windows Phone's photo viewer showed them: swipe sideways for the next
 * or previous one, tap to hide or show the name and the app bar, pinch or double tap to zoom.
 * With [onTurn], two fingers turn a picture by quarter turns, which [onTurn] saves into it (see
 * [CandeaPictures.turn]). Always dark.
 *
 * [page] draws one picture (usually a [CandeaPicture]); [buttons] and [menu] fill the app bar
 * for the picture in view. [subtitle] defaults to "3 of 12". [overlay] sits just above the app
 * bar while it shows (e.g. the photo's camera settings). On a phone on its side the status bar
 * steps aside, leaving the whole screen to the picture.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CandeaPhotoViewer(
    count: Int,
    start: Int,
    key: (index: Int) -> Any,
    title: (index: Int) -> String,
    onClose: () -> Unit,
    buttons: @Composable RowScope.(index: Int) -> Unit,
    menu: (index: Int) -> List<CandeaMenuItem> = { emptyList() },
    subtitle: (index: Int) -> String = { "${it + 1} of $count" },
    onTurn: (suspend (index: Int, quarterTurns: Int) -> Boolean)? = null,
    overlay: @Composable (index: Int) -> Unit = {},
    page: @Composable (index: Int) -> Unit,
) {
    BackHandler { onClose() }
    CandeaTheme(darkTheme = true) {
        CandeaSystemBars(dark = true)
        CandeaStatusBarHidden(
            LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE,
        )
        val pager = rememberPagerState(start.coerceIn(0, (count - 1).coerceAtLeast(0))) { count }
        var chrome by remember { mutableStateOf(true) }
        val current = pager.currentPage.takeIf { it < count }
        Box(Modifier.fillMaxSize().background(CandeaTheme.colors.background)) {
            HorizontalPager(
                state = pager,
                beyondBoundsPageCount = 1,
                key = { key(it) },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("pictures"),
            ) { index ->
                val zoom = rememberCandeaZoomState()
                val turnThis: (suspend (Int) -> Boolean)? = if (onTurn == null) null else { quarters -> onTurn(index, quarters) }
                // A picture swiped away comes back unzoomed.
                LaunchedEffect(pager.settledPage) { if (pager.settledPage != index) zoom.reset() }
                Box(Modifier.fillMaxSize().clipToBounds().candeaZoomable(
                        zoom,
                        onTap = { chrome = !chrome },
                        onTurn = turnThis,
                    ),
                ) {
                    CompositionLocalProvider(LocalCandeaZoom provides zoom) { page(index) }
                }
            }
            if (chrome && current != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(CandeaTheme.colors.scrim)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = title(current),
                        fontFamily = CandeaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = CandeaTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle(current),
                        fontFamily = CandeaFontFamily,
                        fontSize = 14.sp,
                        color = CandeaTheme.colors.textSecondary,
                    )
                }
                Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) {
                    overlay(current)
                    CandeaAppBar(buttons = { buttons(current) }, menu = menu(current))
                }
            }
        }
    }
}

/**
 * One picture fitted to the screen. [decode] runs off the main thread with the screen's longest
 * side in pixels, so big camera photos are read at about screen size.
 */
@Composable
fun CandeaPicture(key: Any, description: String, decode: (targetPx: Int) -> Bitmap?) {
    val config = LocalConfiguration.current
    val target = with(LocalDensity.current) { maxOf(config.screenWidthDp, config.screenHeightDp).dp.roundToPx() }
    val zoom = LocalCandeaZoom.current
    val revision = zoom?.revision ?: 0
    // Read again when a turn has been saved; the old picture stays until the new one is ready.
    val read by produceState<Pair<Int, ImageBitmap?>?>(null, key, target, revision) {
        value = revision to withContext(Dispatchers.IO) { runCatching { decode(target) }.getOrNull()?.asImageBitmap() }
    }
    val image = read?.second
    image?.let { zoom?.contentAspect = it.width.toFloat() / it.height }
    read?.first?.let { shown -> SideEffect { zoom?.pictureShown(shown) } }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        image?.let { Image(it, description, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()) }
    }
}

/** Reading pictures at a size that fits the screen, and turning them. */
object CandeaPictures {
    /**
     * Turns a photo [quarterTurns] quarter turns clockwise by changing its EXIF orientation (the
     * pixels stay as they are, as phones' galleries do). False for pictures without EXIF saving
     * (JPEG only before Android 11); throws [SecurityException] when the app may not change it.
     */
    fun turn(resolver: ContentResolver, uri: Uri, quarterTurns: Int): Boolean {
        val saved = try {
            resolver.openFileDescriptor(uri, "rw")?.use { fd ->
                val exif = ExifInterface(fd.fileDescriptor)
                exif.setAttribute(ExifInterface.TAG_ORIENTATION, turned(exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL), quarterTurns).toString())
                exif.saveAttributes()
                true
            } ?: false
        } catch (e: java.io.IOException) {
            false
        }
        return saved
    }

    /** [turn] for a file the app may write. */
    fun turn(file: java.io.File, quarterTurns: Int): Boolean = try {
        val exif = ExifInterface(file.absolutePath)
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, turned(exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL), quarterTurns).toString())
        exif.saveAttributes()
        true
    } catch (e: java.io.IOException) {
        false
    }

    /** An EXIF orientation after [quarterTurns] more quarter turns clockwise (mirrored ones stay mirrored). */
    fun turned(orientation: Int, quarterTurns: Int): Int {
        val plain = intArrayOf(1, 6, 3, 8)
        val mirrored = intArrayOf(2, 7, 4, 5)
        val q = ((quarterTurns % 4) + 4) % 4
        mirrored.indexOf(orientation).takeIf { it >= 0 }?.let { return mirrored[(it + q) % 4] }
        val i = plain.indexOf(orientation).coerceAtLeast(0)
        return plain[(i + q) % 4]
    }

    /** Decodes [source] no larger than [target] on its long side, turned the way the camera held it. */
    fun decode(source: ImageDecoder.Source, target: Int): Bitmap? = runCatching {
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val longest = maxOf(info.size.width, info.size.height)
            if (longest > target) {
                val scale = target.toFloat() / longest
                decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }.getOrNull()

    /** For what [decode] can't read: a quick downsampled decode (without the camera's turn). */
    fun decodeSampled(open: () -> java.io.InputStream?, target: Int): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= target) sample *= 2
        open()?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    }.getOrNull()
}
