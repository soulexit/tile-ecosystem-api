# 1. Design

The style is content first: large lowercase type, flat colour, no decoration that doesn't carry
information, and motion that tells you where things came from.

## Colour

- **Background:** black in the dark theme, white in the light one. Nothing in between.
- **Accent:** one colour for the whole app (see [Accent and theme](05-accent-and-theme.md)). Tiles, selected
  items, links, switches and progress use it. Don't introduce other brand colours.
- **Text:** three levels only: primary (white / black), secondary (about 60% grey) and tertiary (about 40%).
  On accent backgrounds text is always white.
- **Band:** a near-black band (`#222222`) holds people's photos and names on tiles (see messaging).
- Never hard-code white or black in components; take them from your theme so both themes work.

## Type

- Font: **Selawik** (open source, SIL Open Font License), or a clean humanist sans if you can't bundle it.
- Light weight for large text (titles, big numbers), normal for body text.
- **Titles and labels are lowercase**: page titles, section headers, buttons, menu items. App names keep
  their capitals and are shown in uppercase above a page title.
- Use your users' locale for casing: in Turkish, `"i".uppercase()` is `"İ"`.

| Role | Size | Weight |
|---|---|---|
| App title (above the page) | 14–16sp, uppercase | semibold |
| Page title | 56–64sp | light |
| Section header | 24–28sp | light, accent colour |
| Item title | 20–24sp | light |
| Body, item detail | 14–16sp | normal, secondary colour |

## Layout

- **Pages** have a small uppercase app title, a big lowercase page title, then content. Several related
  pages side by side become a **pivot**: swipe between them; their titles sit in a row, the current one
  bright, the rest dim.
- Align text to a strong left edge (16–24dp margin). Let content run off the right edge to hint there's more.
- **No rounded corners** on tiles, fields, buttons or pictures. The one exception: round buttons on the
  bottom app bar (and a media tile's play button).
- **No shadows or elevation.** Layers are shown with motion and solid colour, not depth.
- **Compact buttons:** sized to their text, beside or below what they act on; avoid full-width buttons.
- **Menus open where you hold:** long-press an item for its menu; prefer this to overflow buttons.
- Confirm actions in place (a check mark or "saved" next to the control), not with toasts.

## Motion

- **Turnstile** when opening and leaving pages: items swing in from the left edge, one after another.
- **Continuum:** the tapped item's title lifts out and becomes the next page's title.
- Tiles **flip** (rotate on their horizontal axis), **slide** (new content pushes up from below) or play
  their category's own animation (see [Categories](03-categories.md)).
- Ease out fast, settle slowly (fast-out-slow-in). Most transitions take 250–450 ms.
- Never animate everything at once: stagger by 30–60 ms, and give each tile its own start delay.

## Words

- Short, friendly, lowercase: "add a song", not "Add Song".
- Say what happens, not how it works.
- Every visible string belongs in string resources so it can be translated; check long languages
  (Turkish, German) on a narrow screen.
