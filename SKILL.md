---
name: build-android-material3
description: Build a dynamic, flexible, beautiful Android app from any concept using real Material 3 Expressive components — accessibility-first, adaptive across phones/foldables/tablets/large displays, keyboard+mouse optimized, Material You wallpaper colors. Use for any new Android app, redesign, or "make it like a real Google app" request. Distilled from building FNB Studio (FNB58 Studio) end-to-end: reverse-engineered protocol app, generic multi-model BLE+USB, foldable/keyboard shell, signed releases.
---

# Build good Android apps (Material 3 Expressive)

Use this skill whenever asked to build or redesign an Android app from a
concept. The output should look like something Google would ship: standard
components in the right places, adaptive at every size, accessible by
default, fast to read, and boring in the best way (predictable patterns).

## 0. Non-negotiables

- **Real Google components only.** Never hand-roll navigation, FABs,
  toolbars, dialogs, chips, sliders, switches, lists. If Material3 has it,
  use it — hand-rolled chrome is the #1 tell of an amateur app.
- **Accessibility is the design, not a pass at the end.** 48dp targets,
  labelled icon-only controls, selected-state semantics, never colour-only
  status, system font scaling always honoured.
- **Design at every size, verify at every size.** Compact phone, medium,
  expanded two-pane, extra-wide desktop window. Screenshot each; fix what
  truncates instead of shipping it.
- **Evidence over claims.** Build it, run it, screenshot it, run the tests,
  install the signed APK. "Should work" is not done.

## 1. Stack (pinned, known-good)

- Kotlin + Jetpack Compose, single `:app` module to start.
- AGP 9.x / Kotlin 2.4.x / Compose BOM 2026.x (Material3 1.5.0) /
  `androidx.compose.material3.adaptive:adaptive:1.3.0` /
  `androidx.window:window:1.5.0`. JDK 17, SDK 37, minSdk 26.
- `MaterialExpressiveTheme(colorScheme, motionScheme = MotionScheme.expressive(), shapes, typography)`.
- Build on a proper Linux VM with the SDK (`ANDROID_HOME=~/Android/Sdk
  ./gradlew :app:lintDebug :app:testDebugUnitTest :app:assembleRelease`);
  keep the signing key OUTSIDE the project tree (mode 600), passwords via
  env vars, never printed/committed.

## 2. Concept → app workflow

1. **Spec first, one screen of it.** Purpose in one sentence, the 3–4 top
   destinations, the one hero metric/action. Everything else is a tab,
   sheet, or setting — resist feature sprawl in v1; deepen via iterations.
2. **If a real product/protocol exists, reverse-engineer it; never guess
   wire formats.** Get the official artifact (APK/IPA/manual/PC tool),
   decompile (jadx), dump resources (`aapt2 dump resources`), and treat
   community write-ups as cross-checks only — they contain traps (wrong
   opcode meanings, wrong CRC scope). Verify CRC/checksum scope against
   known-good frames with a 10-line script before writing the decoder.
   Document evidence + corrections in `REVERSE_ENGINEERING.md`; keep the
   evidence bundle in-repo (`re/evidence/`).
3. **Skeleton:** theme + adaptive shell + shortcuts (section 5–7) before
   features. A beautiful shell with stub screens beats feature-first spaghetti.
4. **Generic-family pattern:** if the concept covers a product family
   (device models, vendors), build a catalog (`FnbDeviceCatalog`-style:
   model id, display name, transport IDs, name prefixes, per-model
   defaults) + transport-agnostic repository. Identity from the device
   itself (advertised name / descriptor / info frame), never from the
   user's choice. Unsupported transports/commands must fail loudly in the
   in-app log with a human reason — never silently no-op, never guess
   opcodes. Unpublished IDs stay unpublished: match by name/descriptor
   fallback, do not invent PIDs.
5. **QA loop per round:** unit tests for every pure function (protocol
   frames, integrators, math), lint clean, emulator demo/simulation
   through the REAL parser, screenshots at 4 sizes, signed install on a
   real device. Append what broke to `JOURNAL.md` (section 10).

## 3. Navigation & components (use the real ones)

| Need | Use (never hand-roll) |
|---|---|
| Compact bottom nav | `HorizontalFloatingToolbar` with the FAB in its own `floatingActionButton` slot (docked, reserved space) — never a separate overlapping circle (see §10 docked-FAB rule) |
| Medium/expanded nav | `WideNavigationRail` (collapsed <840dp, expanded ≥840dp) + overlaid `VerticalFloatingToolbar` |
| Sheets/dialogs | `ModalBottomSheet`/`DeviceSheet` pattern, `AlertDialog` |
| Choices | `FilterChip`, `SingleChoiceSegmentedButtonRow`+`SegmentedButton`, `ButtonGroup` toggle buttons, `SplitButtonLayout` for primary+menu |
| Sliders/switches | Material `Slider` (keyboard-focusable), `Switch` rows |
| Progress | `LinearWavyProgressIndicator`, `ContainedLoadingIndicator`, `LoadingIndicator`; stock `Snackbar` via `SnackbarHost` + `SnackbarHostState.showSnackbar(..., actionLabel=)` |
| Shapes/type | `MaterialShapes.*.toShape()` (composable), `MaterialExpressiveTheme` typography roles |
| App bars/search | `TopAppBar` (actions + overflow), `CenterAlignedTopAppBar`, `BottomAppBar` (actions + FAB slot) with `windowInsets = WindowInsets(0,0,0,0)` inside inset-padded scroll; `SearchBar` + `rememberSearchBarState()` + `SearchBarDefaults.InputField(textFieldState = rememberTextFieldState(), searchBarState, onSearch)` + `ExpandedFullScreenSearchBar` |
| Swipe rows | `SwipeToDismissBox` + `rememberSwipeToDismissBoxState(confirmValueChange =)`, `key(n)` to reset after dismissal |

- Floating toolbar content: 4 destinations max + 1 vibrant FAB (primary
  action, label includes its shortcut, e.g. "Pair tester (Ctrl+P)").
- Wrap floating-bar icon buttons in `TooltipBox` +
  `TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above)`
  + `PlainTooltip` (M3 1.5 API).
- Content under a vertical floating toolbar gets end padding (≈92dp) so
  nothing hides beneath it — check the screenshot, don't eyeball the dp math.

## 4. Theming: Material You by default

- `dynamicLightColorScheme(context)` / `dynamicDarkColorScheme(context)`
  on Android 12+, **on by default**; the house palette (if any) is the
  Settings opt-out. Wallpaper colours are contrast-safe by construction —
  trust them over invented near-miss colours.
- System bar icon polarity follows the resolved dark/light mode
  (`WindowCompat` insets controller), edge-to-edge always.
- Dark/light follows the system setting unless the user overrides.

## 5. Typography & fonts

- All sizes in `sp` — the system font-size setting scales everything.
  Never hardcode dp text. Test once at font_scale 1.3: content must scroll,
  nothing clips.
- **Font choice:** system font by default (`FontFamily.SansSerif`);
  offer bundled **Atkinson Hyperlegible** (Braille Institute, SIL OFL —
  ship the license file in `assets/fonts/`) as a Settings choice for
  maximum legibility. Build the type scale from a parameterized
  `buildStudioTypography(family)` and re-remember on change; persist the
  choice as a setting. Atkinson only ships Regular/Bold (+italics):
  weights ≥SemiBold resolve to Bold — fine, don't fake extra weights.
- **Width-tier scaling** on top of sp: display/headline/title ×1.08
  (≥600dp), ×1.18 (≥840), ×1.28 (≥1200), ×1.42 (≥1600), bodyLarge at half
  rate (`typographyScaleForWidth`). Labels stay put.
- **Pane-aware hero digits:** size giant numbers from the *pane* width
  (`BoxWithConstraints`, `paneWidth * 0.24` clamped by the window tier),
  never from window width — two-pane halves clip window-sized digits.
- Slashed-zero/legibility fonts make readings read correctly; keep
  `fontFeatureSettings = "tnum"` on numeric text.

- **Type scale (BLOO blooTypography):** derive from Material defaults
  scaled up a notch — titleMedium x1.06, titleSmall x1.08, bodyLarge
  x1.06/Medium, bodyMedium x1.08/Medium, bodySmall x1.12/Medium,
  labelLarge x1.08/SemiBold, labelMedium/labelSmall x1.1/Medium —
  with every style `TextDirection.Content` so RTL layouts never
  reorder numbers. Verify at a forced narrow width (wm size) that
  the larger steps wrap instead of clipping.

## 6. Adaptive & foldable (all screen sizes)

- `currentWindowAdaptiveInfoV2()` + breakpoints: Compact <600,
  Medium 600–839, Expanded ≥840. `configChanges="orientation|screenSize|
  screenLayout|smallestScreenSize|density|keyboardHidden"` +
  `resizeableActivity=true` so folding/resizing never restarts the activity.
- Fold `Posture` separating hinge bounds: vertical hinge → two panes with
  an empty hinge lane; horizontal/tabletop → display above, controls
  below. **Nothing interactive ever crosses a separating hinge.**
- Content caps grow with width (`contentMaxWidthForWidth`: 680 <600,
  760 ≥600, 900 ≥840, 1040 ≥1200, 1180 ≥1600) so tablets/ChromeOS/DeX
  windows fill instead of a phone-width strip. Single-column screens cap
  and centre; multi-pane screens split.
- Charts scale height by tier too (220→240→260→300dp).
- **Truncation rules learned the hard way:**
  - Values wrap, units don't orphan: render value+unit as one baseline
    Row (big number + smaller muted unit), never `"2.000 V"` as one Text
    that wraps the unit alone.
  - Pills/tags: `maxLines=1, softWrap=false` + horizontally scrolling row;
    a pill that wraps to two lines looks broken.
  - Short labels in narrow panes ("AVG" not "AVG POWER", "TOTAL" not
    "TOTAL DRAWN"); widen the important column weight instead.
  - Segmented controls: drop to `labelSmall` on wide panes before labels clip.
  - Debug demo strings are usually longer than real ones — if the demo
    fits, production fits.

