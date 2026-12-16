package candea.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/** The view size scale already applied by an outer [CandeaTheme]. */
private val LocalViewScale = staticCompositionLocalOf { 1f }

private val LocalCandeaLook = staticCompositionLocalOf<CandeaLook?> { null }

// Set by the outermost CandeaTheme once it has made room for the camera hole.
private val LocalCutoutHandled = staticCompositionLocalOf { false }

object CandeaTheme {
    val colors: CandeaColorScheme
        @Composable get() = LocalCandeaColors.current

    val typography: CandeaTypography
        @Composable get() = LocalCandeaTypography.current

    /** The look the screen is drawn with: Candea's when followed, else what the app chose. */
    val look: CandeaLook
        @Composable get() = LocalCandeaLook.current ?: CandeaLook(
            accent = colors.accent, accentName = "", gradient = colors.accentGradient,
            dark = colors.background == candeaDarkColorScheme().background, scale = LocalViewScale.current, tileMotion = "normal",
        )
}

/** Where a [CandeaTheme] takes its accent from when the app doesn't fix one. */
enum class AccentSource {
    /** Candea's accent (plain or gradient), then the phone's, then the fallback. */
    FollowCandea,

    /** The phone's own accent (Android 12 and later), then the fallback. */
    FollowPhone,

    /** Always the fallback accent. */
    Fixed,
}

/**
 * Applies the Candea look to [content]: colours, Selawik type, dark or light, view size.
 *
 * By default it follows the user's Candea settings live (accent, theme, view size), so your app
 * matches the phone; without Candea it uses the phone's accent and dark mode. Pass [accent],
 * [gradient] or [darkTheme] to choose them yourself.
 */
@Composable
fun CandeaTheme(
    darkTheme: Boolean? = null,
    accent: Color? = null,
    /** A gradient accent's colours (see [CandeaGradients]); its middle colour is the accent. */
    gradient: List<Color>? = null,
    accentSource: AccentSource = AccentSource.FollowCandea,
    fallbackAccent: Color = CandeaAccents.Cobalt.color,
    /** Draw at Candea's view size (small, medium, large). */
    scaleView: Boolean = true,
    content: @Composable () -> Unit,
) {
    val look = if (accentSource == AccentSource.FollowCandea) rememberCandeaLook() else null
    val phoneAccent = phoneAccent().takeIf { accentSource != AccentSource.Fixed }
    val resolvedGradient = gradient ?: look?.gradient?.takeIf { accent == null }.orEmpty()
    val resolvedAccent = accent
        ?: gradient?.let { it[it.size / 2] }
        ?: look?.accent
        ?: phoneAccent
        ?: fallbackAccent
    val dark = darkTheme ?: look?.dark ?: isSystemInDarkTheme()
    CandeaSystemBars(dark = dark)
    val colorScheme = (if (dark) candeaDarkColorScheme(resolvedAccent) else candeaLightColorScheme(resolvedAccent))
        .copy(accentGradient = resolvedGradient)
    CompositionLocalProvider(
        LocalCandeaColors provides colorScheme,
        LocalCandeaTypography provides DefaultCandeaTypography,
        LocalCandeaLook provides look,
    ) {
        ViewScaled(if (scaleView) look?.scale ?: 1f else 1f) {
            ClearOfCutout(colorScheme.background, content)
        }
    }
}

/** The phone's own accent on Android 12 and later, else null. */
@Composable
private fun phoneAccent(): Color? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    return remember(context) { Color(context.getColor(android.R.color.system_accent1_500)) }
}

/**
 * Draws everything [scale] times its size, as a phone with a bigger or smaller screen would: text,
 * spacing, icons and tiles alike. The configuration's screen size is given in the scaled dp too.
 */
@Composable
private fun ViewScaled(scale: Float, content: @Composable () -> Unit) {
    val ratio = scale / LocalViewScale.current
    val base = LocalDensity.current
    val baseConfig = LocalConfiguration.current
    val density = remember(base, ratio) { if (ratio == 1f) base else Density(base.density * ratio, base.fontScale) }
    val config = remember(baseConfig, ratio) {
        if (ratio == 1f) baseConfig else Configuration(baseConfig).apply {
            screenWidthDp = (baseConfig.screenWidthDp / ratio).toInt()
            screenHeightDp = (baseConfig.screenHeightDp / ratio).toInt()
            smallestScreenWidthDp = (baseConfig.smallestScreenWidthDp / ratio).toInt()
            densityDpi = (baseConfig.densityDpi * ratio).toInt()
        }
    }
    CompositionLocalProvider(
        LocalDensity provides density,
        LocalConfiguration provides config,
        LocalViewScale provides scale,
        content = content,
    )
}

/**
 * Colours the status and navigation bar icons for a [dark] (light icons) or light background.
 * [CandeaTheme] already does this; call it again for a screen that is always dark.
 */
@Composable
fun CandeaSystemBars(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view, dark) {
        val controller = view.context.findActivity()?.window?.let { WindowCompat.getInsetsController(it, view) }
        val previousStatus = controller?.isAppearanceLightStatusBars
        val previousNavigation = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = !dark
        controller?.isAppearanceLightNavigationBars = !dark
        onDispose {
            previousStatus?.let { controller.isAppearanceLightStatusBars = it }
            previousNavigation?.let { controller.isAppearanceLightNavigationBars = it }
        }
    }
}

/** Hides the status bar while [hidden] (photos and videos on a phone on its side); a swipe shows it for a moment. */
@Composable
fun CandeaStatusBarHidden(hidden: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view, hidden) {
        val controller = view.context.findActivity()?.window?.let { WindowCompat.getInsetsController(it, view) }
        if (hidden && controller != null) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars())
        }
        onDispose {
            if (hidden) controller?.show(WindowInsetsCompat.Type.statusBars())
        }
    }
}

/** The activity behind this context, through any wrappers. */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

// Keeps content clear of a camera hole at the side (the phone on its side).
@Composable
private fun ClearOfCutout(background: Color, content: @Composable () -> Unit) {
    if (LocalCutoutHandled.current) return content()
    val sides = WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
    Box(
        Modifier
            .drawBehind {
                val left = sides.getLeft(this, layoutDirection).toFloat()
                val right = sides.getRight(this, layoutDirection).toFloat()
                if (left > 0f) drawRect(background, size = Size(left, size.height))
                if (right > 0f) drawRect(background, topLeft = Offset(size.width - right, 0f), size = Size(right, size.height))
            }
            .windowInsetsPadding(sides),
    ) {
        CompositionLocalProvider(LocalCutoutHandled provides true, content = content)
    }
}
