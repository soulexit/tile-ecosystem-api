# 3. Tile categories

Each category is a tile style for one kind of app, with its own animation. Pick the one closest to what
your app does; an app can have more than one (a chat app with a media player could use messaging and
media). Pictures show the wide tile above and the medium tile below; the motion strips show the wide tile
over 3 seconds, one frame every half second.

| Category | For apps like | Status in Candea |
|---|---|---|
| [Messaging / mail](#messaging--mail) | chat, SMS, email, social | ✅ live today |
| [News](#news) | news, blogs, RSS, magazines | ✅ live today (Candea News) |
| [People](#people) | contacts, social, dating | ✅ Candea's own People tile |
| [Photos](#photos) | gallery, camera, cloud photos | ✅ Candea's own Photos tile |
| [Media / now playing](#media--now-playing) | music, radio, podcasts, video | ✅ live today |
| [Media with controls](#media-with-controls) | the same, with buttons | 🔜 planned |
| [Calendar / agenda](#calendar--agenda) | calendars, schedules, bookings | ✅ live today |
| [Weather](#weather) | weather, air quality | ✅ Candea's own Weather tile |
| [Alarm / timer / countdown](#alarm--timer--countdown) | clocks, cooking, deliveries | 🔜 planned |
| [Counter](#counter) | fitness, habits, points | 🔜 planned |
| [Progress](#progress) | downloads, uploads, goals | 🔜 planned |
| [To-do list](#to-do-list) | tasks, shopping lists, notes | 🔜 planned |
| [Stocks / prices](#stocks--prices) | markets, crypto prices, currency | 🔜 planned |
| [Travel / transit](#travel--transit) | flights, trains, buses | 🔜 planned |
| [Sports score](#sports-score) | live scores, fantasy leagues | 🔜 planned |
| [Location / maps](#location--maps) | maps, ride hailing, delivery tracking | 🔜 planned |

"Live today" means Candea fills that tile from your app already, through standard Android features (see
[Candea today](04-candea-today.md)). "Planned" categories need TEA's tile API, which is coming; design for
them now and your app will be ready.

---

## Messaging / mail

![Messaging](../images/categories/messaging.png)

- **Content:** sender, message text, sender photo (optional), count of unread.
- **Wide:** the photo fills the top cell of a 1 × 2 column on the dark band; the sender's initial fills the
  cell below. Name and two lines of text beside it.
- **Large:** photo and name on a 4 × 1 band across the top; the message below, from the left edge.
- **Activity** variant (likes, follows, comments): small photo beside "who did what"; the app's glyph and
  count at the bottom right.
- **Animation:** the band slides in from the left, the photo inside it a little behind (parallax), then the
  text rises in.

## News

![News](../images/categories/news.png)

- **Content:** headline, source, picture.
- The picture fills the tile, darkened; the headline sits over it, bigger on larger tiles; source and app
  name below. A band variant puts the headline on a dark band under the picture.
- **Animation:** the next story slides up from below.

## People

![People](../images/categories/people.png)

- **Content:** a list of people's photos.
- A mosaic of square photos; three rows on medium and wide.
- **Animation:** one photo in the mosaic flips over to another. ([motion](../images/motion/people.png))

## Photos

![Photos](../images/categories/photos.png)

- **Content:** a set of pictures.
- One picture fills the tile.
- **Animation:** the picture slowly zooms and pans; the next one slides up. ([motion](../images/motion/photos.png))

## Media / now playing

![Media](../images/categories/media.png)

- **Content:** title, artist, album, artwork, playing state.
- **Wide:** artwork in the left square, text on the right. **Medium:** artwork fills the tile, title and
  artist on the dark band at the top.
- **Animation:** the title slides in; small bars move with the music while it plays.
  ([motion](../images/motion/media.png))

## Media with controls

![Media with controls](../images/categories/media-controls.png)

- Same content as media, plus the song's place and four buttons: previous, play / pause, next, stop.
- The play button is the one round button (as on an app bar); the others are plain glyphs. Each button
  is at least 40dp for the finger.
- **Animation:** the play button fills while pressed and turns into pause; the place bar moves along.
  ([motion](../images/motion/media-controls.png))

## Calendar / agenda

![Calendar](../images/categories/calendar.png)

- **Content:** today's date, the next events (title, time, place).
- **Animation:** events drop in under the date, one after another. ([motion](../images/motion/calendar.png))

## Weather

![Weather](../images/categories/weather.png)

- **Content:** temperature, place, condition, a short forecast (wide).
- The sky is the background: its colours follow the time of day and the weather.
- **Animation:** clouds drift across, the sun glows; rain and snow fall. ([motion](../images/motion/weather.png))

## Alarm / timer / countdown

![Timer](../images/categories/timer.png)

- **Content:** the time left or the next alarm, a label, progress (wide).
- **Animation:** digits roll up as they change. ([motion](../images/motion/timer.png))

## Counter

![Counter](../images/categories/counter.png)

- **Content:** one number, what it counts, a short detail.
- **Animation:** the number counts up to its value. ([motion](../images/motion/counter.png))

## Progress

![Progress](../images/categories/progress.png)

- **Content:** what's in progress, the amount done, the total.
- A ring on medium tiles, a bar on wide ones.
- **Animation:** the ring or bar fills. ([motion](../images/motion/progress.png))

## To-do list

![To-do list](../images/categories/todo.png)

- **Content:** the top three items, how many are left.
- Square check boxes; done items are ticked, struck through and dimmed.
- **Animation:** the done item is ticked and struck through. ([motion](../images/motion/todo.png))

## Stocks / prices

![Stocks](../images/categories/stocks.png)

- **Content:** name, value, change, recent values for the graph.
- **Animation:** the graph draws itself from left to right. ([motion](../images/motion/stocks.png))

## Travel / transit

![Travel](../images/categories/travel.png)

- **Content:** flight or line number, destination, gate or platform, time, status.
- Letters sit on small dark flaps, like a departure board.
- **Animation:** letters flip in one by one. ([motion](../images/motion/travel.png))

## Sports score

![Sports](../images/categories/sports.png)

- **Content:** two teams (badge and short name), the score, the minute.
- **Animation:** the new score flips over and a "goal" band flashes. ([motion](../images/motion/sports.png))

## Location / maps

![Location](../images/categories/location.png)

- **Content:** a map around a place, a pin, a short line ("home · 12 min").
- **Animation:** the pin drops onto the map and bounces, then the line fades in.
  ([motion](../images/motion/location.png))