## 7. Keyboard & mouse (first-class, not an afterthought)

- Root focusable + `onPreviewKeyEvent` handler: digits 1–4 / Alt+1–4 tabs,
  Ctrl/Cmd+P pair/open, Ctrl+L primary toggle, Ctrl+E export, Ctrl+/ or
  `?` (Shift+/) help dialog, Ctrl+Shift+D disconnect, Esc close/back.
  Only consume the combos; let Tab/Enter/Space/arrows flow to focusables.
- **Activity-level fallback:** register the same lambdas from composition
  (`SideEffect`) and handle Ctrl combos in `onKeyDown` too — right after
  launch no Compose node may hold focus yet. Keep only one owner per combo
  (Activity consumes and returns true; Compose preview must not double-fire).
- **Synthetic-test gotchas:** keycodes are Android numbers — P=44 (37 is
  `I`; this cost an hour once), L=41, CtrlLeft=113, digits are
  `keyevent 8+n`. Verify with `logcat` on a THROWAWAY debug tag and remove
  the tag before release. `event.isCtrlPressed` works under
  `keycombination`; also track Ctrl/Alt key-down state as belt-and-braces.
- Mouse: Material hover states everywhere, wheel scrolling (comes free
  with `verticalScroll`), hand cursor via
  `Modifier.pointerHoverIcon(PointerIcon.Hand)` — it is `PointerIcon`
  (singular) in `androidx.compose.ui.input.pointer`, the Hand getter is on
  the Companion. Cursor on custom clickable rows/cards, not just buttons.
- Chart drag must yield vertical scrolls: decide direction after touch
  slop; consume only horizontal drags.
- Ship a shortcuts dialog (`?` key + Settings entry) listing every combo.

## 8. Accessibility checklist (run before every release)

- [ ] ≥48dp targets everywhere (pills' minHeight 48, icon buttons 48 —
      audit every `size(40.dp)` you typed).
- [ ] Icon-only controls have contentDescription or tooltip+semantics;
      floating-bar buttons carry `selected` semantics when active.
- [ ] Charts/canvases get a TalkBack description (metric + latest values +
      how to interact); status is text+shape, never colour-only.
- [ ] Font scale 1.3 screenshot reviewed; Atkinson option exists.
- [ ] Contrast: dynamic scheme by default; error containers for danger
      actions (destructive confirm buttons actually red).
- [ ] Haptics/tone behind settings toggles, off-able alerts with hysteresis
      (5%) so banners don't flicker.

## 9. Data & feature patterns that aged well

- **Repository + StateFlow:** single source of truth, transport-agnostic
  (`connectBle/connectUsb/connectDemo` into one event pipeline). Demo mode
  emits REAL framed bytes through the production parser — debug builds
  only (`BuildConfig.DEBUG`), never in release pair sheets.
- **Phone-side integration:** compute totals (Wh/Ah/avg/peak/cost) by
  integrating live samples yourself (trapezoidal, gap clamped ~5s, reset
  per connection). Works on every transport, including ones where the
  device exposes no readable totals — and it's unit-testable pure Kotlin.
- **Autosave everything:** stop/disconnect/pause all funnel through one
  `finishRecording(save=true)`; newest-first list, CSV export via SAF
  `CreateDocument`, metadata header in the file.
- **In-app telemetry:** timestamped connection log + optional wire log
  (TX/RX hex). When hardware misbehaves in the field, this is how you
  debug it without a cable.
- **Safety confirms** for anything that renegotiates power, erases device
  data, or spends money; show the exact frame/bytes that will be sent
  where a preview toggle exists.

## 10. Liquid glass (learned from BLOO)

BLOO (ServerReset/Bloo) ships a real liquid-glass system on Haze 2.0
(`dev.chrisbanes.haze:haze`, `haze-blur`, `haze-glass`). Port this shape:

- **Backdrop first:** a full-size background layer marked
  `Modifier.hazeSource(hazeState)` — soft radial-gradient colour fields
  (feathered! hard-edged discs look broken behind glass), never flat colour
  blocks. Glass only refracts what the backdrop actually contains.
- **Glass surface:** `LiquidGlassSurface` = clipped Box with
  1. `Modifier.hazeGlass(HazeInput.Sources(state), GlassStyle.clear.then { shape(); backgroundColor(backing); optics(GlassOptics(refractionStrength=.85, refractionHeightFraction=.35, refractionDisplacement=18.dp, blurRadius=1.5.dp, refractionProfile=Edge(16.dp))); chromaticAberrationStrength(.4, Simple); specularIntensity(.3); ... }, HazePerformanceMode.Performance)` — fixed Performance mode, never Adaptive (resolution pops mid-gesture).
  2. a tint veil + sheen in ONE fill (`veilWithSheen`: white sheen stops composited over the tint, light from top-left),
  3. a frosted rim border (vertical white gradient 0.45→0.12 alpha) + optional drop shadow (shadow=false when nested in an elevated card).
- **Real refraction needs the platform backdrop (BLOO, FNB 2.1.18):** set
  `HazeFeatureFlags.isPlatformBackdropEnabled = true` once at process
  start (Application.onCreate, before any glass attaches), sample
  `HazeInput.Backdrop(state)` (built-in Sources fallback) for floating
  glass, keep a full-window AppBackdrop-style source (surface gradient +
  glows, offscreen layer) as that fallback, and keep the veil nearly
  clear — BLOO `glassTint`: white 2% in dark, surfaceContainer 6% in
  light. A 66% veil (our old default) smothers the optics: the pill
  reads flat even with identical GlassOptics constants. Strip-only
  decorative sources likewise show no bending of real content.
- **Clear glass on the FAB + main bar, every state (FNB 2.1.97 FAB,
  2.1.98 bar, owner direction):** run the
  clarity-1.0 profile (backing ~0.02, BlurClear 1.5dp, specular .3,
  ambient .15, veil sheen stops ≤.035) so the backdrop shows through
  and rim + edge refraction carry the glass. Apply it in EVERY primary
  state (pair/record/stop) and layer state art OVER the surface, under
  the icon — a recording pulse drawn behind the opaque surface is
  fully covered and invisible. **Backdrop glow placement is the
  dominant clarity term:** never park a radial glow hotspot under the
  docked FAB. Measured on a Pixel: the bottom-end tertiary glow sat
  dead-center under the FAB and the "clear" disc read lum 62 against
  a 14-lum page (milky purple-grey) despite clarity-1.0 constants —
  blur/specular tweaks changed nothing measurable on the smooth
  gradient. Pushing the glow out (offset 90/70→150/110dp) and fading
  it (.18→.07 alpha) dropped the disc to lum 37. Before tuning optics
  constants, measure the disc interior against the surrounding page
  pixels on device; on smooth backdrops the backdrop VALUE under the
  glass is what you are actually seeing. **Bar assembly technique
  (FNB 2.1.99, supersedes the toolbar-container approach):** do NOT
  put the glass effect + rim on the whole
  `Horizontal/VerticalFloatingToolbar` bounds — the stadium border
  slices behind the FAB slot and reads as a broken outline around
  the FAB (owner-caught on device). Build a custom assembly instead:
  a stadium pill surface (destinations) and the FAB disc as SEPARATE
  glass surfaces with a gap, so each rim closes on its own shape.
  Make it universal whenever the setting is on: blur-first (CHEAP)
  until the optics shader compile window passes instead of a
  material flash at launch, veil+rim on the flat power tier and
  flat tiers (glassy, never opaque material), and refresh the power
  tier when the frame governor's struggling flag flips — sampling
  tier once at startup latches FLAT from the cold-start hitch.
  Off = material pill + vibrant FAB, same geometry. **Modularize the
  assembly (FNB 2.1.100):** split `FloatingBar.kt` (assemblies, pill
  surface, destinations) from `PrimaryFab.kt` (FAB states/pulse/
  entrance) and put ALL geometry in one `BarMetrics` token object —
  pill cross-size must EQUAL the FAB size (56dp; a padded 64dp pill
  reads as a taller sibling module), destinations keep 48dp targets
  centered inside it. Measure both heights in device pixels
  (contiguous-run scan at threshold just above page background)
  before declaring them equal.
- **ButtonGroup API (M3 1.5):** `ButtonGroup(overflowIndicator = {}, ...)`
  is required; children use scope items — `toggleableItem(checked, label,
  onCheckedChange, icon, weight, enabled)` (weight is a Float param, no
  Modifier, no content lambda; the item renders its own toggle button +
  label). Raw `ToggleButton` inside ButtonGroup content does not compile
  (content lambda is not a composable context). Segmented-button
  migrations: Theme/Font/TempUnit + chart windows in FNB.
- **SearchBar (M3 1.5):** the direct-params overload
  `SearchBar(query, onQueryChange, onSearch, expanded, ...)` does NOT
  resolve on 1.5.0 — use the InputField form:
  `SearchBar(inputField = { SearchBarDefaults.InputField(query,
  onQueryChange, onSearch, expanded, onExpandedChange, placeholder,
  leadingIcon, trailingIcon) }, expanded, onExpandedChange) { content }`.
  For an inline filter (no full-screen expansion), pin `expanded=false`
  and filter your list below the bar; add a trailing clear icon.
