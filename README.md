# TEA: Tile Ecosystem API

TEA helps you build Android apps in Candea's style: bold typography, flat colour and live tiles that show
what's new without opening the app. It is open source under the [Apache License 2.0](LICENSE).

Candea is a launcher and set of apps built around live tiles ([candea.xyz](https://candea.xyz)). TEA
describes how those tiles look and move, which kinds of tiles exist, and how your app can light up its tile
on a phone that runs Candea.

![Candea on a phone: start, lock screen, people and messaging](images/phone/candea-on-a-phone.jpg)

*Candea on a phone, with sample content: start, lock screen, people and messaging.*

## Status

TEA is at an early stage. Today it is a **design guide**, a **tile catalog**, a **Compose library** with
Candea's own controls, theme and glyphs ([`tea-core`](tea-core), [`tea-controls`](tea-controls), and a
[`sample`](sample) app), plus an [AI agent prompt](agent/PROMPT.md) that brings an existing or new app into
this style. A direct tile API will follow; until then your app reaches Candea's tiles through standard Android features
(notifications, media sessions, the calendar, the app icon), as described in
[Candea today](docs/04-candea-today.md).

## Contents

| Guide | What it covers |
|---|---|
| [1. Design](docs/01-design.md) | Colour, type, layout, motion and the rules that keep apps consistent |
| [2. Tiles](docs/02-tiles.md) | Sizes, anatomy, labels, counts, backgrounds and timings |
| [3. Categories](docs/03-categories.md) | 16 tile styles (messaging, news, people, media…), each with its own animation |
| [4. Candea today](docs/04-candea-today.md) | What Candea already reads from your app to fill its tile |
| [5. Accent and theme](docs/05-accent-and-theme.md) | All of Candea's accents (with previews), dark and light, how to choose |
| [6. Reading Candea's theme](docs/06-reading-candeas-theme.md) | Follow the user's Candea accent, theme, view size and 12/24-hour clock live |
| [7. Glyphs](docs/07-glyphs.md) | How Candea uses glyphs, every glyph, adding more |
| [8. The TEA library](docs/08-library.md) | Candea's own controls, theme, glyphs and fonts, ready to use in Compose |
| [9. What you can build](docs/09-what-you-can-build.md) | Example apps made only from the controls: car mode, health, smart home, finance, social |
| [Agent prompt](agent/PROMPT.md) | Paste into an AI coding agent: it asks you a few questions, then converts your app |

## Using the agent prompt

1. Open your app's project in an AI coding agent (any agent that can read files and run commands).
2. Paste the contents of [`agent/PROMPT.md`](agent/PROMPT.md).
3. Answer its questions: which tile categories fit your app, your accent (fixed, Candea's, the phone's or
   the user's choice), dark or light, and which screens to convert.
4. Review its changes; it builds the app and checks the rules in this guide before it finishes.

## Contributing

Issues and pull requests are welcome: new tile categories, corrections to the guide, and examples. Keep text
in plain English and add a picture for anything visual.
