package candea.core

// Synced from Candea (candea-core/src/main/java/candea/core/CandeaColors.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

// The colour definitions themselves. candea-check: allow-file hard-coded-color

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Brush

@Immutable
data class CandeaAccent(
    val name: String,
    val color: Color,
)

object CandeaAccents {
    val Lime = CandeaAccent("Lime", Color(0xFFA4C400))
    val Green = CandeaAccent("Green", Color(0xFF60A917))
    val Emerald = CandeaAccent("Emerald", Color(0xFF008A00))
    val Teal = CandeaAccent("Teal", Color(0xFF00ABA9))
    val Cyan = CandeaAccent("Cyan", Color(0xFF1BA1E2))
    val Cobalt = CandeaAccent("Cobalt", Color(0xFF0050EF))
    val Indigo = CandeaAccent("Indigo", Color(0xFF6A00FF))
    val Violet = CandeaAccent("Violet", Color(0xFFAA00FF))
    val Pink = CandeaAccent("Pink", Color(0xFFF472D0))
    val Magenta = CandeaAccent("Magenta", Color(0xFFD80073))
    val Red = CandeaAccent("Red", Color(0xFFE51400))
    val Amber = CandeaAccent("Amber", Color(0xFFF0A30A))
    val Gray = CandeaAccent("Gray", Color(0xFF6D6D6D))

    // Extended modern / pastel variants
    val SoftCyan = CandeaAccent("Soft Cyan", Color(0xFF7EC8E3))
    val SoftGreen = CandeaAccent("Soft Green", Color(0xFF98D8A8))
    val SoftViolet = CandeaAccent("Soft Violet", Color(0xFFB39DDB))
    val SoftPink = CandeaAccent("Soft Pink", Color(0xFFF48FB1))
    val SoftAmber = CandeaAccent("Soft Amber", Color(0xFFFFCC80))
    val SoftTeal = CandeaAccent("Soft Teal", Color(0xFF80CBC4))

    val classic = listOf(Lime, Green, Emerald, Teal, Cyan, Cobalt, Indigo, Violet, Pink, Magenta, Red, Amber, Gray)
    val pastel = listOf(SoftCyan, SoftGreen, SoftViolet, SoftPink, SoftAmber, SoftTeal)
    val all = classic + pastel
}

/**
 * A gradient accent: the accent as a gradient of colours (warm, cold…). Tiles share one sweep of it across the
 * start screen; titles, buttons and switches are drawn with it. The middle colour stands in
 * wherever one colour is needed (icons, notifications, other apps).
 */
@Immutable
data class CandeaGradient(val name: String, val colors: List<Color>) {
    val accent: Color get() = colors[colors.size / 2]
}

object CandeaGradients {
    val Warm = CandeaGradient("Warm", listOf(Color(0xFFFFA000), Color(0xFFFF4E50), Color(0xFFC2185B)))
    val Cold = CandeaGradient("Cold", listOf(Color(0xFF00C6FF), Color(0xFF2F6BFF), Color(0xFF6A3DE8)))
    val Sunset = CandeaGradient("Sunset", listOf(Color(0xFFFDBB2D), Color(0xFFE94057), Color(0xFF8A2387)))
    val Aurora = CandeaGradient("Aurora", listOf(Color(0xFF00E0A1), Color(0xFF00A8C6), Color(0xFF3A4FD9)))

    val all = listOf(Warm, Cold, Sunset, Aurora)

    fun named(name: String?): CandeaGradient? = all.firstOrNull { it.name == name }
}

/** Every colour a Candea screen uses. Read it through `CandeaTheme.colors`; never hard-code colours. */
@Immutable
data class CandeaColorScheme(
    val accent: Color,
    /** The page itself. */
    val background: Color,
    val tileBackground: Color,
    /** Text, icons, outlines and app bar buttons. */
    val textPrimary: Color,
    /** Labels and details under a title. */
    val textSecondary: Color,
    /** Hints, inactive pivot titles, empty-state messages. */
    val textTertiary: Color,
    /** Anything drawn on the accent colour (tiles, selected cells). */
    val textOnAccent: Color,
    /** Bars and panels: app bar, message box. */
    val chrome: Color,
    /** Inactive cells and switches: unselected wheel cells, unavailable letters. */
    val control: Color,
    val fieldBackground: Color,
    val fieldBackgroundFocused: Color,
    val fieldText: Color,
    /** Dims the page behind a message box. */
    val scrim: Color,
    /** The status bar and navigation bar: black in the dark theme, the app bar's grey in the light. */
    val systemBar: Color = background,
    /** The action center's panel (black in the dark theme, the app bar's grey in the light), and its quick actions that are off. */
    val panel: Color = chrome,
    val panelTile: Color = control,
    /** The gradient accent's colours when one is chosen (Candea Settings > personalization); empty for a plain accent. */
    val accentGradient: List<Color> = emptyList(),
    /** The dark band behind a sender's photo and name on a message tile; the same in both themes. */
    val tileBand: Color = Color(0xFF222222), // candea-check: allow hard-coded-color
) {
    /** Whether a gradient accent is on: titles and labels are then written in it too. */
    val hasGradient: Boolean get() = accentGradient.size > 1

    /** The accent to fill with: the gradient accent corner to corner, or the plain accent. */
    val accentBrush: Brush get() = if (hasGradient) Brush.linearGradient(accentGradient) else SolidColor(accent)

    /** The accent along a line of text or a bar: the gradient accent left to right, or the plain accent. */
    val accentAcross: Brush get() = if (hasGradient) Brush.horizontalGradient(accentGradient) else SolidColor(accent)

    /** For a title or label: written in the gradient accent when one is on, else in [otherwise]. Pass as `style`. */
    fun gradientText(otherwise: Color): androidx.compose.ui.text.TextStyle =
        if (hasGradient) androidx.compose.ui.text.TextStyle(brush = accentAcross) else androidx.compose.ui.text.TextStyle(color = otherwise)
}

fun candeaDarkColorScheme(accent: Color = CandeaAccents.Cobalt.color) = CandeaColorScheme(
    accent = accent,
    background = Color.Black,
    tileBackground = accent,
    textPrimary = Color.White,
    textSecondary = Color.White.copy(alpha = 0.6f),
    textTertiary = Color.White.copy(alpha = 0.4f),
    textOnAccent = Color.White,
    chrome = Color(0xFF1F1F1F),
    control = Color(0xFF2E2E2E),
    fieldBackground = Color(0xFFBFBFBF),
    fieldBackgroundFocused = Color.White,
    fieldText = Color.Black,
    scrim = Color.Black.copy(alpha = 0.6f),
    panel = Color.Black,
    panelTile = Color(0xFF333333),
)

fun candeaLightColorScheme(accent: Color = CandeaAccents.Cobalt.color) = CandeaColorScheme(
    accent = accent,
    background = Color.White,
    tileBackground = accent,
    textPrimary = Color.Black,
    textSecondary = Color.Black.copy(alpha = 0.6f),
    textTertiary = Color.Black.copy(alpha = 0.4f),
    textOnAccent = Color.White,
    chrome = Color(0xFFDDDDDD),
    control = Color(0xFFE2E2E2),
    fieldBackground = Color(0xFFE6E6E6),
    fieldBackgroundFocused = Color.White,
    fieldText = Color.Black,
    scrim = Color.Black.copy(alpha = 0.4f),
    systemBar = Color(0xFFDDDDDD),
    panel = Color(0xFFDDDDDD),
    panelTile = Color(0xFFC4C4C4),
)

val LocalCandeaColors = staticCompositionLocalOf { candeaDarkColorScheme() }