- **SplitButtonLayout (M3 Expressive):** `SplitButtonLayout(leadingButton,
  trailingButton, modifier, spacing)` with buttons built from
  `SplitButtonDefaults.LeadingButton(onClick, modifier, enabled, shapes,
  colors, elevation, border, contentPadding, interactionSource) { ... }`
  and `TrailingButton` likewise. Trailing measures first at intrinsic
  width; leading gets the remaining width (give it `fillMaxWidth()` +
  fixed height; the layout forces both to the same height). Anchor a
  `DropdownMenu` in a `Box` wrapping ONLY the trailing button. Reserve
  end inset (92dp) in wide layouts when a floating pill overlays the
  right edge full-bleed, or the trailing segment lands underneath it
  and becomes unreachable (FNB Studio 2.1.22 fix).
- **Press-growth button groups (BLOO):** for segmented selectors, a
  custom Layout beats stock ButtonGroup/toggleableItem. Full behavior
  (FNB 2.1.24): balanced line wrapping (greedy + binary-search balance
  over content+reserve widths, cached by max width) and symbol-only
  collapse — a glyph/label layout reporting glyph-only min intrinsic
  (label dropped when measured narrower than glyph+gap+label; whole
  label or none), group decides drops on resting passes (biggest
  savers first via chooseSymbolOnly, 24dp return hysteresis,
  collapseTogether for connected clusters), held through presses.
  Stack label-above-group (not weighted label beside group) or the
  group claims natural width first and crushes the label at narrow
  widths — wrap only engages on the group's own handed width.
  children carry `PressGrowthData(pressFraction, weight)` parent data;
  the measure policy water-fills weighted shares (fill mode) or rests
  at content+reserve (wrap mode), then redistributes per seam —
  delta = press[a]*min(capacity, slackB) - press[b]*min(capacity,
  slackA), capacity = ExpressivePressGrowth(0.42)*basis/2 — clamped to
  budget and largest-remainder rounded so the total width is exact at
  every press fraction. Press fraction from an Animatable driven by
  the interaction stream (spring damping 0.88; finish-push-first on
  release so a tap reads as a push), read at layout time only.
  Canonical copy: components/PressGrowthGroup.kt.
- **Standalone press-growth (BLOO SafeExpansiveButton):** outside a
  group, a button re-measures itself wider on press —
  `cached * (1 + 0.42*p)` capped by handed room; `fillOnPress` grows
  toward room capped at min(max(cached, 480dp), 1.25x cached). Wire the
  SAME MutableInteractionSource into the button and the growth wrapper;
  read the press fraction at layout time (cached natural width from a
  resting pass, minWidth zeroed). Canonical copy:
  components/PressGrowBox.kt (pair with PressGrowthGroup.kt).
