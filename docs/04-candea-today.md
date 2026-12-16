# 4. Candea today

Before TEA's tile API exists, Candea's launcher already fills tiles from what Android apps publish
anyway. Do these well and your tile comes alive on Candea, and your app works better on every launcher.

## Your glyph

Candea shows apps as one white glyph on the accent colour. It takes, in order:

1. your adaptive icon's **monochrome layer** (`<monochrome>` in `ic_launcher.xml`, Android 13's themed
   icons);
2. otherwise the white parts of your adaptive icon's foreground.

**Do:** add a monochrome layer: a single-colour version of your logo with no background, centred in the
safe zone (66 × 66dp of the 108dp canvas).

## Counts and live text

Your tile's count is the number of notifications your app is showing. Its live text is your newest
notification's title and text. Keep notifications honest: cancel them when the user has seen the content.

## Messaging tiles

Candea turns your newest message into the messaging tile. It looks, in order, for:

1. a notification built with **`NotificationCompat.MessagingStyle`**, with a `Person` per sender. Give the
   person a name and an **icon** (`IconCompat.createWithBitmap`): that's the photo on the tile (else your
   `setLargeIcon`);
2. a notification with `setCategory(Notification.CATEGORY_MESSAGE)`;
3. a channel whose id contains "message", "chat", "direct", "conversation", "dm" or "inbox".

Likes, comments and follows become the **activity** variant: use `CATEGORY_SOCIAL`, or a channel id with
"like", "comment", "follow", "mention" or "social". Put the person's picture in `setLargeIcon`.

## Media tiles

Candea reads your **media session** while it is playing (`MediaSessionCompat`, or Media3's
`MediaSession`):

- `METADATA_KEY_TITLE`, then `METADATA_KEY_ARTIST` (or `ALBUM_ARTIST`);
- artwork from `METADATA_KEY_ALBUM_ART`, else `ART`, else `DISPLAY_ICON` (at least 512 px for large tiles);
- the playback state must be playing; paused or stopped sessions leave the tile.

The planned **media with controls** tile will send play, pause, next, previous and stop through your
session's transport controls, so handle all of them.

## Calendar tiles

Candea's calendar tile reads Android's calendar (`CalendarContract`). If your app has events, write them to
a calendar there (with the user's permission) and they appear on the tile, whichever calendar app is
the user's default.

## Everything else

The other categories (timers, counters, progress, to-do lists, prices, travel, scores, maps) need TEA's
tile API, which will let your app send structured content for its category. Until then:

- design your tile with [the categories](03-categories.md) so it's ready;
- an ongoing notification with a clear title and text already shows as your tile's live text.
