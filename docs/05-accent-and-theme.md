# 5. Accent and theme

## The accent palette

Pick one accent for your app, or let the user pick. These are Candea's accents:

| Name | Colour | | Name | Colour |
|---|---|---|---|---|
| lime | `#A4C400` | | magenta | `#D80073` |
| green | `#60A917` | | red | `#E51400` |
| emerald | `#008A00` | | amber | `#F0A30A` |
| teal | `#00ABA9` | | gray | `#6D6D6D` |
| cyan | `#1BA1E2` | | soft cyan | `#7EC8E3` |
| cobalt | `#0050EF` | | soft green | `#98D8A8` |
| indigo | `#6A00FF` | | soft violet | `#B39DDB` |
| violet | `#AA00FF` | | soft pink | `#F48FB1` |
| pink | `#F472D0` | | soft amber | `#FFCC80` |
| | | | soft teal | `#80CBC4` |

### Moods

A mood is an accent made of a gradient. Tiles share one sweep of it across the start screen (each tile
shows its own part of the gradient); titles, buttons and switches are drawn with it. Wherever one colour
is needed (icons, notifications, a single control), use the **middle** colour.

| Mood | Colours (top left → bottom right) | Single colour |
|---|---|---|
| warm | `#FFA000` → `#FF4E50` → `#C2185B` | `#FF4E50` |
| cold | `#00C6FF` → `#2F6BFF` → `#6A3DE8` | `#2F6BFF` |
| sunset | `#FDBB2D` → `#E94057` → `#8A2387` | `#E94057` |
| aurora | `#00E0A1` → `#00A8C6` → `#3A4FD9` | `#00A8C6` |

Draw the gradient diagonally (linear, from the top-left corner to the bottom-right) across the whole
screen, not per tile.

White text sits on every accent. On the soft accents check contrast for small text; use the normal
(bold) weight below 14sp.

## Four ways to choose the accent

1. **Fixed:** your brand's accent (or mood) from the palette, the same everywhere.
2. **Follow Candea:** on phones with Candea, read Candea's accent, mood, theme and view size (see
   [Reading Candea's theme](06-reading-candeas-theme.md)) and update live when the user changes them.
3. **Follow the phone's accent:** on Android 12 and later, read the system accent
   (`android.R.color.system_accent1_500` or Compose's `dynamicDarkColorScheme(context).primary`).
4. **User's choice:** a palette page in your settings.

The recommended default is **2, then 3, then 1**: follow Candea when it's installed, else the phone's
accent, else your fixed accent.

## Dark and light

- Offer dark (black background) and light (white background), and **follow the system** by default.
- Every colour comes from your theme: background, the three text levels, the accent, white-on-accent.
  Check every screen in both themes.
- Some screens are always dark (a lock screen, a camera, a video player); make them dark on purpose and
  leave the rest themed.
