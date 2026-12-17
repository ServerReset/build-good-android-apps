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

## Provenance

Distilled 2026-12-14 from building **FNB Studio** end-to-end: a
reverse-engineered FNIRSI protocol app rebuilt generic for the whole FNB
tester family (Bluetooth LE + USB HID), Material 3 Expressive
adaptive/foldable shell with real floating toolbars, full keyboard/mouse
support, Material You theming, phone-side energy/cost features, unit
tests, and signed releases installed on a Pixel 9.

## Keeping it alive

Append dated entries to JOURNAL.md whenever a lesson is earned the hard
way, and fold durable rules back into SKILL.md. If a lesson isn't in the
journal, the next app relearns it.
