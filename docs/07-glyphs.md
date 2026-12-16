# 7. Glyphs

Candea draws every icon as a **glyph**: one flat colour, no shading, no outline box. Glyphs come from
[Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons) (MIT licence), drawn on a
24 × 24 grid.

## How Candea uses them

| Where | Style | Size | Colour |
|---|---|---|---|
| Tiles, app list, app glyphs | **filled** | about 40dp on a medium tile, 24dp in the app list | white on the accent |
| App bar buttons, list actions, menus | **regular** (outlined) | 18–20dp | text primary |
| Inline in text rows (date, time, place) | regular | 20–24dp | text secondary |
| Status and small indicators | filled | 14–16dp | text primary |

- **One colour only.** Tint glyphs with your theme's colours; never use multicolour icons in the UI.
- **Glyphs fill their box.** Give them the size above; they don't carry padding of their own.
- **Round only on the app bar:** app bar buttons are a glyph in a thin circle. Everywhere else glyphs
  sit on nothing, or on a square of accent colour.
- **Filled for things, regular for actions:** the Music app is a filled note; "add" on its app bar is a
  regular plus.

## Using Candea's glyphs

The TEA library includes all of Candea's glyphs as vector drawables:

```kotlin
Icon(painterResource(CandeaIcons.Calendar), contentDescription = null,
    tint = CandeaTheme.colors.textOnAccent, modifier = Modifier.size(40.dp))

CandeaAppBarButton(CandeaIcons.Add, stringResource(R.string.add)) { /* … */ }
```

`CandeaIcons.all` maps every glyph's name to its drawable, for pickers and catalogs.

![Glyphs, part 1](../images/glyphs-1.png)
![Glyphs, part 2](../images/glyphs-2.png)

## Adding more glyphs

1. Find the glyph in [Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons): the
   `_24_filled` SVG for things, `_24_regular` for actions.
2. Import it with Android Studio (File > New > Vector Asset > Local file), or convert the SVG yourself.
3. **Check arc flags:** Android's path parser misreads packed flags like `a1 1 0 01-2 0`. Write them out
   (`a 1 1 0 0 1 -2 0`), or the glyph draws mangled.
4. Name it like the others (`ic_<app>_<name>.xml`), with `android:fillColor="#FFFFFFFF"`, and tint it in
   code.
5. Keep the MIT licence notice (in [`licenses/`](../licenses)) with your app.

## Your app's own glyph

Your launcher icon becomes a glyph on Candea's start screen and app list. Add a **monochrome layer** to
your adaptive icon (see [Candea today](04-candea-today.md#your-glyph)): a one-colour version of your logo,
no background, inside the 66 × 66dp safe zone.

## Brand logos

For other companies' logos (share targets, sign-in buttons) Candea uses
[Simple Icons](https://simpleicons.org) (CC0). The icons are free, but the logos are their owners'
trademarks: follow each brand's guidelines and use them only to refer to that brand.
