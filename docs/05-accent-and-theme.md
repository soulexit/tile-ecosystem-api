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

White text sits on every accent. On the soft accents check contrast for small text; use the normal
(bold) weight below 14sp.

## Three ways to choose the accent

1. **Fixed:** your brand's accent from the palette, the same everywhere.
2. **Follow the phone's accent:** on Android 12 and later, read the system accent
   (`android.R.color.system_accent1_500` or Compose's `dynamicDarkColorScheme(context).primary`) and use
   it as your accent; on older phones fall back to your fixed accent.
3. **User's choice:** a palette page in your settings, defaulting to 1 or 2.

Following Candea's own accent setting directly is planned for TEA's API. Candea keeps its settings
private to its own apps today; when it opens them, apps that choose option 2 will switch over without
changes to their design.

## Dark and light

- Offer dark (black background) and light (white background), and **follow the system** by default.
- Every colour comes from your theme: background, the three text levels, the accent, white-on-accent.
  Check every screen in both themes.
- Some screens are always dark (a lock screen, a camera, a video player); make them dark on purpose and
  leave the rest themed.
