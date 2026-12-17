# 9. What you can build

Every screen here is made only from Candea's controls in the [TEA library](08-library.md): pivots, app
bars, buttons, toggle switches, level bars, tiles and glyphs. Nothing new was drawn for them, and they
follow the user's accent and theme like Candea's own apps. Use them as a starting point for your own.

Names, places and figures are sample content; the photos are from Pexels (see
[CREDITS](../images/CREDITS.md)).

## Car mode

A launcher for the dashboard, laid out sideways: the next turn in an accent panel, what's playing with
big round controls, and four big tiles you can tap while driving.

![Car mode](../images/ideas/car.png)

Built from: accent panels, `CandeaLevelBar` for the song's place, round glyph buttons (the app bar's
style, made bigger), accent tiles with `CandeaIcons`.

## Health app

Steps, heart rate and the week at a glance, and a run screen you can read mid-stride.

![Health app](../images/ideas/health.png)

Built from: `CandeaPivot` with an app bar, big light numbers in Selawik, `CandeaLevelBar` for goals,
square bars in the accent for the week, round pause and stop buttons.

## Smart home app

Rooms as pivot pages: the temperature with cooler and warmer buttons, devices with switches, a
brightness bar, and scenes as small tiles.

![Smart home app](../images/ideas/home.png)

Built from: `CandeaPivot`, compact `CandeaButton`s, `CandeaToggleSwitch`, `CandeaLevelBar`, accent tiles.

## Finance app

Balances, the month's budget, recent payments, and where the money went.

![Finance app](../images/ideas/finance.png)

Built from: `CandeaPivot`, large light figures, `CandeaLevelBar` for the budget, one bar split into
accent shades for categories, square month bars.

## Social app

A feed of friends' posts and pictures, and a profile with a photo grid.

![Social app](../images/ideas/social.png)

Built from: `CandeaPivot` with post and search on the app bar, square photos (no rounded corners, not
even on faces), `Heart` and `Chat` glyphs, a compact "edit profile" button.

## And more

A recipe book with a cooking timer on its tile. A podcast player. A boarding pass that flips to the
gate. A team's to-do list. If it has a list, a number or a picture, it fits: pick a
[tile style](03-categories.md) and start from [the library](08-library.md).
