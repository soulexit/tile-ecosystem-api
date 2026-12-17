package candea.core

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * The look the user chose in Candea: its accent (plain or gradient), dark or light, view size and
 * tile motion. Read from Candea's public theme row, `content://candea.settings/theme`, which any
 * app may read (declare `<queries><provider android:authorities="candea.settings" /></queries>`
 * in your manifest for Android 11 and later).
 */
@Immutable
data class CandeaLook(
    /** The accent; for a gradient accent, its middle colour. */
    val accent: Color,
    /** The accent's name ("cobalt", "soft teal", "sunset"…), or empty. */
    val accentName: String,
    /** A gradient accent's colours, top left to bottom right; empty for a plain accent. */
    val gradient: List<Color>,
    /** The theme in effect now. */
    val dark: Boolean,
    /** The view size's scale: 0.85, 1.0 or 1.15. */
    val scale: Float,
    /** "normal", "slow" or "still". */
    val tileMotion: String,
    /** Times as 24-hour (18:30) or 12-hour (6:30 PM), as Candea writes them; null on a Candea without the clock column. */
    val clock24: Boolean? = null,
) {
    /** Whether to write times as 24-hour: Candea's choice, else the phone's. */
    fun use24Hour(context: Context): Boolean = clock24 ?: android.text.format.DateFormat.is24HourFormat(context)

    /** Live tiles and moving backgrounds should stay still. */
    val stillTiles: Boolean get() = tileMotion == "still"

    companion object {
        val URI: Uri = Uri.parse("content://candea.settings/theme")

        /** Candea's look, or null when Candea isn't installed or can't be read. */
        fun read(context: Context): CandeaLook? = runCatching {
            context.contentResolver.query(URI, null, null, null, null)?.use { c ->
                if (!c.moveToFirst()) return@use null
                fun text(column: String) = c.getColumnIndex(column).takeIf { it >= 0 }?.let { c.getString(it) }.orEmpty()
                fun color(hex: String) = Color(android.graphics.Color.parseColor(hex.trim()))
                CandeaLook(
                    accent = text("accent").takeIf { it.isNotEmpty() }?.let(::color) ?: CandeaAccents.Cobalt.color,
                    accentName = text("accent_name"),
                    gradient = text("accent_gradient").split(',').filter { it.isNotBlank() }.map(::color),
                    dark = text("theme") != "light",
                    scale = text("scale").toFloatOrNull() ?: 1f,
                    tileMotion = text("tile_motion").ifEmpty { "normal" },
                    clock24 = text("clock").takeIf { it.isNotEmpty() }?.let { it == "24h" },
                )
            }
        }.getOrNull()
    }
}

/** Candea's look, updated live while the user changes it in Candea; null without Candea. */
@Composable
fun rememberCandeaLook(): CandeaLook? {
    val context = LocalContext.current.applicationContext
    if (LocalInspectionMode.current) return null
    var look by remember { mutableStateOf(CandeaLook.read(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                look = CandeaLook.read(context)
            }
        }
        val registered = runCatching { context.contentResolver.registerContentObserver(CandeaLook.URI, false, observer) }.isSuccess
        onDispose { if (registered) context.contentResolver.unregisterContentObserver(observer) }
    }
    return look
}
