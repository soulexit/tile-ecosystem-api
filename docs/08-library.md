# 8. The TEA library

You don't need to build the controls yourself: TEA includes Candea's own, in Jetpack Compose. They are
the same code Candea's apps run, copied from Candea by `tools/sync_from_candea.py`.

| Module | What's in it |
|---|---|
| `tea-core` | `CandeaTheme` (follows Candea's accent, theme and view size live), colours and all accents, Selawik typography, `CandeaIcons` (every glyph), `CandeaLevelBar`, `CandeaProgressBar`, `CandeaLook` |
| `tea-controls` | Pages, pivots, panoramas, the app bar, buttons, check boxes, toggle switches, text and rich text fields, dropdowns, list pickers, date and time pickers and wheels, message boxes, context menus, search page, letter headers and picker, photo viewer, folder browser, sound picker, timeline |
| `sample` | A small app built only from TEA |

## Adding it to your app

TEA isn't published to Maven yet. Until it is, include the modules from a checkout:

```kotlin
// settings.gradle.kts
include(":tea-core", ":tea-controls")
project(":tea-core").projectDir = file("../tile-ecosystem-api/tea-core")
project(":tea-controls").projectDir = file("../tile-ecosystem-api/tea-controls")

// app/build.gradle.kts
dependencies {
    implementation(project(":tea-controls"))
}
```

Requirements: Android 10 (API 29) or later, Kotlin 2.0, Jetpack Compose, JDK 17.

## A first screen

```kotlin
setContent {
    CandeaTheme {   // follows Candea; without Candea, the phone's accent and dark mode
        CandeaPivot(
            appTitle = "MY APP",
            titles = listOf("inbox", "sent"),
            appBar = { CandeaAppBarButton(CandeaIcons.Add, "new") { /* … */ } },
        ) { page ->
            Column(Modifier.padding(horizontal = 24.dp)) {
                CandeaToggleSwitch(checked = on, onCheckedChange = { on = it })
                CandeaProgressBar(progress = null)    // dots while waiting
                CandeaButton("save", onClick = { /* … */ }, compact = true)
            }
        }
    }
}
```

`CandeaTheme(accent = …)` fixes your accent; `CandeaTheme(accentSource = AccentSource.FollowPhone)` uses
the phone's accent instead of Candea's; `darkTheme = true` keeps a screen dark.

## Controls at a glance

| Need | Use |
|---|---|
| A full screen | `CandeaPage` (one page), `CandeaPivot` (swipe between pages), `CandeaPanorama` |
| Actions | `CandeaAppBar` with `CandeaAppBarButton`s (round glyph buttons) and a menu |
| Buttons | `CandeaButton` (`compact = true` beside content) |
| On/off | `CandeaToggleSwitch`, `CandeaCheckBox` |
| Text | `CandeaTextField`, `CandeaRichTextField` (bold, italic, lists, kept as plain text) |
| One of a few | `CandeaDropdown` (opens in place) |
| One of many | `CandeaListPickerPage` (a full page) |
| Dates and times | `CandeaDatePickerPage`, `CandeaTimePickerPage`, `CandeaScrollWheel`, date and time rows |
| Questions | `CandeaMessageBox` |
| Item actions | `CandeaContextMenu` (tap and hold) |
| Levels | `CandeaLevelBar` (tap or drag to set) |
| Progress | `CandeaProgressBar` (a fraction, or dots while waiting), `CandeaTimeline` (a song or video's place) |
| Long lists | `CandeaLetterHeader`, `CandeaLetterPicker` (jump by letter), `CandeaSearchPage` |
| Pictures | `CandeaPhotoViewer` (swipe through, zoom) |
| Files and sounds | `CandeaFolderBrowserPage`, `CandeaSoundPickerPage` |

All text in the controls is translated into English and Turkish; add your languages in your app's
`values-xx/strings.xml` with the same names to override them.

## Keeping it in step with Candea

Maintainers: run `python3 tools/sync_from_candea.py /path/to/candea`, then `./gradlew :sample:assembleDebug`.
Candea is the source of truth for copied files; TEA's own files (`CandeaTheme`, `CandeaLook`,
`CandeaProgressBar`) live only here.

## Licences

TEA's code is Apache 2.0. Selawik is under the SIL Open Font License and the glyphs under MIT; their
notices are in [`licenses/`](../licenses). Ship them with your app.