- **MorphButton press chrome (BLOO MorphButtonCore):** replace plain
  M3 Buttons on primary surfaces with a chrome+content split: outer Box
  holds semantics (role Button + labeled onClick, merged), MorphChrome
  is a matchParentSize clickable Box whose shape morphs corner percent
  50% -> 28% on press/active (soft spring damping 0.82, StiffnessLow;
  resting shape remembered so idle buttons don't dirty clip layers)
  and whose fill animates container -> active color (StiffnessMediumLow);
  content Row is a stable sibling (only the chrome recomposes per
  frame). Share one interactionSource with PressGrowBox for full
  growth+morph feedback. Canonical copy: components/MorphButton.kt.
- **Glass hero/status cards (BLOO):** hero and status cards are
  GlassSurface shells over the backdrop (tint = card container colour
  at ~45% over the platform backdrop, rim + shadow), content sharp on
  top — not opaque Surfaces. Fall back to the opaque Surface when
  glass is off/unavailable. Corner tokens follow BLOO BlooShape
  concentric steps (card 24dp, inner 16dp; inner = outer - padding);
  a signature asymmetric scoop corner may ride on the card token.
- **Status-bar scrim (BLOO Widgets StatusBarScrim):** a tapering tint
  gradient strip (dark: white @0.18 -> 0; light: surfaceContainer @0.36)
  over the status-bar inset at the app root, under sheets/dialogs.
  BLOO measured the frost blur pass itself not worth its cost over
  smooth backdrops (max channel diff 2/255) — tint only, blur left to
  the map/full-screen layer if you have one. Pair with a transparent
  top-app-bar container on glass so the backdrop shows through the
  bar chrome. List/status cards can be LiquidGlassSurface shells
  (card tint ~45%) with opaque fallback — nested row buttons still work.
- **Power-lean glass tiers (BLOO DeviceStatus/PowerPolicy):** derive
  lean once from system state — Battery Saver
  (PowerManager.isPowerSaveMode), thermal >= CRITICAL (many devices
  report SEVERE for an ordinary warm phone), or the user's manual
  reduce-effects switch — provided app-wide via a composition local.
  LIQUID: full refraction. CHEAP: plain blur at the card radius
  (22dp, no refraction). FLAT: veil+rim only, zero backdrop passes —
  for low-tier hardware (media perf class <12, <8GB RAM, <8 cores,
  low-RAM device) and emergency thermals. Refresh on
  ACTION_POWER_SAVE_MODE_CHANGED + thermal-status listener + resume.
- **Frame governor (BLOO AdaptiveFrameRate step 2):** a pure
  FrameBudgetJudge (48-frame window at 60Hz budget x1.05, 5s settle,
  trip at 24 over, 20s calm recovery, second trip latches for the run,
  >700ms pauses ignored) fed binary late/not by the system's own
  DEADLINE frame metric on a HandlerThread (emulator-guarded). While
  struggling: glass drops to flat (no backdrop passes), press springs
  become tweens, ambient pulses go static. BLOO ships this watch-only
  (STEP_ASIDE=false) plus refresh-rate step-down voting; we enable the
  step-aside at the same thresholds. Step 1 (refresh voting, also
  ported): on >=75Hz panels, >=24 of the last 48 frames late votes
  preferredRefreshRate down to the highest intermediate rate >=90Hz
  (restored after 3s calm; reset on uninstall) — a no-op where the
  panel has no intermediate mode (e.g. 60/120Hz). GPU hint sessions
  (also ported): on API 35+, lazily create a PerformanceHintManager
  session for main+RenderThread TIDs on the first judged frame and
  report INTENDED_VSYNC_TIMESTAMP/TOTAL_DURATION/GPU_DURATION per
  frame (CPU = total-GPU clamped >=1ns); the reflective GPU_LOAD_UP
  nudge is best-effort (absent on Pixel API 37 builds we tested)
  throttled to 2/sec. Canonical copy: components/FrameGovernor.kt.
- **Glass dialog shell (BLOO GlassAlertDialog/DsDialogCard):** replace
  AlertDialog slots (which render as disconnected clipped boxes) with a
  custom Dialog (usePlatformDefaultWidth=false) hosting a glass
  extraLarge-shape card: icon badge, title row, scrolling body (90%
  screen cap) with a thin drawWithContent scrollbar, then stacked
  full-width buttons. Opaque Surface fallback at the same shape when
  glass is off. Canonical copy: components/GlassDialog.kt.
- **Glass bottom sheets:** pair a transparent ModalBottomSheet
  containerColor with a LiquidGlassSurface content shell (top corners
  rounded to the sheet's radius, bottom square, tint ~97%) and an
  opaque Surface fallback at the same shape. Drag-to-dismiss is the
  sheetState's whole-sheet drag and is unaffected by the transparent
  container; the system drag handle still renders above the glass.
- **Reduce motion resolution (BLOO AccessibilitySuite):** resolve once
  at the root: Android's Remove animations (Settings.Global
  ANIMATOR_DURATION_SCALE == 0) first, then Battery Saver, hold reduce
  motion on with an explained locked switch (subtitle says why and
  how to release it); otherwise the user's persisted switch. Provide
  via a static LocalReduceMotion; refresh system inputs on power-save
  broadcasts, thermal changes, and ON_RESUME. Gate: ambient pulses
  static, rolling numbers change without rolling, entrances instant,
  press springs -> plain tweens, morph chrome snaps, page transitions
  1ms crossfade. Pure resolver + scale test.
- **Stat tiles + badges (BLOO StatTiles/IconBadge):** stat tiles are a
  translucent wash (containerHighest @0.36, errorContainer @0.5 for
  alerts) at the inner corner radius — over cheap blur when glass is
  on, opaque when off. The one badge shape is MaterialShapes
  Cookie4Sided squircle (icon ~50% of badge size); brand marks stay
  custom.
- **Dialog layer host (BLOO DialogMotion):** instead of a platform
  Dialog window per dialog, register entries on an app-root host and
  draw them last in the root (above sheets/bars): pop enter (rise
  from below screen, scale 0.94->1, alpha 4x gain, floatingSpring
  damping 0.6/stiffness 200), exit lift-to-1.06 then retreat, scrim
  alpha 0.34 tracked to progress, top-entry BackHandler, keyboard
  focus into the card when a keyboard is attached, traversal-group
  semantics, leaving entries swallow touches. Content stays live via
  SideEffect-updated entry lambdas; reduced motion snaps. Keep a
  platform Dialog fallback for no-host contexts.
- **Glass pop toasts (BLOO ToastModel/ToastViews, condensed):** replace
  SnackbarHost with a toast stack whose messages carry a kind (ERROR/
  INFO/SUCCESS driving icon badge, accent, and linger formula
  ERROR 5.5s+45ms/char cap 10s, else 3.5s+30ms/char cap 6.5s). Pill is
  liquid glass (surface tint 16% when blur-capable, opaque fallback),
  rises from below screen on the pop spring with overshoot, drops back
  off on exit, announces politely (liveRegion), dismisses via button
  or fling swipe, clocks pause while backgrounded and shift on resume.
  Pile behavior: older toasts fold behind the newest (9dp peeks,
  depth shrink, fade past two), tap or vertical swipe fans out,
  auto-fold after 7s idle; clocks pause while fanned or held (slot
  clock must key on the paused flag or holds do nothing); copy
  button copies the message with a 1.4s check-swap. Skip only the
  search-anchor placement unless toasts must coexist with a docked
  search bar. Beside-inset is newest-only: older slots scale their
  inset by (1-expandFrac), sharing it folded and widening fanned.
  Placement around floating chrome: measure the bar's
  window rect and clear it (beside-inset when >=220dp remains,
  otherwise lift above by contentBottom-barTop+gap; animate insets/
  lift on the pop spring) instead of a static bottom offset.
- **Collapsible settings cards (BLOO PebbleShell, condensed):** header
  row toggles with rotating chevron + AnimatedVisibility body
  (expand/shrink + fade; snap under reduce-motion), heading() title +
  Expanded/Collapsed stateDescription, and the collapsed set persisted
  by card title (StringSet pref) restored on launch. Corner morph:
  collapsed corner = half the measured header-row height (true
  pill), expanded = card corner; drive an Animatable<Dp> read at
  draw time via an AnimatedCornerShape (State-backed Shape with a
  one-entry outline cache) so the clip reshapes without recomposing;
  snap measurement-only changes, animate user flips (expand bounce
  damping 0.6, close 0.95, both StiffnessLow).
- **Glass stays live through motion (supersedes BLOO InertFrost):**
  when the owner wants the glass backdrop refracting during page
  transitions, do NOT freeze it flat while a transition runs — keep
  sampling the backdrop every frame (accept the extra passes during
  ~500ms crossfades). FNB removed its frozen-local entirely
  (2.1.101): tier branches read the power tier directly, and the
  flat look only ever comes from the power tier itself. Deliberate
  non-ports unless asked: app-wide ripple removal (M3 ripple coexists
  with morph/press-growth feedback here), sensor tilt/parallax.
- **MorphIconButton + polite announces (BLOO MorphControls/AccessibilitySuite):**
  icon-only buttons ride the MorphButton chrome (press corner/fill morph,
  transparent or tonal-filled, 48dp minimum, merged semantics with a REQUIRED
  description) instead of plain IconButton ripple-only feedback. Migrated
  sites: bar utilities, toast copy/dismiss, card export/delete, steppers,
  search-clear. Keep custom selected-state buttons (destinations) as-is.
  Status lines that change meaning (connection phase) get a polite live
  region on the label only — never on fast-updating readouts (rate text).
- **App-wide ripple removal (BLOO):** provide
  `LocalRippleConfiguration provides null` at the root (material3's, not
  foundation's) so default M3 ripple indications vanish and press feedback
  is entirely morph/scale/growth. Audit first: every clickable needs a
  non-ripple feedback (MorphButton chrome, press-growth, glass press
  scale, switch thumb, destination circle press-scale). Tradeoff: clickable
  focus rings go too (focus movement unchanged) — BLOO accepts this.
- **Tilt rim sheen (BLOO Tilt/liquidRim):** one NORMAL-rate accelerometer
  listener feeds a pure seeded fast/slow filter (high-passed lean + held
  angle, clamped, publish-throttled with write thresholds); read the state
  in the draw cache so samples redraw the rim (broad glow + bright core
  strokes, centre from held angle) without recomposing. Gate: full-motion
  tier only, resolved reduced-motion off -> null tilt and the listener
  stands down. Audit consumers first: BLOO's backdrop no longer drifts with
  tilt, so only the rim sheen is live there - do not port dead parallax.
- **Armed delete (BLOO ArmedDeleteButton/rememberConfirmArm):** small
  destructive actions use a two-tap arm instead of a confirm dialog -
  first tap fills deny-red (errorContainer) and changes the spoken label,
  second tap within 4s confirms, then it auto-disarms. Apply to icon
  deletes and wide delete buttons (armed label must fit the button width
  at your type scale - ours clips past ~14 chars half-width, use short
  labels like Confirm); keep explanatory dialogs for resets/actions
  with consequences to spell out. Pure gate decision is unit-testable.
- **Keyboard focus rings (BLOO KeyboardFocus):** removing ripple
  indications app-wide also removes visible Tab focus (verified: Tab
  traversal produced zero pixel change). Restore it with a shared
  focusRing modifier: collectIsFocusedAsState on the surface's OWN
  interaction source, 2dp primary border in the surface shape when
  focused and enabled. Apply centrally where possible (selector
  toggleItem covers every segmented control; destination circle;
  clickable glass; card headers; switch rows). Enter/Space activation
  is already native in clickable/toggleable - the ring is the missing
  half; do not stack a second focusable (double Tab stops).
- **Animated slider (BLOO AnimatedSlider, condensed):** hand-drawn
  dotted track + pill thumb; drag past either end rubber-bands the thumb
  (value stays clamped, EdgeOverscrollFraction 0.07 of span) and release
  settles onto the step with a spring (snap under reduced motion);
  tap-vs-horizontal-drag via slop+axis dominance (vertical presses left
  to scroll); commit-on-settle callback after final onValueChange;
  keyboard arrows/Home/End/Page+nudge; focus ring; progressSemantics +
  setProgress so assistive tech changes values through the same settle.
  Match steps to your quantizations (steps = intervals-1) so the snap
  grid and stored rounding agree.
- **Page cascade (BLOO Cascade, opening branch):** components claim an
  index in composition order and pop in as the surface-open progress
  reaches them (each owns a 0.25 window starting at reached*0.6+0.08 of
  shared progress; smoothstep alpha, 0.82->1 scale with a 1.15-overshoot
  curve, left-center origin, ModulateAlpha to avoid offscreen copies).
  Progress is read in the draw phase - zero recomposition. The root
  driver resets claiming per open and tweens progress; provide null
  under reduced motion/flat tier and items simply show. Replace ad-hoc
  per-item entrance delays with cascadeItem() on the block roots.
  **Reset timing is load-bearing (FNB 2.1.101 grey-dim bug):** reset
  the claim counter during composition (keyed `remember(tab)` in the
  parent, before children compose), NEVER in the post-composition
  effect that tweens progress — resetting there zeroes the counter
  under already-claimed indexes, `total` collapses to 1,
  `reached = index`, every item from index 2 saturates the window
  start and strands at vis≈0.35 forever (lower Settings cards stuck
  grey-dim on device while top cards looked fine). Pin claim/reset
  semantics with a unit test.
- **Animated list-item exit (BLOO DisplayedItems, condensed):** when a
  list deletes rows, keep a just-left row drawn ~500ms fading/shrinking
  in place instead of the gap snapping shut. Extract the merge as a pure
  function (leaving items reinserted at their old relative slots;
  survivors keep next-order) and unit-test slot stability incl. rapid
  successive removals. Consumer animates alpha/scale via a latched
  leavingFade modifier (identity while live, no hold under reduced
  motion). KEY the rows by stable id: a latched fade remembered
  positionally makes the NEXT row inherit the deleted row's gone state
  and stay invisible - caught on emulator, fixed with key(id).
- **Screen-reader detection (BLOO AccessibilitySuite remainder):**
  track touch-exploration via AccessibilityManager listener and
  REPORT it in Settings (informational line) - by design it changes
  no setting; motion resolution stays system-animator + battery
  saver. Verify with the real TalkBack service enabled via secure
  settings - raw touch_exploration_enabled writes reset to 0 without
  a bound service (AMS owns that setting).
- **Row-level search inside matched cards:** card-level filtering is
  only half the job - once a card matches, hide the rows whose own
  haystack (title + descriptor words) misses the query, via the same
  token-AND matcher the section filter uses. Fallback: if NO row in a
  matched card matches, show them all - a keyword-only card match must
  never render an empty body.
- **Settings search, card level (BLOO SettingsIndex, condensed):** when
  a settings screen outgrows scrolling, add a docked SearchBar whose
  query filters whole cards via a pure token-AND matcher over a small
  id/title/keywords catalog (blank = all; every token must substring-
  match). Force-expand matched cards while searching (persisted
  collapsed state yields to the query). Count line agrees in number
  ("1 section matches" / "0 sections match") + empty-state card with
  Clear. BLOO's per-row spec catalog + scoring stay unported until
  rows, not cards, are the navigation unit. Patch braces carefully:
  inserting if-closings anchored on the NEXT card's opener after
  inserting the ifs shifts every gate by one section - verify with a
  one-section-only query on device, not just compile + unit tests.
- **Cold-start frame telemetry (BLOO StartupFrameMonitor, condensed):**
  a bounded Choreographer window from the earliest app entry point
  (6s or ~400 frames, handler backstop, then unregister) - hitches
  over 2 frames logged individually, one end-of-window summary with
  buckets (not just an average, which hides 100ms+ frames) sent to
  logcat AND the diagnostics sink so exported logs carry startup
  evidence. reportFullyDrawn on first frame via a weak activity ref.
  Keep bucket/format math pure and unit-tested; the monitor itself is
  a thin Android shell around it.
- **Relative timestamps (BLOO RelativeTime, condensed):** pair an
  absolute date title with a live relative subtitle ("just now",
  "5 min ago", "2 hr ago", "3 days ago"). Inject the clock into the
  pure label function for unit tests (thresholds: 60s/min/hr/day).
  The ticker recomposes only at the label's own cadence (10s under a
  minute old, 60s under an hour, 15min after) and only while STARTED.
- **System-trace sections (BLOO Traced):** wrap screen roots (and any
  hero-heavy subtree) in android.os.Trace begin/end via an inline
  @Composable helper - free with no trace running, and a Perfetto
  capture (`perfetto -t 9s -a <package>`) then shows per-screen
  composition cost during tab switches. Section names as strings in
  the trace binary are the verification (`strings | grep`).
- **Title + subtitle stacks (BLOO TitleSubtitle, condensed):** one
  two-line header component (titleLarge over muted bodySmall, both
  through the reveal-text entrance) for card headers with a name and a
  one-line explanation. Beware stacking it with a SectionHeading icon
  where the row already carries a badge - pick ONE glyph source.
- **Section headings (BLOO SectionHeading, condensed):** one heading
  row for every section - optional glyph, title, optional trailing
  verdict (e.g. the currently selected item) - carrying heading()
  semantics so TalkBack can navigate by section. Replace ad-hoc
  titleLarge Texts; keep the trailing slot for live state, not counts
  already stated elsewhere.
- **Readable-over-glass text (BLOO ReadableText, condensed):** when text
  sits on glass/veil/photo, publish a brightness BAND (low/mean/high
  luminance) behind it via a CompositionLocal and let text nudge its
  own lightness (binary search toward black/white, hue preserved) only
  until worst-case WCAG contrast >= 4.5. Token-designed pairs already
  pass and render unchanged - the guard exists for wallpaper/dynamic
  and glass variance. Keep band math pure + unit-tested, including
  "earliest passing blend" semantics (not the extreme).
- **Diagnostics report shape (BLOO LogReport, condensed):** header =
  build+type, device manufacturer/model + Android/API, connected
  peripheral model+firmware (never its serial), generated time. Redact
  identifiers from the BODY too, not just the header - identity log
  lines carry serials/addresses in prose. Keep both pieces pure and
  unit-tested (header string equality, redaction on MAC/serial/partial
  non-matches). Append volatile in-memory evidence (e.g. wire frames)
  as its own chronological section after the persistent log, and run
  redaction over the CONCATENATED body so labels in the appended
  section are covered too.
- **Persistent diagnostics log (BLOO RotatingLog, condensed):** mirror
  every user-visible event line into an append-only file (private
  files dir, rotate at cap keeping one previous generation). Append
  only QUEUES the line; one daemon background thread drains batches -
  per-line open/write/close on the caller thread blocked BLOO's main
  thread ~200ms at startup. Failures are silent (a log must never break
  the app). Export = flush queue, read oldest-first, prepend a small
  header (app version, generated time), write a cache snapshot and
  share via FileProvider. Test rotation with a dir-taking constructor
  and interleaved flushes (rotation is per-drain, not per-line).
- **Temperature color (BLOO tempColor, adapted):** map a temperature
  reading to an accent gradient (cool->mid->warm->hot knots over the
  sensor's real range) with theme-aware light/dark stop sets - text
  needs dark stops on light themes, light stops on dark; derive the
  variant from the resolved scheme background luminance, not the
  system setting. Pure stops function (null -> Unspecified = caller
  default) + animated wrapper (snap under reduced motion). Alert
  states must outrank the gradient where both apply.
- **Update-available dot (BLOO UpdateBadgedCard, condensed):** a 12dp
  dot on the settings card corner while an update is Available,
  scale/fade in-out (static under reduced motion), surface ring so its
  edge reads against the card curve. Verify via a DEBUG-only seeded
  Available state when the test device cannot reach the update API -
  same pattern as other debug pref overrides; keep the seed inert in
  release and remove any instrumentation before shipping.
- **Slider range ends (BLOO SliderEnds, condensed):** put the range
  bounds under the track in secondary text, per-end fade when an end is
  absent (weighted spacer keeps the surviving end put). Plain Text is
  enough - RevealText earns nothing on one-liners. Format ends with the
  same formatter as the value readout (units/quantization must agree),
  and skip sliders that already carry a range+step caption.
- **Session-once entrances (BLOO MotionExtras.entrance, condensed):**
  a staggered fade/rise that replays on every tab return is noise after
  the first visit. Guard it with a process-session claim set: first
  claim for a stable item key plays, later compositions start settled.
  Extract the claim as a pure function over a MutableSet and unit-test
  it. Key by stable item id (never index). Pager-only companions
  (pageTurn offsets) stay skipped on tabbed apps.
- **Reveal text entrance (BLOO RevealText, condensed):** multi-line text
  reveals line by line (draw-phase clip bands from layout line tops,
  110ms/line clamped 160-900ms, launched from onTextLayout so layout is
  never read in composition); single-line text is marked done at first
  layout (no per-label coroutine); >320 chars draws settled; changed
  values crossfade 180ms. Gate reduced-motion + lean tier only - a
  transition freeze true while entering content composes would settle
  every reveal. Apply to titles/banners/descriptions, not tickers.
- **One glass profile, identical bar in both modes:** pin glass optics
  to BLOO normal (clarity 0.8: backing 0.18, blur 4.8dp, displacement
  18dp, edge 16dp) in code - no clarity/ultra/lean settings to tune;
  power tiers still step effects down internally. Render the floating
  bar as the same glass pill whether glass is on or off (off = null
  haze state, veil+rim only); never swap to an opaque expressive
  toolbar/vibrant FAB. Split buttons inside/over glass get translucent
  glass segment fills (or a glass pill behind transparent segments).
- **Live Updates readout (Android 16+):** while something streams, run a
  specialUse foreground service posting a promoted ongoing notification:
  setRequestPromotedOngoing(true) (API 36+) for the status-bar chip,
  ProgressStyle (segment scaled to a user limit, point at the limit)
  for the shade progress bar, title = headline value, body = detail
  segments. Channel IMPORTANCE_DEFAULT (LOW buries it in Silent and may
  block promotion; recreate the channel to upgrade existing installs -
  createNotificationChannel alone will not raise importance). Request
  POST_NOTIFICATIONS at first stream start. Formatting/progress math
  as pure helpers. Chip rendering itself is SystemUI-ranked - verify
  the posted record (promoted flag + extras) via dumpsys, not just eyes.
- **Badge:** `WideNavigationRailItem` has NO badge param in 1.5.0 — wrap
  its icon lambda in `BadgedBox { Badge() }` (recording dot on Logs).
- **Glass settings + edge (BLOO, FNB 2.1.19):** ship BLOO's
  `GlassSettings(ultraGlass, clarity=0.8)` via a static CompositionLocal
  from your persisted Appearance settings. Optics interpolate:
  backing = surface @ 0.9*(1-clarity), blur 18dp→1.5dp by clarity;
  ultra forces clarity 1 and ceilings (displacement 36dp, edge 30dp,
  fringe/specular 1.0). Surface edge = themed drop shadow (dark strong,
  light faint contact) + rim tinted from onSurface (hardcoded white rim
  vanishes on light themes). Cull cheap-glass draw off-window
  (onGloballyPositioned + drawWithContent gate) — many small pills are
  the most numerous glass nodes.
- **Gate it:** API 31+ only (`liquidGlassCapable()`); below that the same
  composable renders the flat tinted veil+rim, so callers never branch. Put
  a Settings toggle ("Liquid glass") so users/perf modes can disable it.
- **Perf rules from BLOO:** don't draw blur for off-window surfaces
  (window-position cull), don't use the full refraction on the many small
  chips (cheap small-radius `hazeBlur`, no grain), pin performance mode,
  keep one shared sheen Brush instance (no per-card allocation).
- **Floating elements ONLY** (toolbars, FAB-adjacent chrome, pills, chips) —
  never content cards/heroes; glass on a content card reads as a bug.
  Apply the effect on the floating element's OWN modifier with a transparent
  M3 container (`vibrantFloatingToolbarColors(toolbarContainerColor = Transparent)`),
  not a wrapper Box (wrapper bounds mismatch = ghost double-pill).
- **Defer enabling until after the first frame settles** (~1.2s): compiling
  the Haze optics shader blocks the first draw for seconds on software
  renderers and trips the launch input ANR (main thread parked in
  `RenderProxy.setStopped`, verified via `/data/anr` trace). Gate with a
  `glassReady` state set in a `LaunchedEffect`.
- **Backdrop sources only where glass samples** (bottom strip for compact
  bars, right strip for vertical bars) — full-window capture is wasted work.
- Verify in a screenshot: backdrop colour bleeding through the floating
  element's edges with a bright rim; one pill, no ghost outline.
- **Dock the FAB, don't stack it (FNB Studio 2.1.15):** the primary FAB
  lives INSIDE the bar surface — the floating toolbar's own FAB slot
  (vibrant) or a solid circle inside the glass pill. A separate floating
  FAB circle stacked against the bar covered the Logs destination in
  compact and duplicated icons in expanded (Bluetooth button + FAB both
  showing pair when unpaired, both showing record when connected).
  Pattern that avoids duplicates: FAB morphs pair→record→stop by
  connection state; a persistent Bluetooth pair/switch utility button
  appears in the same assembly ONLY when connected (when unpaired the
  FAB already is the pair action). One surface per orientation.
- **Full-bleed behind the floating bar (FNB Studio 2.1.17):** floating
  bars overlay content — never reserve a black strip/gutter for them.
  Compact: no Scaffold bottom reserve (bar in an overlay Box aligned
  BottomCenter); each screen's scrollable gets trailing padding INSIDE
  the scroll (`.verticalScroll(...).padding(bottom = 88.dp)` when
  width <600dp — padding after `verticalScroll` in the chain pads the
  scroll content, so the last item scrolls clear while earlier content
  draws behind/beside the pill). Expanded: no end gutter — cards run to
  the edge under the pill, which blocks what's behind it. A reserved
  92dp black gutter in landscape read as a huge black bar.
- **Liquid Glass FAB = flush pill end-cap (FNB Studio 2.1.16):** in glass
  mode the docked FAB is a stadium segment filling the bar pill's end —
  caller-sized to the pill height/width (compact ~72×68dp, expanded
  ~68×72dp) with no padding on the end sides, `RoundedCornerShape(50)`
  (fully round), glass-tinted veil + frosted rim over the pill's
  refracted backdrop (never nested hazeGlass). Expanded glass pill shape
  is also `RoundedCornerShape(50)` so its ends are fully round and match
  the segment curvature. Vibrant mode keeps the M3 FAB-slot circle.
- **Trap — `VibrantFloatingActionButton` fills its constraints:**
  `FloatingToolbarDefaults.VibrantFloatingActionButton` applies
  `Modifier.fillMaxSize()` internally. It is designed for the floating
  toolbar's FAB slot, which constrains it to the fixed FAB size. Used
  standalone (e.g. a separate floating FAB in a `Column`) WITHOUT an explicit
  size, it balloons to the parent constraints — a giant tinted surface
  covering the whole screen. This is how "turning liquid glass OFF breaks
  the app" happened in FNB Studio (≤2.1.13): the glass FAB had
  `requiredSize(56.dp)`, the vibrant FAB had no size. Rule: any standalone
  vibrant FAB gets `Modifier.size(56.dp)`; same for `AnimatedContent`
  icons inside a FAB (`size(24.dp)` fixed box). Symptom check: layout/
  semantics bounds stay correct at 56dp while the *draw* fills the window —
  it's a measurement-constraint bug, not a Haze/texture bug. Don't bisect
  glass optics for it.
- Credit in code comments: "BLOO-style (ServerReset/Bloo GlassSurface)".
- Canonical copies live in this repo's `components/` (`LiquidGlass.kt`,
  `FloatingGlassBar.kt`, `UpdateChecker.kt`, `AdaptiveLayout.kt`,
  `KeyboardShortcuts.kt`) — vendor-copy from there into each app (change
  package + marked constants: update `REPO`/`APK_ASSET_NAME`, toggle
  defaults), and keep app copies and repo copies in sync when you change one.

### Glass kit (`GlassHost` and friends)

For a new app start here; the notes above describe the older FNB Studio bar.

- Wrap the app in `GlassHost(glassEnabled = ...)`. Never set z-order by hand:
  Haze glass samples only sources with a LOWER zIndex, so equal layers show nothing.
- One API, two looks. Ship the switch (`GlassLookPicker` or a top bar action) and
  save it. Off means solid Material 3 Expressive, not grey glass.
- Glass is the card, bar, menu or sheet. Buttons on it are solid and tonal. Do
  not put glass on glass.
- Basics have ONE default look (BLOO's). Do not add style variants.
- In this kit cards may be glass (BLOO's pebbles). Reading-heavy content such as
  forms, charts and lists stays solid.
- Text over a picture needs `GlassTone.THICK`, which lays a readable backing.
- Give the app one world before polishing parts: a scene, drawn objects, a display
  face and a palette that all belong to the same idea. Correct components on a
  blank gradient still look generic. See `LakeWorld.kt`; draw your own, do not
  ship the lake.
- Each control should show its job: a level sloshes, a dial warms, a slider lifts
  its value above the finger. Motion stops with reduced motion.
- Test text contrast against the scene's own colours, moon included.
- Do not caption showcase components. They should explain themselves.

## 11. GitHub self-updates (learned from BLOO)

BLOO's update system (`app/.../update/`) for sideload builds. Adaptations
for plain signed-APK apps (semver tags instead of BLOO's CI run numbers):

- **Endpooint:** `GET https://api.github.com/repos/{owner}/{repo}/releases/latest`.
  Only count assets with `state == "uploaded" && size > 0 && browser_download_url`
  non-blank (BLOO's `ready` check) — a half-uploaded asset must never install.
- **Compare:** strip `v`, split on `.`, numeric compare vs
  `BuildConfig.VERSION_NAME`. Unit-test the comparator (equal, newer major/minor/patch, suffixes).
- **Gate (pure + persisted):** 24h debounce + snooze (7d "Later"); manual
  Check forces. **Stamp last-checked even on failure** so a rate-limited
  API never hot-loops. Distinct `Skipped` vs `UpToDate` results so a
  skipped check never clears a known-available update.
- **Installer detection:** if `PackageManager` install source is
  `com.android.vending` (Play), never self-update — Play owns the copy.
- **Download/install:** plain `HttpURLConnection` (no OkHttp dep needed) to
  `cacheDir/updates/`, progress % on a wavy indicator; install via
  FileProvider (`${applicationId}.fileprovider`, cache-path xml) +
  `ACTION_VIEW` `application/vnd.android.package-archive`.
  Permissions: INTERNET + REQUEST_INSTALL_PACKAGES (sideload builds only).
- **UX:** auto-check once at launch (silent unless newer); Settings →
  "App updates" card shows live status ("You're up to date (vX)"); an
  offer dialog shows release name/body with Download & install / Later.
- **Publish flow:** repo per app (`ServerReset/<App>`), `gh release create
  vX.Y.Z` with the signed APK named exactly as the checker expects
  (`FNBStudio.apk`-style constant). After publishing, verify ON DEVICE:
  install the same version, open Settings, confirm "up to date" — that
  proves fetch+parse+compare live. Full download-install of a *newer*
  build needs a second release to prove; say so honestly until done.
- **CI is the standard publisher (GlassWidgets, 2026-12-17):** all work is
  pushed to GitHub and the release APK is built by GitHub Actions, never by
  hand from a workstation:
  - `version.properties` (`versionCode=`, `versionName=`) is the single
    source of version truth; `app/build.gradle.kts` reads it (env vars
    `GLASSWIDGETS_VERSION_CODE/NAME` still override for one-off local builds).
  - `.github/workflows/release.yml` on push to main: read the version, skip
    if the `v<versionName>` release already exists, decode the keystore from
    repository secrets, run
    `:app:testDebugUnitTest :app:lintDebug :app:assembleRelease`, then
    `gh release create v<versionName> GlassWidgets-<versionName>.apk
    --generate-notes`. The SAME signing key as local builds is held only as
    repository secrets (`GLASSWIDGETS_KEYSTORE_BASE64`,
    `GLASSWIDGETS_STORE_PASSWORD`, `GLASSWIDGETS_KEY_ALIAS`,
    `GLASSWIDGETS_KEY_PASSWORD`) - never commit a keystore.
  - The in-app updater pulls from that same releases pool: UpdateChecker
    hits `releases/latest` and matches any ready `.apk` asset, so a CI
    release is exactly what users get offered.
  - **The releases pool must be publicly readable.** The updater fetches
    without credentials, and GitHub answers 404 for a private repo - the app
    then shows "Check failed". Either make the repo public or publish
    releases to a public releases-only repo (never embed a token in the
    APK). Symptom to recognise: `HTTP rc=404` in the updater log while
    `curl` with a token works fine.
  - **Do not use `android-actions/setup-android@v3`** - it runs
    `sdkmanager tools`, which no longer exists ("Warning: Failed to find
    package 'tools'") and fails the job. The ubuntu runner image already
    ships a licensed Android SDK; just let Gradle download what's missing.
  - **CI signing failures are secret problems:** `KeytoolException ... Tag
    number over 30 is not supported` or `Failed to read key  from store`
    (note the empty alias) means the keystore/password/alias secrets are
    empty or corrupt. Re-set them from the known-good keystore via the API
    (sealed box, e.g. pynacl) and confirm the local keystore opens with
    `keytool -list`.
  - **Verify the whole loop ON DEVICE before claiming it works:** install a
    previous release-signed build, open Settings → Updates, confirm
    "vX.Y.Z available", tap Download & install, accept the system installer,
    then confirm `dumpsys package <app> | grep versionName` shows the new
    version. A debug-signed build cannot update over a release-signed one
    (INSTALL_FAILED_UPDATE_INCOMPATIBLE) - test with a release-signed build
    of the older version.
  - To ship: bump `version.properties`, commit, push. Never upload an APK
    by hand.

### Release versioning: every push gets a fresh number, signed only

Per-push releases (Drive CI pattern): derive the next version from the
**max of existing release tags and git tags**, never from releases alone —
a deleted release or a publish that failed after tagging would otherwise
reissue (and collide with) an old number:

```bash
# Naming: major.minor.testing-update. Testing is a single digit: it
# increments per push from the max tag in the current minor line
# (releases AND git tags), and at 9 it rolls over to the next minor
# line instead of going two-digit (skipping any ancient tags there).
line_max_patch() {
  minor=$1
  rel=$(gh release list --limit 200 | grep -oE "drive-v0\.${minor}\.[0-9]+" | sort -t. -k3 -n | tail -1)
  tags=$(gh api "repos/$GITHUB_REPOSITORY/git/matching-refs/tags/drive-v0.${minor}." --jq '.[].ref' | grep -oE "drive-v0\.${minor}\.[0-9]+" | sort -t. -k3 -n | tail -1)
  latest=$(printf '%s\n%s\n' "$rel" "$tags" | sort -V | tail -1)
  if [ -z "$latest" ]; then echo -1; else echo "${latest##*.}"; fi
}
LINE_MINOR=0   # starting line (first build is 0.0.1); rollover past 9 is automatic
PATCH=$(line_max_patch $LINE_MINOR)
if [ "$PATCH" -ge 9 ]; then
  LINE_MINOR=$((LINE_MINOR + 1)); PATCH=$(line_max_patch $LINE_MINOR)
fi
if [ "$LINE_MINOR" = "0" ] && [ "$PATCH" -lt 0 ]; then PATCH=0; fi
echo "OC_VERSION_NAME=0.${LINE_MINOR}.$((PATCH + 1))" >> "$GITHUB_ENV"
echo "RELEASE_TAG=drive-v0.${LINE_MINOR}.$((PATCH + 1))" >> "$GITHUB_ENV"
```

- Gate the publish step on signing secrets existing (`if: env.SIGNED == '1'`
  after a prepare-key step that sets `SIGNED=0/1`); without them, warn and
  skip. **Never upload the debug/dev APK as a release** — debug builds are
  workflow artifacts only.
- Manual fallback when CI secrets are absent: build the signed release
  locally from the upload keystore kept outside the tree (passwords via env
  vars from the secrets store, never printed), verify with `apksigner
  verify --print-certs`, and upload via the API as the next tag. GitHub's
  releases list sorts by tag *created* date, so a draft published later can
  sort below older releases — `/releases/latest` (newest full release) is
  the reliable pointer.

## 12. Journal discipline (keep the skill alive)

Append dated entries to `JOURNAL.md` *in this repo* whenever a lesson is
earned the hard way (a clipped digit, a wrong keycode, a CRC scope):
what broke, the evidence (screenshot/test/log line), the fix, the rule it
became. Then fold durable rules back into SKILL.md. The skill is a living
document — if a lesson isn't in the journal, the next app relearns it.

## 13. Release checklist

1. `:app:lintDebug :app:testDebugUnitTest :app:assembleRelease` green on the build VM.
2. Emulator screenshots: compact, medium, expanded, extra-wide, font 1.3.
3. Signed APK installed over previous version on a real device; versionCode bumps every release.
4. Docs: README version/APK/test-count, homelab/app doc page, changelog entry, screenshots index; run docs-lint.
5. Publish the signed APK to the app's GitHub repo as a release (asset name = the checker's constant), then verify the installed app's update check reads "up to date".
6. Back up hubs/projects after structural changes.

## 14. Component catalog — every standard component, and where it lives

Point any new app at this table first. "Ships" = production code in
FNB Studio, vendor-copied into `components/` here; "Stock" = use the
Material 3 (1.5.0) component directly with the pattern noted;
"Absent" = deliberately not built (add stock when a real need appears).

`starter/` is a minimal buildable app that boots into the gallery: copy it to
scaffold a new app. It adds `../components` as a source dir (one copy of every
component), carries the support code (theme, models, protocol, drawables), and
its `:app:assembleDebug` + `:app:testDebugUnitTest` are the compile proof for
the whole component set.

The liquid glass kit has its own index in `components/README.md`.

| Area | Component | Where / pattern | Status |
|---|---|---|---|
| Actions | Filled / tonal / outlined / text buttons, disabled + danger states | `MorphButton.kt` (corner/fill morph, border sweep — no ripple) | Ships |
| Actions | Icon buttons (plain, filled, danger) | `MorphIconButton` in `MorphButton.kt` | Ships |
| Actions | FAB (pair/record/stop states, recording pulse over surface) | `PrimaryFab` in `PrimaryFab.kt` | Ships |
| Actions | Extended FAB (icon + label stadium) | `ExtendedFab` in `PrimaryFab.kt` | Ships (2.1.102) |
| Actions | Split button (primary + menu) | Stock `SplitButtonLayout`, §10 pattern (anchor menu to trailing only) | Ships (hero Pair) |
| Actions | Segmented selection | `PressGrowthGroup.kt` (balanced wrap, symbol collapse) or stock `ButtonGroup` | Ships |
| Navigation | Bottom bar destinations + top app bar | `FloatingBar.kt` assemblies; `StudioTopBar` pattern (§3) | Ships |
| Navigation | Wide navigation rail (medium/expanded) | `FloatingBar.kt` + `AdaptiveLayout.kt` | Ships |
| Navigation | Tabs / navigation drawer | Tabs: stock `TabRow` (gallery demo, in-page sub-navigation only). Drawer: stock `ModalNavigationDrawer` demonstrated in the gallery as a FULL-SCREEN SIBLING overlay (never inside the scroll column), with an explicit panel surface and animate-open-from-closed (`LaunchedEffect { drawerState.open() }`); `DrawerValue.Open`, not `Expanded` (material3 1.5) | Stock |
| Inputs | Switch rows | `SettingSwitchRow` in `Common.kt` | Ships |
| Inputs | Sliders (rubber-band, settle, keyboard, range ends) | `AnimatedSlider.kt` + `SliderEnds` | Ships |
| Inputs | Range (dual-thumb) slider | Stock `RangeSlider` (gallery demo, steps matched to quantization) | Stock |
| Inputs | Text fields (stadium outlined) | `StudioTextField.kt` | Ships (2.1.102) |
| Inputs | Search | Stock `SearchBar` InputField form (§10) + row-level token matcher | Ships |
| Inputs | Checkbox / radio / date / time pickers | Stock M3 with gallery demos: `Checkbox`, `RadioButton`, `DatePickerDialog`, `TimePickerDialog` (its `title` parameter is REQUIRED) | Stock |
| Feedback | Toasts (stack, fan-out, hold-pause, bar clearance) | `Toasts.kt` (replaces SnackbarHost deliberately) | Ships |
| Feedback | Badges (count + dot) | Stock `Badge`/`BadgedBox`; `UpdateBadge.kt` for the corner dot | Ships |
| Feedback | Progress (linear/circular wavy, contained loading) | Stock M3 Expressive indicators | Ships |
| Feedback | Skeleton loaders | `Skeleton.kt` (pulse box, static under reduced motion) | Ships |
| Containers | Cards (shell, collapsible, persisted) | `GlassCardShell` in `LiquidGlass.kt`; collapsible pattern §3-9 | Ships |
| Containers | Dialogs (hosted layer + platform fallback) | `GlassDialog.kt` (DialogLayer) | Ships |
| Containers | Bottom sheets | `GlassSheetShell` in `GlassDialog.kt`; sheet pattern in DeviceSheet | Ships |
| Containers | Menus, tooltips | Stock `DropdownMenu` (anchor pattern §10); `TooltipBox` + `PlainTooltip` + `TooltipDefaults.rememberPlainTooltipPositionProvider()` + `rememberTooltipState()` for long-press hints (verified live on device) | Ships |
| Containers | Chips & tags | Stock `FilterChip`/`AssistChip`; `InfoTag` + status pill in `Common.kt` | Ships |
| Containers | Lists with animated delete | `DisplayedItems.kt` (leaving-row hold + fade) | Ships |
| Display | Live stat tiles / hero readouts | `MetricTile.kt` (pure color resolution), `RollingNumber.kt` | Ships |
| Display | Charts | App-specific (`MeterChart.kt` pattern: canvas, tiered heights) — extract per app | Pattern |
| Motion | Page cascade, reveal text, entrances | `Cascade.kt`, `RevealText.kt`, `MotionEntrance.kt` | Ships |
| Motion | Page transitions, animated dialogs | `Motion.kt` (`AnimatedAlertDialog`, M3 Expressive curves) | Ships (GlassWidgets) |
| Motion | Tilt rim sheen, press growth/scale | `Tilt.kt`, `PressGrowBox.kt` | Ships |
| Motion | Live readout calm (cadence/smoothing/deadband) | `LiveUpdates.kt` + §9 patterns | Ships |
| Data | Persistent rotating log + diagnostics export | `RotatingLog.kt`, `DiagnosticsReport.kt` | Ships |
| Data | Ring log + in-app log viewer | `AppLog.kt`, `LogDialog.kt` | Ships (GlassWidgets) |
| Data | Session CSV export (pure formatter) | Tested pattern: header + summary + per-sample rows, US-locale fixed decimals | Ships (FNB) |
| Data | Cold-start frame telemetry | `StartupFrameMonitor.kt` | Ships |
| Data | Self-updates | `UpdateChecker.kt` (§11) | Ships |
| Glass | Liquid glass surfaces + bar/FAB assembly | `LiquidGlass.kt` + `FloatingBar.kt` (§10) | Ships |

**Using this in a new app:** vendor-copy the files, change the package
line, pin the §1 stack (material3 1.5.0, adaptive 1.3.0, haze 2.0.0),
then open the gallery (`ComponentsGalleryScreen.kt` — include it behind
a debug flag or a 7-tap version easter egg, as FNB does) and tap every
control before building screens on top. Unit-test the pure halves
(color resolution, gates, formatters, claim counters) exactly as the
FNB tests do — every row above marked Ships has a passing JVM test for
its pure logic in FNB Studio.

## 15. Motion & in-app logging defaults (learned from GlassWidgets)

### Motion is part of "done", not polish
Every state change the user can see should be animated; a snapping swap
reads as a bug. Use the M3 Expressive curves, not defaults:
- `EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)` for
  entrances, `EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)`
  for exits; 300ms in, 150ms out (`MotionMedium`/`MotionShort` in `Motion.kt`).
- Page switches: `AnimatedContent` with a fade plus a small horizontal slide
  (width/10), direction from the target index (`targetState > initialState`).
- Pop-ups: `AnimatedAlertDialog` in `Motion.kt` - `BasicAlertDialog` around an
  `AnimatedVisibility` surface (scale 0.9→1 + fade in, fade + scale out). It
  keeps the dialog composed until the exit finishes, so call it with
  `visible = show` instead of wrapping the call in `if (show)` - otherwise
  the exit animation can never play.
- Content that changes in place: `Modifier.animateContentSize()` on the card
  or column, and `animateItem()` on lazy-list items.
- Colors of stateful chrome (nav pills, status pills): `animateColorAsState`;
  text that changes: `AnimatedContent`/`Crossfade`.
- Zoom/scale gestures: animate the applied scale (`animateFloatAsState` with a
  spring), never the gesture itself; keep panning 1:1.

### Segmentation
- Three options with short labels: `SingleChoiceSegmentedButtonRow`.
- Long labels (product names) do NOT fit three segments on a phone - they
  wrap and clip. Use `FilterChip`s in a `FlowRow` (check icon on the selected
  one), or a dropdown when options grow.
- Group settings into titled sections (`SettingsSectionTitle` +
  `SettingsGroup`) so a screen reads as segments, not one long list.

### Logging: instrument like you mean it
- One `AppLog` front door (`AppLog.kt`): logcat + an in-memory ring buffer +
  a capped file restored at startup. Never log secrets or tokens.
- Log every boundary the app crosses: start/version, service and connection
  updates, each projected/long API call with its result or exception (stack
  traces via `AppLog.e(category, message, throwable)`), HTTP status codes,
  download milestones, installer handoffs, settings diffs, permission
  results, navigation, lifecycle, voice listen/speak events.
- Log durations for repeated paths (`refresh done in 592ms`) and a one-line
  digest of complex state (`availability=... battery=... media=4/0`).
- Ship an in-app viewer (`LogDialog.kt`): level filters, monospace entries,
  copy/share/clear, reachable from Diagnostics - the user can paste a report
  without adb.

## 13. Remaking custom components into standard M3E (OpenCode Android, Dec 2026)

When a screen still hand-rolls chrome, convert it to the stock component
and delete the custom branch in the same commit; verify with the owning
module's suite (`./gradlew :<module>:testDebugUnitTest`) before committing.
Proven remakes (canonical shapes — vendor-copy and adapt):

| Custom thing | Standard replacement |
|---|---|
| FAB-menu popup over the composer | `HorizontalFloatingToolbar` docked bottom-center: destinations as `IconButton`s, New as the vibrant FAB in the docked slot; reserve the toolbar height as bottom padding on the content so nothing hides under it |
| Canvas seek bar (track/thumb/gestures) | Material `Slider` (below) |
| Camera shutter Box+clickable | `Surface(onClick, shape = CircleShape, color = Transparent, border = BorderStroke(3.dp, White))` with the white disc inside; alias-import `Surface as MaterialSurface` when `android.view.Surface` is already imported |
| Search field container (fill+hairline+shadow lift) | Scheme roles only: fill `surfaceContainerHighest`, ring `outlineVariant` → `primary` on focus → `error`, no shadow |
| Chat bubble (no M3 component) | Keep the custom draw (reveal glow, run corners) but fill from `secondaryContainer` and stroke `outlineVariant`/`onSurfaceVariant` |
| Morphing send/stop/call face | Keep the morph geometry; colors from roles: Send primary/onPrimary, Stop errorContainer/onErrorContainer, Call secondaryContainer/onSecondaryContainer, Mic onSurfaceVariant |
| Glance widgets with a curated-theme branch | Always `GlanceTheme.colors` (delete the curated branch; danger = `error`) |
| One global channel for all servers' notifications | Per-server channels: id `<kind>:<sanitized persistenceID>`, name `"<server> • <kind>"`, created idempotently; base kind channel stays as fallback (see `components/Notifications.kt`) |
| Dual-skin `if (skin == Material)` branches | Keep the Material branch, delete the else, drop the skin imports module by module; delete the enum + persisted key last, when a repo-wide grep finds zero references |
| Inline filter field row (icon + BasicTextField + clear button) | Pinned-collapsed `SearchBar` with the `SearchBarDefaults.InputField` string-query form (query/onQueryChange/onSearch/expanded=false/placeholder/leadingIcon/trailingIcon); keep focus/semantics/testTag on the InputField modifier. The direct-params overload does not resolve on BOM 2026.x, and `InputField` takes no keyboardOptions there (its default IME search action submits) |
| Markdown/custom text styles from a desktop type scale | Derive from Material typography roles (`bodyLarge`, `labelMedium`, `headlineLarge/Medium/Small`, `titleMedium` by level) via `base.copy(...)`, applying tuned size/leading/weight on top and passing `MaterialTheme.typography` in from the composable factory; keep pure-logic constructors on a default `Typography()` |
| Viewer flight on hand-tuned springs | Capture `MaterialTheme.motionScheme` spatial/effects specs (`defaultSpatialSpec<Float>()`, `defaultEffectsSpec<Float>()`) at the composable host and pass them into the controller; keep the velocity handoff. Reduce Motion already flows through the app motion scheme |
| Plain-object spring simulation on hand-tuned `(duration, bounce)` curves (docked sheet drag) | Derive the curves from the expressive tiers once via a core bridge (`MotionSpring.fromComposeSpring`: `duration = 2π/√stiffness`, `bounce = 1 − dampingRatio`): open = slow-spatial, fold-back/detents/keyboard-ride/drag-release = default-spatial. The fast tier (ζ 0.6) overshoots landing rects and steps 33–44 pt in one 120 Hz frame — reserve it for free-flight exits. Simulation API unchanged, so its settling tests keep pinning positions, not constants (see `components/ExpressiveSpringBridge.kt`) |

Canonical copies in `components/` (vendor-copy into the app, change the
package and marked constants): `FloatingToolbarShell.kt`,
`SeekSlider.kt`, `CameraShutter.kt`, `InlineSearchField.kt`,
`SchemeFieldContainer.kt`, `BubbleAndFaceRoles.kt`, `GlanceWidgetTheme.kt`,
`Notifications.kt`, `MarkdownTypography.kt`, `ExpressiveSpringBridge.kt`.

Seek-bar Slider pattern (scrub hooks preserved — pause + ExoPlayer
scrubbing mode on first change, resume on finish, held time bubble kept):

```kotlin
Slider(
    value = fraction,
    onValueChange = { value ->
        if (scrub == null) begin()          // pause + isScrubbingModeEnabled = true
        scrub = value
        player.seekTo((value * duration).toLong())
    },
    onValueChangeFinished = { end() },      // seek, scrubbing off, resume if was playing
    enabled = duration > 0,
    valueRange = 0f..1f,
    modifier = Modifier.fillMaxWidth().testTag("…position")
        .semantics { contentDescription = …; stateDescription = "$position / $duration" },
)
```

Deliberately custom (no M3E component; keep, but draw from scheme roles
and the expressive motion scheme): the model-picker sheet drag (its springs now come from
the expressive tiers; the detent/dock simulation stays custom), the media-viewer flight
geometry (its specs now come from the motion scheme; the spring/velocity
handoff stays custom), Markdown rendering
(content machinery on Material typography roles), the morphing
send/stop face geometry and bubble reveal glow (interaction/shape, with
scheme-role colors), and Glance widget layout (Glance API; colors from
`GlanceTheme`).

Gotchas from the migration: scripted branch deletions can mis-cut a
brace when an else-block's lambda close shares the `if` indent — always
re-read the edited region and let the module suite be the judge. When
syncing to a build VM, rsync with `--delete` or deleted files linger and
shadow their replacements (duplicate-definition compile errors).

## 15. Reconnecting a lost Android device (adb)

A previously-reachable device can vanish after a reboot: the legacy
`adb tcpip 5555` port does not survive, and Android 11+ wireless debugging
uses a random port that needs pairing. Work through this in order:

0. **Use the central adb host.** The VM (192.168.86.217) holds the persistent
   wireless-debugging connection to the Pixel - `ssh vm` then
   `adb devices` lists it as `<ip>:<port>` (the port is random per session; it
   has been 44815, 5555, ...). Install/push from THERE:
   `adb -s <ip>:<port> install -r app.apk`. The hub's own adb usually cannot
   reach the device - do not fight it, and do not run a second adb server
   against the same device.
1. **If the VM has no device either** - try the known address, then sweep
   (below). A device still in legacy mode answers `adb connect <ip>:5555`.
2. **Sweep for the adb port, never blind-connect.** Only one host, only the
   ports, and identify adbd by its protocol (it answers AUTH/CNXN to a CNXN
   header) instead of guessing:
   ```python
   import socket, struct, concurrent.futures
   HOST = '192.168.86.36'
   CMD = 0x4e584e43  # CNXN
   HEADER = struct.pack('<6I', CMD, 0x00100000, 4096, 0, 0, CMD ^ 0xffffffff)
   def probe(port):
       try:
           s = socket.create_connection((HOST, port), timeout=0.2)
       except OSError:
           return None
       try:
           s.settimeout(0.4)
           s.sendall(HEADER)
           data = s.recv(24)
           if b'AUTH' in data or b'CNXN' in data:
               return port
       except OSError:
           pass
       finally:
           s.close()
       return None
   with concurrent.futures.ThreadPoolExecutor(max_workers=512) as ex:
       print([p for p in ex.map(probe, range(1, 65536)) if p])
   ```
   The header is SIX uint32s (command, arg0, arg1, data_length, data_check,
   magic) - a five-field pack raises `struct.error`.
3. **No listener found = the device is not advertising adb over the
   network.** Nothing on the host can fix that; stop and ask the user for
   one of:
   - USB: plug the device in, then `adb tcpip 5555` makes it wireless again
     until the next reboot, or
   - Wireless debugging (Developer options): the **port + pairing code**
     from "Pair device with pairing code", then
     `adb pair <ip>:<pair-port> <code>` and `adb connect <ip>:<connect-port>`.
     Pairing codes expire in minutes - ask for a fresh one.
   Never guess a pairing code and never widen the sweep to other hosts.
4. **One device, many projects: queue it.** When several tasks share one
   device, serialize them through a cooperative queue instead of racing for
   adb: `/share/tools/devshare.py run --device <pixel|fluffy|pve|vm|...>
   --label <task> -- <command>` (or `lock` / `unlock` around a manual
   session, `status` to see the line; `px` is the Pixel alias). It is a FIFO
   with heartbeat-based stale-lock recovery, so a crashed task cannot wedge
   the device. Anything that bypasses the queue is not serialized. A HUMAN
   can jump the queue with `override` (TTY-only, confirmed by typing the
   device name) - agents cannot.

## Provenance

Distilled 2026-12-14 from FNB Studio (initially "FNB58 Studio") v1.0→2.1.5:
reverse-engineered FNIRSI protocol app rebuilt generic for the whole FNB
family (BLE + USB HID), Material 3 Expressive adaptive/foldable shell with
floating toolbars, full keyboard/mouse support, Atkinson/system font
choice, Material You theming, phone-side energy + cost features, 27 unit
tests, signed releases installed on a Pixel 9. OpenCode Android (Dec 2026)
added §§11–13's CI versioning, per-server notification channels, and
custom-to-standard component remakes (3971 tests green at the rebuild
HEAD). Per-lesson detail lives in `JOURNAL.md`.
