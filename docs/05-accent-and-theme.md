# 5. Accent and theme

## The accents

Pick one accent for your app, or let the user pick (or follow Candea, below). These are all of Candea's
accents: thirteen colours, six soft colours and four gradients.

![All accents](../images/accents/palette.png)

| | Accent | Colour |
|---|---|---|
| <img src="../images/accents/lime.png" width="48" height="24"> | lime | `#A4C400` |
| <img src="../images/accents/green.png" width="48" height="24"> | green | `#60A917` |
| <img src="../images/accents/emerald.png" width="48" height="24"> | emerald | `#008A00` |
| <img src="../images/accents/teal.png" width="48" height="24"> | teal | `#00ABA9` |
| <img src="../images/accents/cyan.png" width="48" height="24"> | cyan | `#1BA1E2` |
| <img src="../images/accents/cobalt.png" width="48" height="24"> | cobalt | `#0050EF` |
| <img src="../images/accents/indigo.png" width="48" height="24"> | indigo | `#6A00FF` |
| <img src="../images/accents/violet.png" width="48" height="24"> | violet | `#AA00FF` |
| <img src="../images/accents/pink.png" width="48" height="24"> | pink | `#F472D0` |
| <img src="../images/accents/magenta.png" width="48" height="24"> | magenta | `#D80073` |
| <img src="../images/accents/red.png" width="48" height="24"> | red | `#E51400` |
| <img src="../images/accents/amber.png" width="48" height="24"> | amber | `#F0A30A` |
| <img src="../images/accents/gray.png" width="48" height="24"> | gray | `#6D6D6D` |
| <img src="../images/accents/soft-cyan.png" width="48" height="24"> | soft cyan | `#7EC8E3` |
| <img src="../images/accents/soft-green.png" width="48" height="24"> | soft green | `#98D8A8` |
| <img src="../images/accents/soft-violet.png" width="48" height="24"> | soft violet | `#B39DDB` |
| <img src="../images/accents/soft-pink.png" width="48" height="24"> | soft pink | `#F48FB1` |
| <img src="../images/accents/soft-amber.png" width="48" height="24"> | soft amber | `#FFCC80` |
| <img src="../images/accents/soft-teal.png" width="48" height="24"> | soft teal | `#80CBC4` |

### Gradient accents

A gradient accent is an accent like the others, made of three colours. Tiles share one sweep of it
across the start screen (each tile shows its own part of the gradient); titles, buttons and switches are
drawn with it. Wherever one colour is needed (icons, notifications, a small control), use the **middle**
colour.

| | Accent | Colours (top left → bottom right) | Single colour |
|---|---|---|---|
| <img src="../images/accents/warm.png" width="48" height="24"> | warm | `#FFA000` → `#FF4E50` → `#C2185B` | `#FF4E50` |
| <img src="../images/accents/cold.png" width="48" height="24"> | cold | `#00C6FF` → `#2F6BFF` → `#6A3DE8` | `#2F6BFF` |
| <img src="../images/accents/sunset.png" width="48" height="24"> | sunset | `#FDBB2D` → `#E94057` → `#8A2387` | `#E94057` |
| <img src="../images/accents/aurora.png" width="48" height="24"> | aurora | `#00E0A1` → `#00A8C6` → `#3A4FD9` | `#00A8C6` |

Draw the gradient diagonally (linear, from the top-left corner to the bottom-right) across the whole
screen, not per tile.

White text sits on every accent. On the soft accents check contrast for small text; use the normal
(bold) weight below 14sp.

## Four ways to choose the accent

1. **Fixed:** your brand's accent from the list above, the same everywhere.
2. **Follow Candea:** on phones with Candea, read Candea's accent, theme and view size (see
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
