# build-good-android-apps — an agent skill

A reusable skill (SKILL.md format) that teaches an AI coding agent to build
dynamic, flexible, beautiful Android apps from any concept using real
Google Material 3 Expressive components — accessibility-first, adaptive
across phones, foldables, tablets and large displays, keyboard+mouse
optimized, Material You wallpaper colours, system font with Atkinson
Hyperlegible as a legibility choice.

## Use it

- **With OpenCode:** copy `SKILL.md` to your skills directory
  (e.g. `~/.config/opencode/skills/build-android-material3/SKILL.md` or the
  project skill path your client uses), then invoke the
  `build-android-material3` skill by name in any session.
- **With any agent:** point it at `SKILL.md` and say "follow this skill to
  build <your concept>".
- **Manual reading:** SKILL.md is the playbook; JOURNAL.md is the
  append-only log of hard-won lessons (each with evidence + the rule it became).

## Starter

`starter/` is a minimal, buildable Compose app that boots into the gallery.
Copy it to scaffold a new app: it compiles every component in `components/`
(as a source dir - one copy, no duplication), carries the theme/models/
drawables they need, and its debug APK is the proof the whole set builds
together.

## Components

`components/` holds vendor-copy Compose sources for everything the skill
teaches: the full first-party set from FNB Studio 2.1.113 (34 files) plus
`ComponentsGalleryScreen.kt` - a live gallery of 61 sections covering the
stock Material 3 Expressive components and the first-party ones - so a new
app can be scaffolded by copying the folder and adjusting package lines.
See `components/README.md` for the index.

### Liquid glass kit

A second set, built on BLOO's liquid glass (refraction, rim, tilt sheen, held
drop) with one switch between two looks:

- **Glass:** cards, bars, menus, sheets and floating controls bend what is
  behind them. Solid tonal buttons sit on top, as in BLOO.
- **Material:** the same components as solid Material 3 Expressive.

Wrap the app in `GlassHost(glassEnabled = ...)` and use the components inside;
nothing else changes. The starter opens on a demo with the switch in the top bar.

The demo has its own world, a lake at five hours of the day: each tab moves the
sun and changes the colours. It uses its own palette, not wallpaper colours, to
show how far an app's identity can go. Everything is drawn in code, no bitmaps.

## Provenance

Distilled 2026-12-14 from building **FNB Studio** end-to-end: a
reverse-engineered FNIRSI protocol app rebuilt generic for the whole FNB
tester family (Bluetooth LE + USB HID), Material 3 Expressive
adaptive/foldable shell with real floating toolbars, full keyboard/mouse
support, Material You theming, phone-side energy/cost features, unit
tests, and signed releases installed on a Pixel 9.

Liquid glass and the pebble components are adapted from
[BLOO](https://github.com/ServerReset/bloo). The rounded typeface is a subset of Google Sans Flex
(SIL Open Font License, included in the starter's assets). Added icons are Material Symbols
(Apache 2.0).

## Keeping it alive

Append dated entries to JOURNAL.md whenever a lesson is earned the hard
way, and fold durable rules back into SKILL.md. If a lesson isn't in the
journal, the next app relearns it.
