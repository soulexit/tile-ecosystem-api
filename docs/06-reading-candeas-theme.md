# 6. Reading Candea's theme

Candea shares its look with every app, so the whole phone stays on one theme: accent or mood, dark or
light, view size (text and layout scale) and tile motion. Any app can read it; no permission is needed.

## The theme row

`content://candea.settings/theme` returns one row:

| Column | Example | Meaning |
|---|---|---|
| `version` | `1` | Changes only if a column's meaning changes. New columns may be added at any time |
| `accent` | `#0050EF` | The accent as `#RRGGBB`. With a mood, its middle colour |
| `mood` | `sunset` | The mood's name (`warm`, `cold`, `sunset`, `aurora`), or empty for a plain accent |
| `mood_colors` | `#FDBB2D,#E94057,#8A2387` | The mood's colours, top left to bottom right; empty without a mood |
| `theme` | `dark` | `dark` or `light`: the theme in effect now |
| `theme_setting` | `follow_phone` | What the user chose: `dark`, `light` or `follow_phone` |
| `scale` | `1.00` | Scale for text and layout: `0.85` (small), `1.00` (medium), `1.15` (large) |
| `view_size` | `medium` | `small`, `medium` or `large` |
| `tile_motion` | `normal` | How tiles move: `normal`, `slow` or `still` (still: no animations) |
| `font` | `Selawik` | Candea's typeface |

Unknown columns may appear in later versions; read columns by name, never by position.

## Setup

On Android 11 and later, declare that your app looks for Candea's settings, in `AndroidManifest.xml`:

```xml
<queries>
    <provider android:authorities="candea.settings" />
</queries>
```

## Reading it (Kotlin)

```kotlin
data class CandeaLook(
    val accent: Int,            // ARGB
    val moodColors: List<Int>,  // empty without a mood
    val dark: Boolean,
    val scale: Float,
    val stillTiles: Boolean,
)

object CandeaLookReader {
    val URI: Uri = Uri.parse("content://candea.settings/theme")

    /** Candea's look, or null when Candea isn't installed (use your own defaults then). */
    fun read(context: Context): CandeaLook? = runCatching {
        context.contentResolver.query(URI, null, null, null, null)?.use { c ->
            if (!c.moveToFirst()) return@use null
            fun text(column: String) = c.getColumnIndex(column).takeIf { it >= 0 }?.let { c.getString(it) }.orEmpty()
            CandeaLook(
                accent = Color.parseColor(text("accent").ifEmpty { "#0050EF" }),
                moodColors = text("mood_colors").split(',').filter { it.isNotBlank() }.map { Color.parseColor(it) },
                dark = text("theme") != "light",
                scale = text("scale").toFloatOrNull() ?: 1f,
                stillTiles = text("tile_motion") == "still",
            )
        }
    }.getOrNull()
}
```

`Color` here is `android.graphics.Color`. In Compose, turn the ints into `androidx.compose.ui.graphics.Color(argb)`.

## Following changes

Candea notifies the row when the user changes anything. Watch it and redraw:

```kotlin
val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
    override fun onChange(selfChange: Boolean) {
        look = CandeaLookReader.read(context)
    }
}
context.contentResolver.registerContentObserver(CandeaLookReader.URI, false, observer)
// …and unregisterContentObserver(observer) when your screen or app goes away.
```

In Compose, keep the look in state (for example a `mutableStateOf` in a ViewModel), register the observer
in a `DisposableEffect`, and wrap your app's theme in it.

## Using the values

- **Accent / mood:** your theme's accent. With mood colours, draw large accent areas (tiles, headers)
  with a linear gradient from top left to bottom right across the screen; use `accent` for small things.
- **Theme:** black or white background (see [Accent and theme](05-accent-and-theme.md)).
- **Scale:** multiply your text sizes and spacing by it. In Compose, provide a `Density` with
  `density * scale` and `fontScale * scale` around your content, as Candea's own apps do.
- **Tile motion:** with `still`, show live content without animation; with `slow`, double your animation
  delays.
- **Font:** bundle Selawik (SIL Open Font License) to match Candea's text.

Reading the theme is read-only; apps can't change Candea's settings.
