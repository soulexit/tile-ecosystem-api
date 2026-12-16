# 2. Tiles

A tile is your app's place on the start screen. It shows the app's glyph and name, and when there's
something new it comes alive: a message, a song, the next event.

## Sizes

The start screen is a grid of square cells (6 columns on phones, 8 on wide screens), with an 8dp gap.

| Size | Cells | Shows |
|---|---|---|
| Small | 1 × 1 | The glyph and a count. No name, no live content except a picture |
| Medium | 2 × 2 | The glyph and name, or live content with the name underneath |
| Wide | 4 × 2 | Live content with room for a photo column, title, detail and the name |
| Large | 4 × 4 | Live content with a header band and several lines below |

Design every category for medium and wide at least; large is welcome, small is the glyph only. Users choose
the size, so all of them must look finished.

## Anatomy

- **Glyph:** one colour (white), drawn on the accent. About 40dp on a medium tile, 18–20dp in corners.
- **Name:** bottom left, 8dp from the edges, 14sp light. Always visible on medium and larger.
- **Count:** bottom right with a small glyph (16dp) when there's live content; beside the big glyph when not.
- **Content area:** 8–10dp padding. Scale text with the cell size, never fixed pixel sizes.
- **Photos on tiles** keep their square shape and fill whole cells: a 1 × 1 cell on a wide tile, a 4 × 1
  band across a large one.
- **Initials:** a person without a photo gets their first letter, uppercased in their language, centred in
  the cell, light weight.

## Backgrounds

Every tile size and every style can take any of these backgrounds; the app picks one, and the user may
override it on the start screen:

- the accent colour (default);
- a fixed colour from the [accent palette](05-accent-and-theme.md);
- a picture (darkened about 40% so white text stays readable), such as album art or a news photo;
- the start screen's own wallpaper showing through the tile.

Keep a dark shade under text placed on pictures (a gradient from transparent to 50% black, 44dp high).

## Live content and timing

- A tile with live content alternates between its front (glyph and name) and its content.
- First change about 1.5 s after the start screen appears; then hold each face about 2 s or more; each
  tile starts at a different moment so the screen never moves in step.
- New content **arrives**: the band or picture slides in first, the text follows 300–400 ms later.
- Respect battery saver and reduced motion: show the content still, without animation.

## Folders

Tiles can be grouped. A folder shows its tiles' live content in turn (up to three), sliding up from below.
