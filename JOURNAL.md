# Journal — lessons earned the hard way

Append-only. Newest first. Each entry: what broke, evidence, fix, rule.

## 2026-12-25 — "Boring and generic" was a missing identity, not missing components

- **Broke:** the demo had dozens of correct parts and still looked like nobody's app. **Fix:** one drawn world (a lake at five hours), objects with character, a rounded wide display face, posters in place of placeholder art. **Rule:** decide what the app is about, then style parts from that.
- **Sliders never looked held while dragged:** the press gesture is cancelled after the drag starts, and its late "released" won. **Rule:** track press and drag separately and OR them.
- **White text vanished over a white moon:** scheme contrast tests passed because they never looked at the scene. **Rule:** test ink against the backdrop's colours too, and dim bright shapes that text scrolls across.

- **"Unlock" broke into "Unloc / k" at large type:** automatic text sizing checks height and overflow, not broken words. **Rule:** for display text, measure the longest word and shrink until it fits.

- **Only the first screenful had ever been rendered:** scrolled down, page titles were unreadable over the content passing under them, and a short sheet was half empty glass. **Rule:** take pictures of every page scrolled and every overlay open, not just the opening view.

## 2026-12-25 — Glass kit from BLOO, checked by rendering everything

- **Starter could not launch:** the manifest said `.MainActivity`, but the namespace is `com.lordreset.fnb58.core`, so it named a class that does not exist. The build passed; lint caught it. Rule: use the full class name when namespace and package differ, and keep a test that launches from the icon.
- **Glass showed nothing behind it:** Haze samples only sources with a lower zIndex. Rule: let `GlassHost` own the layers.
- **Captions vanished over pictures:** Haze paints its background colour only where no source is behind the glass. Rule: draw the readable backing yourself, on top of the refraction.
- **64 became 46 in right-to-left:** `RollingNumber` is a Row of digits, and Rows mirror. Rule: pin digits to left-to-right.
- **Blank icons:** three drawables had 24-unit paths under a 960 viewport. Rule: render every icon once; a build will not notice.
- **Gallery sections piled on top of each other:** many sections sat in one lazy item. Rule: one lazy item per section.
- **Rule:** render each part in light, dark, 2x type with right-to-left, and with glass off. Most of the faults above were invisible in code and obvious in a picture.

## 2026-12-19 — anchoredDraggable is one axis; coupled multi-axis sims stay custom

- Evaluated replacing OpenCode's OnePicker detent simulation (five coupled closed-form springs: top, bottom, side progress, reveal, reduce-fade; `step(dt)` driven synchronously by tests) with `AnchoredDraggableState`. Blockers: anchored state animates on the frame clock and exposes no manual `step(dt)`, so the deterministic physics tests (pose-at-time assertions, keyboard-riding retargets, pin-closing-to-composer) cannot drive it; it models one axis, leaving four custom solvers anyway; and bottom-edge keyboard sync needs per-frame retargets with preserved velocity that the anchored fling doesn't express.
- Rule: when a simulation's tests step physics manually with exact dt, that determinism is the product. Convert its spring *parameters* to the expressive tiers (done here), keep the integrator.

## 2026-12-19 — Shared-element transitions vs interactive flights

- Evaluated replacing OpenCode's media viewer flight (1624-line `MediaPresentation.kt`) with `SharedTransitionLayout` sharedBounds. Incompatible features with no shared-element equivalent: scrubbable drag-to-dismiss and predictive-back progress (shared bounds animate on their own clock), a pager whose page changes mid-flight, corner badges drawn riding home, and a hand-off where the landing thumbnail may not be composed yet (the flight waits frames for it to appear and re-reads its frame per frame).
- Rule: shared-element transitions fit non-interactive open/close pairs composed in one AnimatedVisibility. A viewer that is dragged, paged, zoomed and drawn into a composer slot keeps its hand-rolled flight — but take its specs from `MaterialTheme.motionScheme`, which this one already does.

## 2026-12-19 — When NOT to replace a custom recognizer with anchoredDraggable

- Evaluated replacing OpenCode's drawer `DirectionalPan` (Initial-pass watcher + `DrawerSpring` settle) with Foundation `anchoredDraggable`. Blockers with no stock equivalent: touch-point region arbitration (registered layout regions for drawer/list/card, exclusion zones for controls that own sideways drags, text-selection handle claims, horizontal-scroller ownership at the touch point, leading-edge width), hold-yield (a long-press drag that already began keeps the touch), a second gesture on the same surface (rightward drag on the open list reveals row times instead of moving the card), and settle semantics pinned by tests (arrival event within 1 dp for haptics, hard stop at the edge on flicks, velocity-preserved retarget).
- `AnchoredDraggableState` also needs a Compose frame clock to animate, which JVM unit tests driving the physics directly do not have; the swap would delete ~1200 lines of pinned gesture coverage for a behavior regression risk on the app's primary navigation gesture.
- Rule: convert springs/colors/geometry to the motion scheme freely (done), but keep recognizers whose decision table is the product. Document the decision table as pure functions so it stays testable.

## 2026-12-17 — GlassWidgets: motion pass + intense logging

### Snapping UI reads as broken
- **Broke:** tab switches swapped instantly, nav pills snapped, `AlertDialog`s appeared with no transition, and the three-option eyewear picker clipped its labels ("Gentle Monster" / "Warby Parker" wrapped and overflowed their segments).
- **Evidence:** emulator UI dumps; the segmented row at phone width with long labels.
- **Fix:** `AnimatedContent` page transitions with M3 Expressive curves, `AnimatedAlertDialog` (BasicAlertDialog + AnimatedVisibility; the exit plays before the window closes), `animateContentSize` on changing cards, `animateColorAsState` for pills, spring zoom; long-label pickers became `FilterChip`s in a `FlowRow`.
- **Rule:** motion is part of done - animate every visible state change; never put three long labels in a segmented row.

### "Check failed" while the same URL worked with a token
- **Broke:** the in-app updater could not see GitHub releases.
- **Evidence:** `HTTP rc=404` in the app log; the repo API reported `private: true`; unauthenticated `releases/latest` returned 404 vs 200 with a token.
- **Fix:** made the releases repo public (owner approved). The updater must fetch without credentials; never embed a token in the APK.
- **Rule:** an auto-updater needs a publicly readable releases pool.

### Logging that answers questions
- **Rule:** one `AppLog` front door (logcat + ring buffer + capped persistent file restored at startup); log every boundary crossed with durations and a one-line state digest; ship an in-app viewer with filters and copy/share so a report needs no adb.

## 2026-12-14 — FNB Studio 2.1.x (the founding project)

### Window-sized hero digits clip in two-pane layouts
- **Broke:** at 914dp expanded width the power digits (sized from window width, capped 104sp)
  overflowed the half-width pane; the "W" was cut off mid-glyph.
- **Evidence:** emulator capture `v214-meter-expanded.png` (pre-fix).
- **Fix:** size digits from the actual pane via `BoxWithConstraints`
  (`paneWidth * 0.24`, clamped by window tier).
- **Rule:** any hero-sized text takes its constraint from its pane, never the window.

### Units orphan onto their own line; pills wrap mid-tag
- **Broke:** "2.000 V" wrapped to "2.000 / V"; the Hz tag pill wrapped to two lines.
- **Fix:** value+unit as one baseline Row (number + smaller muted unit);
  tags `softWrap=false` in a horizontally scrolling row; short stat labels
  ("AVG", "TOTAL") in narrow columns.
- **Rule:** wrap the *content*, never split a value from its unit; pills never wrap.

### Segmented labels clip on wide panes ("10 min" → "10")
- **Fix:** drop to `labelSmall` at ≥840dp in the chart's segmented control.
- **Rule:** check every fixed-form control at the narrowest pane it can land in.

### Ctrl+P "didn't work" for an hour — wrong test keycode
- **Broke:** synthetic Ctrl+P testing used `keycombination 113 37`.
  Android KEYCODE_P is **44**; 37 is `I`. The app was correct the whole time.
- **Fix:** debug `logcat` tag printing `event.key == Key.P` settled it in one run. Tag removed after.
- **Rule:** when a shortcut "fails", log the raw key first. Keycodes: P=44, L=41, CtrlLeft=113, digits = keyevent 8+n.

### `PointerIcons.Hand` doesn't exist
- **Broke:** compile error — the API is `PointerIcon.Hand`
  (`androidx.compose.ui.input.pointer.PointerIcon`, Companion getter).
- **Rule:** verify Compose API names against the cached AAR (`javap`) instead of guessing plurals.

### Tiny costs display as $0.0000
- **Broke:** `formatUsd` at %.4f turned 0.1578 Wh × $0.16/kWh into "$0.0000".
- **Fix:** tiered precision — %.6f below $0.00005, %.4f below a cent, %.2f above.
- **Rule:** formatters need a tiny-value tier; test the boundary values.

### Community protocol write-ups contain load-bearing errors
- **Broke (in research):** third-party docs claimed `0x87` = clear-all and a
  4-byte trigger payload; the official app's bytecode says release-trigger
  and 3-byte payload. USB HID CRC scope was also narrower than documented
  (bytes 1..62, sync excluded) — verified against INIT vectors 8E/96/9E.
- **Rule:** the shipped artifact is the only authority. Verify every
  checksum/length/opcode against captured frames before coding to it.

### Full BLE scan is the cheapest hardware-presence test there is
- **Lesson:** before concluding "no hardware", run the app's own scan on a
  real phone and count non-matching devices too (12 found, 0 FNB). It
  proves radio, permissions, filter, and absence in one screenshot.
- **Rule:** absence evidence beats assumptions when a pairing test is blocked.

### Settings "View" button wired to a default no-op
- **Broke:** `onShowShortcuts` defaulted to `{}` and the caller never passed
  it — the button did nothing, silently.
- **Rule:** grep every default-empty lambda parameter for call sites; a dead
  button is worse than no button.

### Backup died quietly at a tool timeout
- **Broke:** a foreground 900s timeout SIGTERM'd the hub backup mid-tar;
  the partial tarball looked plausible (2.9G).
- **Fix:** rerun in background, `gzip -t` the result before trusting it.
- **Rule:** verify backups by integrity test, not by file size; long jobs go to the background tool.

## 2026-12-14 (later) — Liquid glass + GitHub updates, learned from BLOO

### Hard-edged backdrop discs look broken behind glass
- **Broke:** first GlassBackdrop used solid alpha circles; at tablet density they rendered as giant flat discs with visible edges across the pairing screen.
- **Fix:** radial gradients (colour → transparent) at lower alpha, smaller, corner-anchored. Screenshot-verified subtle bleed with no disc edges.
- **Rule:** backdrop fields for glass are always feathered radial gradients.

### BLOO update gate: Skipped ≠ UpToDate, stamp on failure
- **Learned from ServerReset/Bloo `update/`:** debounce/snooze gate, last-checked stamped even when the fetch fails, Play-installer detection suppresses self-update, assets must be `state=="uploaded" && size>0`.
- **Adapted:** semver tag compare instead of BLOO's CI run numbers; HttpURLConnection instead of OkHttp.
- **Verified live:** published ServerReset/FNB-Studio v2.1.6, installed it on a Pixel 9, Settings read "You're up to date (v2.1.6)" from the launch auto-check. (Download-install of a strictly newer build still needs a second release to prove end-to-end.)

### Glass cost check
- Haze 2.0 (`haze`, `haze-blur`, `haze-glass`) needs a `HazeState` + `hazeSource` backdrop; `hazeGlass` optics API is ExperimentalHazeApi. API<31 falls back to veil+rim only. Fixed `HazePerformanceMode.Performance` (BLOO pins it; Adaptive pops resolution mid-gesture).

## 2026-12-14 (later) — Glass belongs on floating elements only; first-frame ANR

### Hero-card glass removed by owner direction
- Glass on the big content hero read as decoration fighting the content; BLOO itself reserves refraction for floating elements (search pill, tab chrome) and flat blur/cheap glass for nested panels and chips.
- **Rule:** liquid glass = floating chrome only (bars/pills), always optional (Settings toggle), API 31+ with flat fallback.

### Wrapper-Box glass double-pill ghost
- Wrapping VerticalFloatingToolbar in a Box with the effect produced a mismatched ghost pill behind the real one.
- **Fix:** apply `liquidGlassEffect` on the toolbar's own modifier + transparent M3 container colour (`toolbarContainerColor` param — note the name, javap-verified).

### First-frame ANR from shader compile (emulator)
- **Evidence:** `/data/anr` trace — main thread parked in `RenderProxy.setStopped`/`future.get` during first draw; input dispatch timed out at launch.
- **Fix:** defer glass enable ~1.2s after first frame (`glassReady` state) + restrict Haze sources to the bar zones (170dp strips) instead of full-window capture.
- **Rule:** gate heavy first-frame effects behind a post-first-frame flag; keep backdrop capture area proportional to where glass actually is.

## 2026-12-14 (later) — Ember exclusion

- Ember (Gen5W car head unit, Android 4.4/API 19) intentionally does NOT get liquid glass or self-updates: Haze blur needs API 31+, and unattended installs on a car unit are unsafe. Shared components target modern phones/tablets; check the target platform before vendoring.

## 2026-12-14 (later) — Cheap glass for small floating surfaces; a silent no-op patch

- BLOO's `appHazeEffect(cheap=true)` (small-radius blur, no grain, fixed Performance mode) is the right glass for numerous small floating chips: the refraction bend is invisible at chip size but costs extra passes. FNB's StatusPill now uses it via `cheapGlassEffect` + a `LocalGlassHazeState` CompositionLocal (BLOO's `LocalBackdropHaze` pattern) so screens don't thread the state.
- **Bug caught by re-reading code:** an earlier "48dp target" fix for StatusPill silently no-op'd (replace() without assert on a string that had already changed) — the pill stayed 36dp with no hand cursor for two releases. Replaced with asserted patches.
- **Rule:** every patch script asserts its anchors; a silent no-op replace is a bug factory. Verify by grepping the result, not by trusting the script's exit code.

## 2026-12-14 (later) — The FAB itself can be glass

- Owner direction: the FAB (floating action button) should be glass too, under the same Settings toggle. `LiquidGlassSurface` gained BLOO's clickable pattern (`Role.Button` + onClickLabel + semantics); the vibrant FAB swaps to a tinted glass circle when glass is on, solid vibrant when off. Verified compact + expanded on emulator.
- **Rule:** floating elements means ALL of them — bars, pills, and the FAB — behind one toggle.

## 2026-12-14 (later) — Glass sheet, not bar-plus-FAB

- Owner correction after the glass-FAB build: "like the search bar in BLOO, just a real sheet of floating glass." FNB's compact bar became one `GlassSheetBar` pill (destinations + divider + primary circle inside); vertical bar likewise one sheet column. The separate glass FAB circle was retired.
- **Rule:** glass-on floating chrome is a single sheet surface; the primary action is a solid circle *inside* it. Bar-plus-blob reads as two competing elements.

## 2026-12-14 (later) — Animate the FAB/primary

- Owner: "Animate the fab as well." Primary action (in both glass sheet and vibrant FAB forms) now: AnimatedContent icon morph (fade+scale springs) on state change, spring press-scale (0.88) from the button's own interactionSource, and an infinite expanding halo while in the stop/recording state. All inside the sheet — animation without breaking the one-sheet rule.
- Emulator caveat: first glass frame on swiftshader can take >8s of shader compile (kernel time in qemu pipe); deferred glass (1.2s) still lands after the first flat frame, so screenshots taken too early show the pre-glass toolbar. Wait for the sheet, don't debug the delay.

## 2026-12-14 (later) — FAB must float, not sit in a cutout

- Owner direction: "the fab should actually be floating instead of a cutout so that stuff can go behind it." The primary action moved out of the toolbar/sheet slot into a separate always-on-top floating element (overlapping the sheet's edge; content scrolls behind it), in both glass and vibrant forms.
- Startup artifact (emulator only): for the first seconds after launch on swiftshader, the FAB glass surface can paint at window size before its first capture settles (semantics bounds stay correct 56dp throughout; warmed-up renders and real GPUs are clean). Don't chase it — verify warmed up.
- AnimatedContent inside a FAB needs an explicit intrinsic size (24dp) or it can balloon the surface in a Column.

## 2026-12-14 (later) — "Disabling liquid glass breaks the entire app" (FNB Studio 2.1.14)

- User report: toggling Liquid glass OFF painted a giant pink rounded surface over the whole screen, FAB icon centered in it. Layout/semantics bounds stayed correct (56dp FAB) — draw-layer artifact.
- Long bisect exonerated, one by one: entrance-scale graphicsLayer, AnimatedContent icon morph, the glass FAB surface itself (hazeGlass optics + veil), strip-restricted backdrop sources, press-scale layer. All reproduced with each removed.
- Root cause (bytecode of material3 1.5.0): `FloatingToolbarDefaults.VibrantFloatingActionButton` applies `fillMaxSize()` to its content surface. It only works inside a floating toolbar's FAB slot, which constrains it to the fixed FAB size. FNB used it standalone for the separate floating FAB with no size modifier — in the expanded `Column` it measured to the full content width × remaining height (615dp × 187dp pink blob on Pixel landscape); in compact it filled the bottom-bar box. The glass branch never triggered it because `LiquidGlassSurface` was wrapped in `requiredSize(56.dp)`. So glass ON was always fine; glass OFF (the only path using the vibrant FAB) ballooned.
- Fix: `Modifier.size(56.dp)` on the standalone vibrant FAB. Bisect stubs reverted (entrance scale, AnimatedContent morph, glass FAB surface all restored — none were causes). Verified on Pixel 9: launch with glass-off persisted, ON→OFF and OFF→ON cycles in compact portrait and expanded landscape; pink now confined to the 146px FAB circle. Released as FNB Studio 2.1.14 (29 unit tests pass).
- **Rule:** a component that fills constraints is only safe inside its designed slot. Standalone floating FABs (vibrant or glass) always carry an explicit 56dp size; AnimatedContent icons get a fixed 24dp box. When bounds are right but paint is huge, suspect fillMaxSize/measurement constraints before glass textures/shaders.

## 2026-12-15 — Dock the FAB; Bluetooth is part of the FAB assembly (FNB Studio 2.1.15)

- Owner, on the 2.1.14 screenshots: "Why is the Bluetooth button not part of the fab?" then "The fab and Bluetooth icon stack either horizontal or vertical" looks horrible. The separate floating FAB (2.1.13 direction) overlapped the compact bar covering the Logs destination, and in expanded stacked a second Bluetooth icon under the sheet's Bluetooth button (or a second record icon once connected).
- Fix: docked assembly. Vibrant: FAB in the floating toolbar's own `floatingActionButton` slot (reserved space, standard M3). Glass: solid emphasis circle inside the one glass pill. FAB morphs pair (unpaired) → record → stop; a Bluetooth pair/switch utility button joins the SAME assembly only when connected (no duplicate icon in any state). Vertical bar drops its own record button (the FAB is record).
- **Rule update:** supersedes the 2026-12-14 "FAB must float, not sit in a cutout" entry. A separate overlapping FAB reads as a stacked blob against a bar; dock it in the bar's own slot/surface. `components/FloatingGlassBar.kt` `FloatingGlassFab` now implements the docked form (solid-in-pill / vibrant-in-slot, explicit 56dp).
- Verified on Pixel 9: compact + expanded × glass on/off. Connected-state layout (Bluetooth utility appears, FAB morphs to record) not device-verified — no physical meter available; same ToolbarIconButton component, conditional only.

## 2026-12-15 (later) — Liquid Glass FAB as flush pill end-cap (FNB Studio 2.1.16)

- Owner: "The Liquid Glass FAB also features a fully round pill shape" (chosen over a distinct inset circle). The glass FAB is now a stadium segment flush with the bar pill's end — same curvature as the pill end (compact right end 72×68dp, expanded bottom end 68×72dp), glass-tinted primaryContainer veil + frosted rim over the pill's refracted backdrop (no nested hazeGlass). Expanded pill shape changed 28dp corners → RoundedCornerShape(50) fully round to match. Vibrant FAB (toolbar slot circle) unchanged.
- **Rule:** a docked glass FAB reads best as the pill's own end-cap, not an inset circle floating inside the pill surface.

## 2026-12-15 (later) — Full-bleed behind the floating bar (FNB Studio 2.1.17)

- Owner: the bar should block content behind it; instead there was "a huge black bar when it's horizontal that doesn't let content go behind or next to it" (chosen fix: full-bleed behind bar). Causes: Scaffold bottomBar reserve in compact (content viewport ended above a full-width container strip) and a 92dp end padding gutter in expanded (cards pushed left, black surface strip at right in landscape).
- Fix: bar overlays page (Box BottomCenter, no Scaffold); expanded page has no end padding — cards run under the pill, pill blocks what's behind. Scroll clearance via trailing padding INSIDE each scrollable (`verticalScroll().padding(bottom = 88.dp)` when window width <600dp; LocalConfiguration avoids plumbing `adaptive` into helper composables that don't receive it — that was the first compile failure here).
- **Rule:** floating chrome overlays; reserves create black bars. Pad inside the scroll, not around the viewport.

## 2026-12-15 (later) — Glass lacked refraction: platform backdrop + clear veil (FNB Studio 2.1.18)

- Owner: "the glass needs to actually have refraction and stuff just like a bloo. Right now it's missing that." Diff vs BLOO (ServerReset/Bloo GlassRefraction/GlassSurface/AppBackdrop/SearchPill): our GlassOptics constants were byte-identical to BLOO's, but (1) veil tint surfaceContainerHigh @0.66 vs BLOO glassTint white@2% dark / surfaceContainer@6% light — the veil smothered all bending; (2) we sampled HazeInput.Sources on decorative strip backdrops, BLOO's pill samples HazeInput.Backdrop (actual drawn pixels) with HazeFeatureFlags.isPlatformBackdropEnabled=true set in Application.onCreate.
- Fix: flag in MainActivity.onCreate (before setContent), HazeInput.Backdrop for hazeGlass + cheap hazeBlur, BLOO veil (glassVeilTint by surface luminance), full-window offscreen AppBackdrop-style gradient+glows as Sources fallback, FAB segment tint 55%→35%. Verified on Pixel 9: Alerts card behind pill visibly blurred/bent inside the pill, icons on top sharp.
- Also migrated selectors to expressive ButtonGroup/toggleableItem (overflowIndicator required; weight is a param; WideNavigationRailItem badge param does not exist in 1.5.0 — BadgedBox around icon).

## 2026-12-15 (later) — Glass clarity/Ultra settings, shadow, cull (FNB Studio 2.1.19)

- Ported BLOO LocalGlassSettings faithfully: persisted clarity (0.8) + ultraGlass; optics backing 0.9*(1-clarity), blur lerp 18dp→1.5dp, ultra ceilings displacement 36dp / edge 30dp / fringe+specular 1.0. Settings UI: Ultra switch + clarity slider (disabled under ultra/off). Verified on Pixel 9 (prefs persist glass_ultra=true; ultra pill rim shows vivid chromatic fringe vs normal).
- glassEdge: drop shadow before clip (dark 10dp @.38, light 2dp @.06 via foundation shadow()) + rim from onSurface (was hardcoded white gradient — invisible on light themes). Cheap glass gained BLOO cullOffscreenDraw (y-window gate + drawWithContent). Evaluated and deferred: DeviceSheet SearchBar (expressive, next round candidate) and BLOO's org-wide ExpressiveButtonGroup press-growth layout (custom Layout, too deep to port whole).

## 2026-12-15 (later) — Expressive SearchBar filter in device picker (FNB Studio 2.1.20)

- Built the deferred DeviceSheet SearchBar: M3 SearchBar (InputField overload — direct-params overload fails to resolve on material3 1.5.0, verified by compiler) filtering scanned BLE devices by name/address substring, searching FNB+other devices while querying, match-count line, no-matches card, trailing clear icon. Pure filterDevices() + 3 unit tests (32 total pass).
- Verified on Pixel 9 end-to-end: typed "zzqq" → "0 matches for zzqq" + NoDevicesMatch card; tapped clear (x) → placeholder/list/show-all restored. Also verified on signed release install.
- Next candidates noted: BLOO ExpressiveButtonGroup press-growth layout (custom Layout port), SplitButtonLayout for Pair actions.

## 2026-12-15 (later) — SplitButtonLayout Pair actions + expanded pill collision (FNB Studio 2.1.21/2.1.22)

- Built SplitButtonLayout for hero Pair CTA: leading Pair (fillMaxWidth, 56dp), trailing chevron opening DropdownMenu anchored in a Box around the trailing button (USB meters / Reconnect saved / Demo in debug). Replaces stacked separate Reconnect button. Verified on Pixel 9: menu items conditional on saved-meter presence; Demo action connects + streams live.
- Collision found in expanded verification: with full-bleed content (2.1.17), the trailing segment sat under the floating vertical pill and was unreachable. Fix: 92dp end inset on hero buttons in wide modes (adaptive.mode != COMPACT). Re-verified expanded: chevron clear of pill, menu opens upward anchored to trailing button.
- Also: stale `wm size` override on the test Pixel (1812x2176) distorted layouts and poisoned screenshots for a while — reset with `wm size reset` when aspect looks wrong.

## 2026-12-15 (later) — BLOO press-growth ported to selectors (FNB Studio 2.1.23)

- Ported ExpressiveButtonGroupMath (seamPressReserve 0.18, redistributeForPress growth 0.42, clampLineToBudget, largestRemainderWidths) + expressivePressFraction (interaction-stream Animatable, damping .88, finish-push-first) into components/PressGrowthGroup.kt, simplified to single-line (no wrap/symbol-only/equalWidths-sharing layers of BLOO's full Layout): fill mode water-fills weighted shares never below content basis; wrap mode rests at content+reserve. Stock ToggleButton items via PressGrowthGroupScope.toggleItem (checked/label/onSelect/weight).
- Applied to Theme/Font/TempUnit/chart-window selectors. Pixel 9 verified: press-hold Light mid-press shrank System pill 271px→235px at constant group width; press math unit-tested (36 total pass).
- API notes: Layout lives in androidx.compose.ui.layout (not foundation); measurePolicy lambda needs explicit List<Measurable>/Constraints types for overload resolution here; group content lambda must be @Composable.

## 2026-12-15 (later) — Press-growth wrap + symbol-only collapse (FNB Studio 2.1.24)

- Completed the BLOO port: balancedLineBreaks (greedy + balance binary search over basis+reserve, cached by maxWidth), per-line symbol-only decisions (chooseSymbolOnly biggest-savers-first, resting-pass cache with 24dp return hysteresis, collapseTogether), and MorphButtonLabel-style glyph/label Layout (min intrinsic = glyph; label dropped whole when measured < glyph+gap+label; height still accounts for undrawn label).
- Assignments: connected clusters (Theme: wrap=false, collapseTogether=true, icons phone/sun/moon) vs wrapping rows (Font/Temp/chart: wrap=true). Font/Temp rows restacked label-above-group — a weighted label column beside a wrap group gets crushed because Row measures the unweighted group at natural width first.
- Verified Pixel 9 at 411dp (icon+label), 274dp wm-override (Theme icons-only together), 228dp (Font wraps two balanced lines, labels intact). 39 unit tests pass (wrap/collapse math added).

## 2026-12-15 (later) — Standalone SafeExpansiveButton press-growth (FNB Studio 2.1.25)

- Ported BLOO SafeExpansiveButton's non-group Layout path as PressGrowBox: cached natural width from a resting pass (minWidth zeroed), pressed width = cached*(1+0.42p) capped by room; fillOnPress grows toward room capped min(max(cached,480dp),1.25*cached). Same interactionSource feeds button + growth; fraction read at layout time.
- Applied to hero split-button leading Pair (grows, pushing trailing segment; leading rest is natural width — the split layout measures trailing first at intrinsic width so growth consumes the slack before it) and Lab pair button. Pixel 9 verified: press-hold grew assembly 570px→755px. grownWidth() unit-tested.
- Note: PressGrowthGroup fill-mode water-fill already implements BLOO's equalWidths sharing pass (basis-protected proportional shares) — no separate port needed.

## 2026-12-15 (later) — MorphButtonCore press chrome ported; surface audit (FNB Studio 2.1.26)

- Audit of remaining surfaces vs BLOO/M3E: plain M3 Buttons on primary paths (Lab pair, Meter logging, device-row Pair) had only state-layer ripple — no shape/color morph. Display surfaces (MetricTile, hero) and StatusPill (glass chip over LoadingIndicator) and SettingSwitchRow (real M3 Switch inside a row) stay custom compositions over real primitives; chart is Canvas by necessity.
- Ported MorphChrome condensed: morph = animateFloatAsState(active||pressed, spring(damping .82, StiffnessLow)); cornerPercent lerp 50->28; restingShape remembered; fill animateColorAsState spring MediumLow (disabled>active>container); combinedClickable ripple clipped to morphing shape; clearAndSetSemantics on chrome, semantics (role+onClick/disabled) merged on outer Box. Applied with shared interactionSource inside PressGrowBox (Lab) and standalone (logging active=recording primary->error; device-row Pair tonal).
- Verified Pixel 9: Lab button mid-press corners squared + grown; logging button rests in active morph (error fill, 28% corners) while recording.

## 2026-12-15 (later) — MorphButton extended to all primary actions (FNB Studio 2.1.27)

- Extended MorphButton (2.1.26) to Settings DeviceCard Pair/Switch and DeviceSheet Scan, USB Refresh/Connect, Explore demo, Allow Bluetooth, Done. Outlined secondaries (Stop scan, Disconnect) intentionally stay plain M3 OutlinedButton — morph chrome is for filled primary/tonal actions.
- Verified Pixel 9: DeviceCard Pair corners square mid-press (pill 50% -> 28%); sheet Refresh morphs mid-press; sheet renders converted tonal MorphButtons. 41 unit tests pass, release 2.1.27 installed on device.

## 2026-12-15 (later) — Audit ports: liquid StatusPill + single-node switch rows (FNB Studio 2.1.28)

- StatusPill was our richest chip (morphing LoadingIndicator, pulsing dot, rate readout) but used cheap blur; BLOO MetaChip uses full liquid refraction via GlassSurface. Ported: pill now LiquidGlassSurface (CircleShape, status-container tint @45% as veil over platform backdrop, press scale + shadow + adaptive rim from 2.1.19), label/rate ellipsized to one line. cheapGlassEffect remains for small static chips.
- SettingSwitchRow -> BLOO ToggleRow semantics: row carries toggleable(Role.Switch) so TalkBack sees one switch node; the M3 Switch thumb is visual-only inside clearAndSetSemantics. Audit kept: MetricTile/hero stay custom display surfaces, chart is Canvas, IconBadge/BrandMark have no M3/BLOO equivalent worth replacing.
- Pixel 9 verified visually + row-text tap toggles (uiautomator dump gets Killed on that device and serves a stale file — do not trust dumps there; identical bounds across builds are the tell).

## 2026-12-15 (later) — Glass hero cards + concentric corners (FNB Studio 2.1.29)

- Audit correction: BLOO's "aurora" is car-photo imagery, not an animated gradient — AppBackdrop (static gradient + glows, offscreen) is already the faithful port (done in 2.1.18). Real remaining gap was hero material: BLOO hero/status cards are GlassSurface shells, ours were opaque Surfaces.
- Ported: welcome + live heroes -> LiquidGlassSurface (HeroShape, primaryContainer @45% veil over platform backdrop, contentColor onPrimaryContainer), opaque Surface fallback when glass off. Extracted PairHero content into a lambda so both branches share it. Verified Pixel 9: frosted heroes with glows through tint, digits sharp.
- Corner tokens aligned to BlooShape concentric system: TileShape 28->24dp (CardCorner), SmallTileShape 24/10 asymmetric -> uniform 16dp (InnerCorner), TileAccent base 28->24 keeping 10dp scoop. HeroShape asymmetric signature kept.

## 2026-12-15 (later) — Status-bar scrim + glass list cards (FNB Studio 2.1.30)

- Audit: StudioTopBar already MediumFlexibleTopAppBar (kept) but opaque in both states; BLOO's signature top chrome is StatusBarScrim (Widgets.kt) — tapering tint gradient over the status strip, blur measured not worth it on Pixel (2/255 max diff) so tint-only in current BLOO. Ported exactly: StatusStripTint 0.18 dark / x2 light, stops 0/.45/.8/1, drawn at root under sheets, glass-gated here.
- TopAppBar container/scrolledContainer transparent when glass on (backdrop shows through flexible bar).
- Saved-log cards -> LiquidGlassSurface shells (tint @45%, press scale, rim+shadow) with opaque Surface fallback; nested export/delete IconButtons unaffected (content layer above glass). Verified Pixel 9 with a live-saved demo session: frosted card, sharp sparkline/stats; scrim taper visible behind clock.
- IconBadge/BrandMark audit: no BLOO/M3 equivalent worth replacing (BLOO badges are custom dot/badge fills too) — kept, documented.

## 2026-12-15 (later) — Glass log detail + device-row press morph (FNB Studio 2.1.31)

- LogDetailPane: DetailStat tiles use cheap blur glass (small+numerous rule, no shadow when nested), MeterChartCard is a LiquidGlassSurface shell (tint @45%), Export CSV is a MorphButton. DeviceRow: BLOO list-row press feedback — expressivePressFraction drives corner 16dp->12dp + fill lerp toward primaryContainer on the row's own interactionSource (Surface shape/color animated; row recomposes only during the ~300ms press).
- Audit kept custom: chart Canvas + drag-range selection (domain chart, no BLOO equivalent), BrandMark (brand asset), IconBadge (container chip; BLOO badges likewise custom fills).
- Verified Pixel 9: detail sheet tiles/chart/Export render glass; held device row fill lightens toward primary while siblings stay dark.

## 2026-12-15 (later) — Power-lean glass tiers (FNB Studio 2.1.32)

- Ported BLOO DeviceStatus/PowerPolicy tiering: lean = batterySaver || thermal>=CRITICAL || manualLean -> cheap blur (CardBlurRadius 22dp); lowTier hardware (media class <12 / <8GB / <8 cores / isLowRamDevice) -> flat; our addition: thermal EMERGENCY+ also flat (hard tier). Detected via isPowerSaveMode + ACTION_POWER_SAVE_MODE_CHANGED receiver + OnThermalStatusChangedListener (API29+) + ON_RESUME refresh; provided via LocalPowerTier; LiquidGlassSurface branches liquid/cheap(22dp Backdrop blur)/flat-skip; cheapGlassEffect goes flat under FLAT and 22dp under CHEAP (14dp normal).
- tierFor() pure + 4 unit tests (45 total). Pixel 9: battery saver on (settings global low_power=1) -> CHEAP pill screenshot (flat soft blur, no fringe); gfxinfo scroll runs liquid 1300f/90th12ms/3.0% janky vs saver 701f/90th13ms/0.43% janky — totals confounded by saver's refresh cap, tier behavior is the evidence. low_power restored 0 after.

## 2026-12-15 (later) — MorphButton completed across primary actions (FNB Studio 2.1.33)

- Extended MorphButton to Logs Start/Stop (both panes), Meter error Retry + Pair-different, Lab Read-all-groups, Settings View/Check/Install/Working, detail-sheet Export. Kept plain: AlertDialog confirm buttons (dialog platform pattern) and outlined secondaries (Stop, Disconnect, Delete, Clear group).
- Verified Pixel 9: Logs Stop MorphButton corners square mid-press vs rest pill (50%->28% morph). 41 tests pass, release 2.1.33.

## 2026-12-15 (later) — Frame-governor struggling tier (FNB Studio 2.1.34)

- Ported BLOO FrameBudgetJudge verbatim (window 48, trip 24, settle 5s, recover 20s calm, latch on second trip, pause>700ms ignored) + FrameMetrics listener condensed (no GPU hint session, no refresh-rate voting — Pixel panel has only 60/120 modes so step-downHz is null there anyway). BLOO ships STEP_ASIDE=false (watch-only after measurement); we enable step-aside at identical thresholds: struggling -> PowerTier.FLAT, press springs -> 120ms tween, RecordingPulse/PulsingDot static.
- Verified Pixel 9: governor arms at launch ("watching frames" logcat), 8 scroll-stress cycles on Settings produce no false trip and pill stays liquid. Judge + tier unit-tested (49 pass). FLAT render path itself was already Pixel-verified via battery-saver CHEAP branch structure in 2.1.32 (same LiquidGlassSurface tier when-block).

## 2026-12-15 (later) — BLOO type scale ported (FNB Studio 2.1.35)

- blooTypography derivation ported: start from Typography() defaults, scale body/label/title steps (titleMedium x1.06, titleSmall x1.08, bodyLarge x1.06/Medium, bodyMedium x1.08/Medium, bodySmall x1.12/Medium, labelLarge x1.08/SemiBold, labelMedium+Small x1.1/Medium), headlines at 1.0 with BLOO weights, every style TextDirection.Content. Kept app display sizes/tnum (hero digits override size at runtime anyway). Static bundled fonts resolve Medium/SemiBold to nearest face — BLOO uses variable fonts for true intermediate weights.
- Verified Pixel 9 at 411dp (no overflow) and forced 274dp narrow via wm size (wraps gracefully, Theme icons-only from 2.1.24 still engages). TypographyTest asserts scale/weight/direction tokens (52 total pass).

## 2026-12-15 (later) — Glass dialog shells (FNB Studio 2.1.36)

- Ported BLOO GlassAlertDialog/DsDialogCard condensed: Dialog(usePlatformDefaultWidth=false) + LiquidGlassSurface(extraLarge, surfaceContainerHigh @ TabTint 0.97) with opaque Surface fallback; body Column animateContentSize (damping .9) heightIn 90% screen, weight(1f, fill=false) verticalScroll + drawWithContent thin scrollbar (thumb alpha .5), buttons stacked full-width spaced 4dp. BLOO's app-wide dialog-layer host (DialogMotion) not ported — platform Dialog fallback is their own secondary path.
- Converted all six AlertDialog sites (update x2, delete log, Lab trigger/clear, shortcuts); confirm actions are MorphButtons. Verified Pixel 9: shortcuts + delete-confirm frosted over dimmed app/sheet.
- Audit kept: chart Canvas drag-select (domain), BrandMark (brand), IconBadge (custom chip both apps).

## 2026-12-15 (later) — Glass bottom-sheet shells (FNB Studio 2.1.37)

- BLOO has no ModalBottomSheet usage (custom pebble sheets), so this ports their GlassSurface-shell pattern onto M3 sheets: transparent container + LiquidGlassSurface content shell (top-rounded 28dp, tint @97%, rim+shadow), opaque Surface fallback. Drag-dismiss verified intact on Pixel 9 (swipe from handle dismisses to hero); Pair sheet and log-detail sheet both frosted over the dimmed app.

## 2026-12-15 (later) — Refresh-rate voting step 1 ported (FNB Studio 2.1.38)

- Completed the AdaptiveFrameRate port: step-1 voting in the same FrameMetrics listener (48-frame late ring, trip at 24, calm restore after 3s, vote reset on uninstall, >=75Hz gate, same-size mode filtering, highest rate >=89.5Hz and < full-1Hz). chooseStepDownHz pure + tested.
- Pixel 9 evidence: panel modes are 60/120 only (dumpsys display), so step-down correctly resolves null and no vote is cast under scroll stress; preferredRefreshRate stays unset. On 90Hz-capable panels the vote engages. GPU hint sessions (API35+) remain unported: invisible optimization with no UI evidence, gated in BLOO too.

## 2026-12-15 (later) — GPU hint sessions ported (FNB Studio 2.1.39)

- Completed the BLOO governor port: GpuWorkHints now lives in FrameGovernor.kt. API 35+ guard, lazy creation on first judged frame (RenderThread TID via /proc/self/task/*/comm, main TID via Process.myTid()), target = one current refresh period x1.0 (step-down rate while capped), per-frame WorkDuration report (intended-vsync start, total, GPU; CPU=total-GPU clamped >=1ns), reflective GPU_LOAD_UP nudge at most 2/sec when total>target and gpu*2>=target, close() in uninstall, applicationContext captured for the session (listener must not retain the Activity).
- Pixel 9 (API 37) evidence: logcat "GPU hints: session created (load-up hint not available)" ~0.2s after launch on the signed release; the reflective load-up hint is not exposed on this build (durations still report). Scroll stress: 1422 frames, 90th pct 11ms, no crash, liquid pill intact. Pure gpuHintDurations/shouldNudgeGpu unit-tested (57 total pass).

## 2026-12-15 (later) — Reduce-motion resolution + gating (FNB Studio 2.1.40)

- Ported BLOO resolveAccessibility (reduce-motion half): precedence system Remove animations (animator scale 0) > Battery Saver > user switch; overrides lock the Settings switch with an explanatory subtitle (BLOO heldBecause copy adapted). Resolved once at root, provided as LocalReduceMotion (static local beside LocalPowerTier in LiquidGlass.kt); system inputs refreshed on power-save broadcast, thermal listener, and ON_RESUME. Pure resolveReduceMotion/systemReduceMotionForScale in data layer + tests.
- Gates: PulsingDot + RecordingPulse static, RollingNumber plain text, fadeSlideEntrance immediate, expressivePressFraction + glass press-scale tweens, MorphButton morph/fill snap (1ms), GlassDialog animateContentSize snap, page AnimatedContent 1ms crossfade (captured plain Boolean for the non-composable transitionSpec).
- Pixel 9 verification method worth reusing: rapid screencap bursts + PIL crop diff of the status dot (baseline brightness oscillates 75.5-82.0; reduced = constant, zero diff). System-hold verified with animator_duration_scale 0 (switch locked on, pref still false); manual switch verified frozen at full brightness with pref persistence; phone settings restored after.

## 2026-12-15 (later) — Stat tile wash + Cookie4 badge audit (FNB Studio 2.1.41)

- BLOO StatTiles are translucent washes (surfaceContainerHighest @ Wash 0.36; errorContainer @ Panel 0.5 for alerts) clipped at InnerCorner, value over label. Ported to MetricTile: wash @0.36 over cheap-blur glass when glass on, opaque fallback when off (our tile additionally carries icon/unit/footnote, kept). Verified Pixel 9 demo grid: readable, subtly darker than opaque over the dark backdrop.
- BLOO IconBadge uses MaterialShapes.Cookie4Sided as the one badge squircle; ours was Cookie7Sided. Switched IconBadge only (other Cookie7 decorative spots untouched). BrandMark (Sunny + bolt) kept as brand asset — BLOO's logo is likewise a custom mark.

## 2026-12-15 (later) — DialogLayer host ported (FNB Studio 2.1.42)

- Ported BLOO DialogMotion onto GlassAlertDialog: DialogEntry/DialogHost/LocalDialogHost + DialogLayer drawn last at the root; GlassAlertDialog registers an entry (SideEffect keeps content/onDismiss live, DisposableEffect marks leaving) when a host is provided, platform Dialog fallback otherwise. PopMotion ported condensed (floatingSpring 0.6/200 enter+lift, gentle 0.9 exit, popGraphics rise-from-below + scale .94 + alpha gain 4 read in layer block); reduced motion snaps via LocalReduceMotion. Scrim 0.34*progress, top-entry BackHandler, keyboard focus (physical keyboard only), traversal group, leaving touch-swallow, DialogVeil 0.86 tint in layer.
- Pixel 9 verified: shortcuts enter/settled, Done + side-scrim dismiss, delete-confirm Back-dismiss closes dialog and stays on Logs (layer BackHandler correctly beats the root tab BackHandler). Note: taps during a sheet scroll fling can be consumed by the fling — wait for settle before tapping sheet buttons in adb tests.

## 2026-12-15 (later) — Glass pop-toast layer (FNB Studio 2.1.43)

- Ported BLOO ToastModel/ToastViews/Toasts condensed: ToastState (expiry clocks, stale sweep, pauseClocks with pause-owed adjustment, trim to 3 live sending oldest out) + ToastHost/ToastSlot/ToastCard (CircleShape glass pill tint surface@0.16, kind IconBadge, polite live region, dismiss button, horizontal swipe fling, pop enter overshoot + drop-off exit, reduced-motion snaps). Messages carry ToastKind from the repository (data layer); MainActivity SnackbarHost/SnackbarHostState removed entirely.
- Deliberately skipped vs BLOO: folded pile + fan-out gestures, search-anchor beside/above placement, copy button, press-hold clock pause. Single column stack max-width 420dp above the floating bar suffices here.
- Pixel 9 verified: seeded last_address prefs (debug build) -> Settings Forget fires "Saved meter forgotten" glass toast above the bar, prefs cleared, auto-dismiss after kind duration. Note: release builds are not debuggable, so run-as seeding only works on debug installs.

## 2026-12-15 (later) — GlassCardShell + Lab press-growth selectors (FNB Studio 2.1.44)

- Added GlassCardShell to LiquidGlass.kt (container colour @50% tint over HazeInput.Backdrop via LiquidGlassSurface, opaque Surface fallback; power-tier and reduce-motion behavior inherited). Converted opaque content cards to it: Settings DeviceCard + SettingsCards (title now heading() semantics like BLOO SettingsCardShell), Lab active-trigger/target-voltage/groups/battery cards. Warning and code/frame-preview surfaces deliberately stay opaque (legibility of alerts and mono dumps beats glass there).
- Lab selectors now ride PressGrowthGroup like the rest: protocol ButtonGroup -> toggleItem with icons (wraps balanced 2x2 on phone width), voltage preset FilterChips -> toggleItem weight 1, energy-group horizontal-scroll chip row -> wrapping toggle grid (all groups visible, Wh labels kept). Verified Pixel 9 demo end-to-end (press-hold preset shows growth, selection updates the trigger button label).
- Conversion pattern that worked repeatedly: brace-match the Surface block, extract inner lines into a @Composable content lambda, branch glass/opaque around it — no layout changes inside.

## 2026-12-15 (later) — Collapsible settings cards (FNB Studio 2.1.45)

- Ported PebbleShell's toggle behavior condensed onto our GlassCardShell SettingsCards: header Row clickable (Role.Button + Expand/Collapse label, Expanded/Collapsed stateDescription, heading() title), chevron rotation animated (0 collapsed / 180 expanded), body AnimatedVisibility expandVertically+fadeIn / shrinkVertically+fadeOut. Specs: FiniteAnimationSpec<Float> for fade/chevron and FiniteAnimationSpec<IntSize> for size — expandVertically rejects plain AnimationSpec<Int>. Reduced motion snaps (tween 1).
- Persistence: AppSettings.collapsedCards Set<String> via getStringSet/putStringSet (BLOO stores per-section CSV in DataStore; same read-modify-write shape). Pure Set.toggled() helper + tests.
- Deliberately skipped: BLOO's collapsed pill-corner morph (radius = headerRowHeight/2 vs expanded square) — with a uniform 24dp corner token the morph reads as noise; hero-only features (photo background, title growth, headerContent) not applicable.
- Pixel 9 verified: Alerts header tap collapses to pill (Help card moves up), survives force-stop/relaunch, re-expand clears the persisted set (verified in shared_prefs XML).

## 2026-12-15 (later) — Collapsed-corner morph (FNB Studio 2.1.46)

- Completed the PebbleShell port: Animatable<Dp> corner (Dp.VectorConverter lives in androidx.compose.animation.core — import VectorConverter, not ui.unit) animated between expanded card corner (24dp) and collapsedCorner = measured header height/2 (onSizeChanged outermost on the header Row so padding is included). Read at draw time via AnimatedCornerShape (State<Dp>-backed Shape, one-entry cache) passed as GlassCardShell shape — zero recomposition during the spring.
- Spec logic ported: mode-flip detection (lastMode array) — measurement-only target changes snapTo, user flips animateTo; expand spring damping 0.6 (BLOO BounceDamping), collapse 0.95 (PebbleCloseDamping), both StiffnessLow; reduced-motion/FLAT snap via tween(1).
- Pixel 9 verified: collapsed Alerts shows pill ends beside expanded Appearance square corners; re-expand restores. Note our header (~50dp) makes collapsed radius ~25dp vs BLOO's taller header — subtle by design, end-state pill look still reads.

## 2026-12-15 (later) — Toast pile fan-out, copy, hold-pause (FNB Studio 2.1.47)

- Completed the BLOO toast port: folded pile (slot index from newest, restingIndex freeze for leaving toasts, stackY = -depth*peek + (-slot*step + depth*peek)*e, shrink 1-0.05*depth*(1-e), alpha fade past depth 2), tap-to-fan + vertical-drag fan/fold (36dp), 7s auto-fold, clocks paused while fanned/held/backgrounded. Copy button via system ClipboardManager with 1.4s check swap (MotionCopiedShown). Hold observer is Initial-pass awaitEachGesture on the slot (never consumes).
- Bug found by Pixel test: first condensed port's slot clock lacked BLOO's `paused` key, so the delay ran straight through holds and toasts expired under the finger. Fixed: LaunchedEffect(id, expireAt, hardExpireAt, paused) { if(paused) return; delay(...) }.
- Pixel 9 verified end-to-end with rapid demo log-save bursts: folded peek, tap fan-out (both pills full slots), copy check, 6s hold past the 4.1s duration still visible, expiry after release, auto-fold + post-resume expiry. Adb lesson: chain burst+fan+copy in ONE shell call — per-call latency (~1-2s) eats the 4s toast lifetime and taps land on whatever is under the pill.

## 2026-12-15 (later) — Alert stat tile (FNB Studio 2.1.48)

- BLOO StatTiles alert = errorContainer @ Panel 0.5 background + error-coloured value. Ported onto our MetricTile as an `alert` param (glass: errorContainer@0.5 over cheap blur; opaque: errorContainer; value text error colour, label/icon/unit unchanged). Temperature tile drives it from the accumulator's own on-threshold (tempC > alertHighTempC; hysteresis release stays in the accumulator).
- Pixel 9 verified with demo: normal at 55C default; seeded alert_high_t=25C (slider min is 35C, so seed via prefs on debug builds) turns the 30.3C tile alert-red and fires the ERROR toast. isTempAlert pure + tested.
- Audit notes (deliberate non-ports): BLOO app-wide ripple removal (LocalRippleConfiguration=null) — skipped, our MorphButton/press-growth language coexists with M3 ripple and rows need their press feedback; toast search-anchor placement — skipped, our floating bar is always docked bottom/right and toasts already clear it by bottom padding.

## 2026-12-15 (later) — Toast clearance around the floating bar (FNB Studio 2.1.49)

- Ported BLOO toastClearance verbatim (dock by center fraction <0.34/>0.66, beside inset when remaining width >= minToastWidth 220dp, else lift = contentBottom - barTop + gap against max(ime,nav)+edge). Applied to our floating bar instead of BLOO's search pill: bar rect measured via onGloballyPositioned+boundsInWindow on both compact (bottom-center wrapper) and expanded (vertical pill) bars; host computes clearance only while toasts are live and animates start/end insets + lift on the floating spring (tween-snap under reduce-motion/FLAT). Slots take the insets as padding and lift as translation — applied to all slots (BLOO insets only the newest beside a docked search; ours is a column stack so uniform insets read better).
- Static 108dp/24dp bottom padding removed from MainActivity; host now owns nav/ime union insets + 16dp edge like BLOO.
- Pixel 9 verified: compact lift above bar; rotate mid-toast -> slides beside vertical pill with end inset. Pure clearance tests cover null/center/right-fit/right-too-wide/left.

## 2026-12-15 (later) — Chevron-press corner squaring (FNB Studio 2.1.50)

- Completed the PebbleShell corner port: header row owns a MutableInteractionSource; corner target = expanded||pressed ? CardCorner : collapsedCorner (pure cardCornerTargetDp), and the corner mode includes pressed so hold/release animate with the expand/collapse specs. BLOO presses only its chevron button; ours presses the whole header (the chevron is inside it) — same visible contract.
- Honest sizing: our header row is ~50dp, so pill (25dp) vs square (24dp) differs by ~1dp — the morph is real but subtle in stills; the mechanism (draw-time AnimatedCornerShape + Animatable) is BLOO's exactly. Verified on Pixel 9: hold keeps body collapsed with squared corners, release expands.
- Remaining deliberate non-ports (audited this round): BLOO app-wide ripple removal (LocalRippleConfiguration=null) — skipped, M3 ripple coexists with our morph/press-growth language and rows rely on it; BLOO tilt/parallax — skipped (motion sensitivity, no meter value); toast newest-only beside-inset refinement — all slots share the inset instead (column stack reads better); inert-frost during pager swipes — no pager here (tab transitions are short fades).

## 2026-12-15 (later) — Newest-only toast beside inset (FNB Studio 2.1.51)

- Refined clearance to BLOO's rule: slot 0 (newest) keeps the full beside inset; older slots get inset*(1-expandFrac) — full while folded (peek pile shares the beside width), zero when fanned (full width). Pure toastSlotInsetPx + tests.
- Pixel 9 landscape verified: folded pile shares inset clear of the vertical pill; fanned older pill widens past the newest pill's right edge while the newest stays inset. Adb lesson: landscape FAB segment center is ~(2295,685) on Pixel 9 (the pill segment below the keyboard button) — taps 100px high hit the keyboard button instead.

## 2026-12-15 (later) — Inert-frost glass freeze (FNB Studio 2.1.52)

- Ported BLOO InertFrost condensed: LocalGlassFrozen (static local) provided true for ~450ms around each tab change (LaunchedEffect(selectedTab) in MainActivity, logcat-verified cycles); LiquidGlassSurface and cheapGlassEffect resolve effectiveTier(tier, frozen) so frozen draws veil+rim only with zero backdrop passes in both paths; pure helper tested.
- Audit of the other recorded omissions: app-wide ripple removal (LocalRippleConfiguration=null) stays skipped — many plain IconButtons here rely on ripple as their only press feedback, and MorphButton/press-growth already carry the expressive press language; tilt/parallax stays skipped (sensor cost, motion sensitivity, no meter-reading value); toast newest-only inset and search-anchor clearance are now done (2.1.49/2.1.51).
- Pixel 9 verified: freeze/unfreeze logcat pairs per switch, mid-crossfade frame captured (outgoing+incoming ghosting), settled glass identical, rapid switching clean in gfxinfo.

## 2026-12-15 (later) — MorphIconButton + announcesChanges (FNB Studio 2.1.53)

- Ported BLOO MorphIconButton as a wrapper over our MorphButton (transparent container, 0 padding, 48dp min, merged contentDescription required). Migrated: vertical-bar KB/BT utilities, toast copy/dismiss, log-card export/delete, Lab QC3 steppers, device-sheet search clear. Destination buttons deliberately kept custom (animated selected bg + selected semantics + badge don't fit the generic wrapper).
- Ported announcesChanges() (polite liveRegion) onto the StatusPill phase label only — the 4Hz rate readout stays outside the live region so TalkBack announces phase changes without spam. Caveat: inside the pill's merged clickable semantics the leaf live-region may or may not announce depending on TalkBack's merge handling; worst case it is inert, never harmful.
- Pixel 9 verified: KB MorphIconButton long-press shows tooltip, tap opens shortcuts dialog; toast copy/dismiss render and work. Note: long-press-then-release does not fire click inside TooltipBox (pre-existing TooltipBox behavior, same with plain IconButton).

## 2026-12-15 (later) — MorphButton border sweep + sheet-window dialog fallback (FNB Studio 2.1.54)

- MorphButton ported BLOO's border param (BorderStroke drawn in MorphChrome between fill and ripple). Swept every remaining OutlinedButton/TextButton/IconButton onto MorphButton/MorphIconButton (transparent container for text-style, outlineVariant border for outlined-style, error content for deletes); chart metric FilterChips -> wrapping PressGrowthGroup. Destination buttons remain custom (selected semantics/bg/badge).
- Real bug found by Pixel verification: DialogLayer entries render in the ACTIVITY window, but M3 ModalBottomSheet is its own platform Dialog window ABOVE it — so the delete-confirm opened from the log-detail sheet existed invisibly underneath (since the 2.1.42 layer port; earlier platform-dialog era masked it). Fix: DialogHost.sheetWindowsOpen counter (sheets ++/-- via DisposableEffect); GlassAlertDialog uses the layer only when the count is zero, else the platform Dialog fallback which stacks above sheets. BLOO never hits this because its sheets are in-window pebbles.
- Pixel 9 verified: chart metric wrap + press-hold, delete-confirm appears over the sheet immediately, shortcuts layer dialog regression-free, Export MorphButton in sheet still fires the SAF picker.

## 2026-12-15 (later) — App-wide ripple removal (FNB Studio 2.1.55)

- Ported BLOO's LocalRippleConfiguration=null at the root (note: it is androidx.compose.material3.LocalRippleConfiguration, not foundation's — the foundation-qualified name does not resolve). Prerequisite audit found every clickable already had non-ripple feedback except DestinationButton, which gained an interaction-source press scale (0.88, snap under reduced motion) on its selected circle.
- Tradeoff recorded: clickable focus indications are suppressed along with ripples (focus still moves); BLOO accepts the same. Explicit ripple() calls (MorphChrome, glass surfaces, FAB segment) also go quiet under the null config — their morph/scale feedback carries the press.
- Pixel 9 verified: Pair morph on hold without wash, destination tooltip+scale on long-press, quick tap still navigates. Remaining deliberate omission from this audit family: tilt/parallax (sensor cost + motion sensitivity, no meter-reading value).

## 2026-12-15 (later) — Tilt rim sheen (FNB Studio 2.1.56)

- Audited BLOO tilt consumers before porting: grep for LocalTilt.current / tilt.x / holdX outside Tilt.kt found exactly one live consumer, GlassChrome.liquidRim's sheen. AppBackdrop no longer drifts with tilt (its header comment is stale). Ported only sensor/filter + rim sheen; backdrop parallax deliberately NOT ported (dead in current BLOO).
- Tilt.kt condensed port: TiltState (x/y/holdX/holdY snapshot floats, plain @Volatile paused), LocalTilt (null default), pure TiltFilter (seeded; fast 0.08 / slow 0.01; lean diff*0.012 clamped +-0.06; hold diff/3 clamped +-1), rememberTilt (NORMAL rate while STARTED via lifecycle observer, 100ms publish gate, TiltStep 0.004/HoldStep 0.01 write thresholds, ease 0.12; inactive -> zero + no listener). sheenCentre (0.5 + (holdX*0.8+holdY*0.35)*0.65 clamped +-0.15 reach), sheenStrength (0.55 base), glintStrength (hypot/TiltMax).
- LiquidGlassSurface: tiltRimSheen modifier draws BLOO's glow/core outline strokes (peaks 0.40/0.85, half-widths 0.40/0.13, slant 0.45, line 1.25dp x3/x1.5) inside drawWithCache reading tilt state; light = White dark / scheme.primary light at 0.8 soften. Gated: effectiveTier == LIQUID (frozen -> flat) && !LocalReduceMotion; root provides LocalTilt only under the same condition. Existing 1dp rim border kept underneath, so rest appearance is unchanged apart from the soft sheen band.
- Deliberate omissions: BLOO idle-touch gate (pressing pauses tilt) — live meter screen, listener is NORMAL-rate and started-only; backdrop parallax — dead upstream.
- Verification honesty: Pixel 9 renders rim/hero unchanged at rest, no crash under scroll stress (1781 frames). Physical tilt/sheeen motion CANNOT be driven via adb on a real device (emulator `emu sensor` only; emulator here dies under Haze shader ANR), so motion is unit-test verified (filter seed/sign/clamp + sheen math, 95 pass), not on-device proven. State this in release notes.

## 2026-12-15 (later) — Armed delete two-tap confirms (FNB Studio 2.1.57)

- Audited BLOO inventory for the next gap; chose ArmedDeleteButton (35-line component + rememberConfirmArm in SharedUi) over AnimatedSlider (331 lines, hard to verify) and KeyboardFocus (most controls already native buttons). Ported: ConfirmArm/rememberConfirmArm (LaunchedEffect 4s auto-disarm), pure confirmGateAction, ArmedDeleteButton over MorphIconButton with new danger emphasis (errorContainer/onErrorContainer filled), wide-button variant via rememberConfirmArm directly.
- Migrated: LogCard delete icon, LogDetailPane + LogDetailSheet wide Delete (text armed state), Settings Clear log. Removed the pendingDelete GlassAlertDialog entirely (deleteSession helper clears detail/selected then deletes). Kept Lab clear-group confirm dialog: it explains a destructive reset, not a removable thing.
- Pixel lessons: (1) armed label must fit half-width button at BLOO type scale - "Tap again to delete" wrapped/clipped, "Confirm delete" clipped last letter, "Confirm" fits; (2) arm window 4s vs adb call latency - chain arm+confirm taps in ONE shell call or the arm expires between calls (also observed expiry working correctly across an owner hijack: log intact).
- Pixel 9 verified: card icon arms deny-red, log intact; second tap deletes; wide button arms "Confirm", second tap deletes and closes sheet.

## 2026-12-15 (later) — Keyboard focus rings (FNB Studio 2.1.58)

- Audited AnimatedSlider (331-line custom Canvas slider: rubber-band edges via EdgeBounce, settle spring/snap, step ticks, focus/key handling) vs KeyboardFocus (42 lines). Chose KeyboardFocus: pre-fix Pixel test showed Tab traversal produced ZERO pixel change (focus invisible after ripple removal) - a real a11y hole. AnimatedSlider deferred: replacing M3 Slider (a11y/keyboard semantics free) on set-once threshold sliders risks regressions for tactile feel only; revisit if sliders become live-dragged controls.
- Ported the ring half of keyboardActivate: shared Modifier.focusRing(focused, shape, enabled, color=primary) + pure focusRingVisible in LiquidGlass.kt; each site collects focus from its EXISTING interaction source (no stacked focusable/double Tab stops; Enter/Space activation stays native in clickable/toggleable). Sites: SettingsCard header (headerInteraction), SettingSwitchRow (new explicit source for toggleable), PressGrowthGroup.toggleItem (covers Theme/Font/TempUnit/Lab protocol+presets+groups/chart metrics centrally), DestinationButton circle, LiquidGlassSurface clickable.
- Pixel 9 Tab-traversal verified: ring on Appearance header -> Dark toggle -> Liquid glass switch row -> (45-tab chain, offline diff) Lab + Settings destination circles with tooltips. Enter on focused switch row toggled Liquid glass off (activation proof); Space after that did not re-toggle in one adb attempt (focus had moved) - Enter proof stands. focusRingVisible unit-tested (97 pass).

## 2026-12-15 (later) — AnimatedSlider condensed port (FNB Studio 2.1.59)

- Ported BLOO AnimatedSlider + EdgeBounce.rubberBand + TapOrDrag.awaitTapOrHorizontalDrag condensed into one file (~380 lines): Canvas dotted track (every-kth decimation, swell near thumb), fill-tail gradient (0.82), glow (0.38) + thumb narrowing on press, rubber-band visual past ends (fraction 0.07 of span; reported value clamped), settleTo (onValueChange then onSettle, cancel-in-flight, settling guard set synchronously), outside-change bounce, snap under LocalReduceMotion, keyboard nudge (arrows step, PageUp/Down tenth, Home/End), focus ring border, progressSemantics(value) + setProgress through settleTo. Dropped vs BLOO: fillFrom two-sided fill, inactiveBrush overlay, dot color params (theme defaults).
- Site migration gotchas: steps must equal intervals-1 to match existing quantizations or thumb settles off-grid (battery voltage was steps=18 in M3 usage - off-by-one vs its 0.1 rounding; corrected to 19). Commit-on-finish sites move to onSettle (fires on drag-end, tap, keyboard, setProgress - all should commit). Step-tick haptic wired on battery sliders behind settings.haptics.
- Pixel 9 verified with motionevent DOWN/MOVE/UP drag of the battery voltage thumb past the right end: mid-drag thumb column x974-985 (past track end, glow visible, badge clamped 5.0V, capacity live), settled x935-950 after release, battery_voltage pref = 5.0 proving onSettle commit ordering. Alert sliders render dotted at correct fractions. snapToStep/rubberBand unit-tested (104 pass).

## 2026-12-15 (later) — Page cascade pop-in (FNB Studio 2.1.60)

- Audited PullRefreshDisc/PullRefreshState, Cascade/StaggeredRevealColumn, RevealText. PullRefresh skipped: every screen is local prefs or a live stream - refreshing would be a fake action. RevealText overlaps existing RollingNumber (digits) + fadeSlideEntrance (blocks). Cascade is the applicable one: BLOO drives it from pebble open progress; ours has no per-surface open progress, so the page-transition Animatable drives it instead (opening branch only; closing reverse-cascade dropped - page fadeOut covers exits).
- Ported Cascade condensed: claim()/reset()/count, LocalCascade, cascadeItem() graphicsLayer applyCascade (window raw from reached*0.6+0.08 over 0.25, smoothstep vis, overshoot scale 0.82+0.18*t from c3 cubic, origin left-center, ModulateAlpha). Root-scoped cascade needs reset() per open (BLOO resets by construction per pebble). Provider null under reduced-motion/FLAT.
- Applied: Meter hero/logging/metrics/chart (all 3 layout variants, replacing fadeSlideEntrance), Lab 4 GlassCardShells, Settings DeviceCard + SettingsCards. Logs list kept on fadeSlideEntrance (lazy/scroll composition makes claiming unstable there; existing stagger already fits).
- Pixel 9 verified: tab-switch mid-cascade capture shows cards at successive alpha/scale stages (active-trigger dimmed, target-voltage darker, frame-preview ghost at bottom edge), settled fully opaque. cascadeOvershoot/smoothstep/window unit-tested (107 pass).

## 2026-12-15 (later) — RevealText line-reveal entrances (FNB Studio 2.1.61)

- Ported BLOO RevealText condensed (dropped: classic-serif heading distortion path, rolling-number inline content, most Text params): line-band clipPath reveal from onTextLayout (lines*110ms clamped 160-900, LinearEasing), single-line revealDone skip, >320 chars settled, change fade 180ms via graphicsLayer alpha Animatable, Path reused per composition.
- Bug caught on Pixel: first version gated on effectiveTier(tier, frozen)==LIQUID - the inert-frost freeze is true for ~450ms around every tab switch, exactly when entering text first composes, so every reveal took the settled path. Fix: gate on raw tier (LIQUID) && !reduceMotion like BLOO's lean check. Lesson: transition-scoped gates must not leak into non-glass features.
- Verification honesty: screencap bursts cannot catch a 330ms reveal over adb (PNG encode latency > window; burst frames all showed settled text). Evidence is instrumented debug logcat instead: layout lines=3 -> "reveal launch dur=330" -> clip draws p=0.25..0.63 shown=1/3..2/3. Instrumentation removed before release; settled screenshots identical to before.
- Applied: StudioTopBar title/subtitle, AlertBanner title+body, EmptyState title+message. Tickers excluded (change fade would flicker at 4Hz).

## 2026-12-15 (later) — One glass profile, identical bar both modes (FNB Studio 2.1.62)

- Owner direction: too many glass settings, bar looked frosted, split button should be glass not expressive fills. Removed glassClarity/ultraGlass/manualPowerLean end-to-end (AppSettings, SettingsStore keys, SettingsScreen controls, LocalGlassSettings provider/class, tierFor manualLean param). Fixed profile = BLOO normal constants (clarity 0.8: backing 0.18, blur 4.8dp, displacement 18, edge 16, specular 0.7, chromatic 0.4) via pure glassProfile() pinned by test.
- Bar unification: deleted Horizontal/VerticalFloatingToolbar glass-off branches + VibrantAnimatedFab entirely. Both modes always render the LiquidGlassSurface pill; glass-off passes null hazeState (veil+rim+sheen, zero backdrop passes) - identical assembly, only sampling differs. PillEndFab: primaryContainer 35% fill -> onSurface 12% glass segment, themed rim. Destination selected: secondaryContainer -> onSurface 14% glass disc.
- Frosted look sources removed: pair hero primaryContainer@45% -> veil tint + onSurface content; GlassCardShell tint 0.5 -> 0.25; split buttons: Pair hero segments translucent onSurface@14% fills (transparent-only was invisible - caught on Pixel, needs a visible segment fill inside an already-glass hero), Lab trigger segments transparent over a glass pill surface behind the layout.
- Pixel 9 verified: hero near-clear, split segments visible, Appearance shows only master switch, glass-off pref=false with identical pill bar (sharp content behind), Lab trigger single glass pill. 111 tests pass.

## 2026-12-15 (later) — Side-bar gutter in large views (FNB Studio 2.1.63)

- Owner: "The FAB is also overlapping things on the side in a large view. It should not do that, only on phone." In medium/expanded the root deliberately ran content full-bleed behind the vertical pill (2.1.17 owner direction, since superseded for large views). Fix: reserve a fixed end gutter in the large branch only - page content wrapped in Box(padding end = 96dp) (68dp pill + 16dp margin + 12dp gap); bar position unchanged (toast clearance rect unaffected). Compact keeps full-bleed overlap with trailing scroll padding.
- Removed the Pair hero's 92dp wide-mode endInset (2.1.22 workaround for the same overlap) - root gutter supersedes it; double-insetting would have pushed hero buttons ~188dp from the edge.
- Pixel 9 landscape verified: hero card, metric tiles, Lab energy card all end clear of the side pill. Portrait compact unchanged.

## 2026-12-15 (later) — Live Updates readout (FNB Studio 2.1.64)

- Added Android Live Activity support: LiveMeterService (specialUse FGS, manifest subtype property) posts promoted ongoing notification while STREAMING phase: title = watts, BigText body = V/A/temp/Wh/Recording/alerts, ProgressStyle segment 10000 scaled to alertHighPowerW with limit point, bolt start/end icons, content intent to MainActivity, updates throttled 1/sec from MainActivity effects, POST_NOTIFICATIONS requested at first stream start, Live activity settings switch (default on). Pure liveTitle/liveBody/liveProgress tested.
- Pixel 9 (API 37) evidence: dumpsys notification shows record with template ProgressStyle, title 5.41 W, body updating, progress 832 (=5.41/65*10000), requestPromotedOngoing=true; shade renders it (first in Silent at LOW importance - fixed to DEFAULT with delete+recreate upgrade since createNotificationChannel will not raise importance and updateNotificationChannel does not exist in the API 37 stubs).
- Honest limit: the status-bar chip itself was NOT observed in home/lockscreen screenshots on this build (owner locked the phone mid-test; SystemUI promotion is ranked/eligible-based). The posted record proves the promotion request; do not claim chip rendering proven. Also: foreground-service specialUse type needs the PROPERTY_SPECIAL_USE_FGS_SUBTYPE manifest property on API 34+.

## 2026-12-15 (later) — Calmer live readout (FNB Studio 2.1.65)

- Owner: "The live power change is way too fast and too often at the real thing." Raw frames arrive at stream rate; posting them (even throttled to 1s) makes the chip/shade flicker with jitter. Fix stack: refresh throttle 3s; EMA smoothing (alpha 0.4) on watts/volts/amps with state reset on stream stop; deadband = skip notify when the rounded display snapshot equals the last posted one; coarser precision (title %.1f, Wh %.2f) so more frames compare equal.
- Verification honesty: on-device cadence sampling blocked this session - Pixel locked (fingerprint keyguard; wm dismiss-keyguard and shade-collapse over adb both failed against owner-active SystemUI). Evidence is unit tests (emaStep incl. steady-jitter convergence) + construction; 2.1.64's posted-record proof stands. Re-sample cadence when the phone is next idle/unlocked.

## 2026-12-15 (later) — Cleanup release + GitHub README (FNB Studio 2.1.66)

- Owner: "Clean up the app and the aesthetics and just make everything work well and push to GitHub." Audit found: no compiler warnings, but 60+ unused imports across 12 files from the migration-heavy sessions (script-audited with delegate-import exemption, removed, full build verifies). VM 117 disk was 100% full from Gradle caches (27G) which broke builds outright ("No space left" writing daemon registry); pruned ~17G regenerable cache. First post-prune release failed in R8/lint on stale transform metadata (missing haze transform jars) - partial cache-dir deletion leaves dangling metadata; deleting the whole version cache dir fixed it.
- GitHub FNB-Studio repo contained only a 182-byte README stub + releases; replaced with a proper sanitized public README (install/features/supported meters, no local paths or secrets) via contents API.
- Published v2.1.66 cleanup release; 115 tests pass.

## 2026-12-15 (later) — Live readout cadence sampled on emulator (post-2.1.65)

- Pixel stayed behind its secure keyguard (display asleep, dismiss-keyguard ineffective), so the deferred cadence sample ran on the VM Bloo17 emulator (unlocked, demo meter, debug build): dumpsys notification sampled every 2s showed sample2==sample3 identical (same title/progress/when - deadband held), then updates at +3025ms and +3002ms (3s throttle), titles 4.1 -> 4.6 -> 4.8 W showing EMA smoothing climbing toward the demo's ~5.2W raw. Cadence/deadband/smoothing verified numerically; Pixel re-sample still pending an unlocked moment.
- Status-bar promoted chip pill still not observed (emulator shows only the plain bolt status icon added vs pre-stream; AOSP emulator SystemUI may not render Pixel-style chips). Shade card + record remain the proven surfaces.

## 2026-12-15 (later) — Cascade closing branch (FNB Studio 2.1.67)

- Completed BLOO Cascade with the closing branch: Cascade gains a snapshot `closing` flag (setClosing) read in draw phase; applyCascade branches: closing uses cascadeClosingRaw (start=(1-reached)*CascadeExitCoverage 0.5 + delay 0.08, progress clock inverted) with gone=smoothstep(raw) driving vis=1-gone and scaleT=1-gone (no overshoot on exit).
- Driver restructure (the interesting part): one root cascade cannot serve entering+exiting pages simultaneously (both compose during AnimatedContent exit, and reset() at switch would corrupt the exiting page's indices). Now per-tab cascades/Animatables in remembered maps, provided per-page inside AnimatedContent content; tab-change effect flips the exiting tab's cascade to closing and animates it 1->0 over 260ms concurrently with the entering snap-to-0 -> 500ms open. Page exit transition retimed 140ms -> 260ms to match so pop-out is visible under the fade.
- Verification honesty: closing math unit-tested (bottom-first ordering: at progress 0.5 bottom item gone, top untouched). Visual capture blocked: Pixel behind secure keyguard (dismiss-keyguard ineffective), FoldTest emulator half-booted (package/activity services missing). Opening cascade unchanged from Pixel-proven 2.1.60. Re-capture tab-switch mid-exit when a device is unlocked.

## 2026-12-15 (later) — Trigger fixes + identity-pulled protocols (FNB Studio 2.1.68)

- Owner (real meter): orange FAB/log button clipped by circle; trigger list incomplete, should pull automatically; trigger send does nothing. Investigation: wire encoding byte-exact vs stock (decompiled getSelected(): QC2=0,QC3=1,FCP=2,AFC=3; CmdUtli framing identical; our ProtocolTest pins all four example frames). Remaining suspects addressed: (1) default voltageMv was 5000 - triggering QC2 at 5V renegotiates to the already-present 5V so it looks dead; default now 9000. (2) BLE write queue serialized on onCharacteristicWrite with no timeout - a missed callback (NO_RESPONSE stacks) stalls all later writes incl. triggers; added generation-guarded 2.5s watchdog. (3) Silent acceptance: state refresh after ACK now toasts ERROR when state stays None.
- Auto-pull: no BLE capability query exists (0x81-0x8A fully accounted in evidence); identity (0x03 modelId) -> catalog is the automatic source. FNB58 deviceTriggerProtocols = manual menu (10); extended entries (SCP/PD/VOOC/SVOOC1/2) carry code=-1, bleVerified=false - state-name order (SCP before AFC) conflicts with stock wire order (AFC=3), so extension ids are genuinely ambiguous; deliberately not guessed. Lab lists them, disables Trigger with explanatory note. PC tool (PyInstaller exe on FLUFFY) protocol enum not extractable without heavy tooling - future path to verified ids.
- Clipping fixes: RecordingPulse 40dp@1.45x -> 32dp@1.2x (halo stays inside the 68dp pill end-cap); Logs badge offset (-3dp,+3dp) onto its destination circle.
- Verification honesty: Pixel behind secure keyguard all session - visual re-check (badge/pulse/Lab list) pending unlock; trigger-on-real-meter retest is the owner's one-tap check (wire log will show TX 0x86 + RX state).

## 2026-12-15 (later) — Visual verification blocked on device access (post-2.1.68)

- Attempted recapture (badge/pulse, Lab protocol list, trigger wire log): Pixel behind secure fingerprint keyguard (display asleep/dim, wm dismiss-keyguard ineffective over adb - needs the owner's finger). Bloo17 emulator: app hangs blank at launch (known swiftshader/Haze fragility) and focus gets taken by GlassWidgets; FoldTest emulator half-booted (package/activity services missing). All visual checks remain pending an unlocked Pixel.
- PC tool protocol extraction attempt: UsbMeter.exe (V0.0.7) is a native compiled Qt binary (not PyInstaller - no PYZ/PK markers; pyinstxtractor-ng: "Missing cookie"). Strings on the hub-side copy: SCP/QC3/QC2/FCP/AFC present, VOOC/SVOOC absent - the PC tool tops out at SCP. Enum wire ids would require native disassembly xref work (string-ref analysis), not feasible as a quick pass; extended BLE ids remain unverified and unshipped-by-design. FLUFFY python is 3.13 at AppData\Local\Programs\Python\Python313 (py -3 works via -c; --version rejected by this shim).
- To unblock: unlock the Pixel (any time it's idle), then recapture (1) recording bar (badge dot + pulse halo inside pill), (2) Lab protocol selector with demo FNB58 identity (extended entries + SCP note/disabled trigger), (3) demo trigger TX/RX in wire log. Real-meter 9V trigger retest is owner's hands regardless.

## 2026-12-15 (later) — Emulator verification of trigger/badge/pulse (FNB Studio 2.1.69)

- Pixel remained behind secure keyguard; Bloo17 emulator (already running read-write instance 5580; a second boot correctly refuses without -read-only) rendered the app after shader compile settled (~15-90s). Demo meter identity (model 58) drove the full verification: recording badge dot complete on Logs destination, pulse halo (32dp@1.2) fully inside the FAB end-cap circle, Lab protocol grid lists all 9 FNB58 menu protocols from identity, QC2@9V trigger round-trips TX AA 86 03 00 28 23 ED -> RX ACK 0x86 -> RX state AA 09 01 01 5C (QC 2.0) with Active Trigger card updating and readings renegotiating 5.03V -> 8.96V/3.30A; no false "did not accept" toast.
- Bug found by that capture: SCP selection showed a bogus frame preview (AA 86 03 FF...) from the code=-1 sentinel and QC2-default presets. Fixed: frame preview + presets gated on bleVerified (2.1.69). SCP re-capture confirms: note visible, trigger greyed, no preview/presets.

## 2026-12-15 (later) — Tilt/Cascade visual capture blocked by emulator FLAT tier (post-2.1.69)

- Pixel still behind secure keyguard (fingerprint prompt, display asleep; wm dismiss-keyguard/keyevents ineffective). Tried Bloo17 emulator for tilt-sheen + cascade-closing captures: injected acceleration (0:9.81:0 -> 6:7.8:0 via `adb emu sensor set`) produced no rim change (82px diff at gesture-bar edge only). Root cause verified: emulator specs (MemTotal 3.8GB < 5.5GB, 4 cores < 8) make isLowTierDevice=true -> PowerTier.FLAT -> tiltActive=false (LocalTilt null) and LocalCascade=null by design. Same gate would null the cascade-closing capture there too - not attempted (would prove nothing).
- Unblock path (needs owner): unlock Pixel once; then in one adb session: (1) demo stream + timed dumpsys cadence samples (expect <=1 post/3s, deadband holds), status-bar chip screenshot on home; (2) tab-switch in-device screencap burst for closing pop-out; (3) tilt sheen needs physical tilt while screenshots run (owner tilts phone on cue) or accelerometer injection is emulator-only - Pixel physical tilt is the honest path.

## 2026-12-15 (later) — Debug tier override; tilt sheen verified on emulator (FNB Studio 2.1.70)

- Added debug-only LIQUID tier override in readTier() (BuildConfig.DEBUG + "debug_force_liquid" pref): emulators are FLAT-tier by isLowTierDevice (3.8GB/4 cores), gating tilt+cascade off, so emulator visual verification was impossible. Seeding via adb root push of fnb58_settings.xml (run-as cp through nested shells kept failing; root push + restorecon worked) with liquid_glass=false keeps rendering off the Haze path while tier=LIQUID enables sheen/cascade gates.
- Tilt verification (Bloo17, display rotation locked first - injected accel otherwise rotates the emulator display and confounds diffs): level vs (9.81,0,0) injection pill diff = left rim 3355px/max234, top rim 2044px, right rim 0, interior 0. Band swept to left edge exactly per sheenCentre(holdX<0); face untouched. Level-vs-level control (pulse only) had zero rim-band change after recording stopped. Instrumentation (TiltDebug logs) removed before release.
- Cascade closing exercised on emulator: tab switch burst frames show outgoing slide/fade completing into settled Lab with no stuck state; bottom-first ordering not visually isolated (slide dominates burst frames) - numeric ordering stays unit-proven. Pixel captures still pending unlock.

## 2026-12-15 (later) — SCP/AFC wire ids from PC-tool disassembly (FNB Studio 2.1.71)

- Supersedes the "PC tool not extractable" note above: UsbMeter.exe V0.0.7 is native Qt/C++, and capstone disassembly on the hub recovered the protocol enum directly. Method that worked: PE section parse (imagebase 0x400000, .text raw 0x400) -> RIP-relative lea xref scan for protocol-name strings ("QC2.0", "HUAWEI SCP", ...) -> combo construction at 0x47f302-0x47f6e7 (order QC2/QC3/FCP/SCP/AFC) -> per-item blocks at 0x4c71f4-0x4c72ea each doing `mov edx,K` (QC3=1, FCP=2, SCP=3, AFC=4; QC2=0 implicit) before the addItem call. Lesson: for native binaries, string-xref + immediate-constant reads beat archive extraction every time; no PyInstaller cookie needed.
- Remap shipped: SCP code 3 (bleVerified), AFC code 3->4. Stock BLE app returns AFC=3 by radio position; on the shared firmware state enum (4=SCP, 5=AFC) that triggers SCP - stock bug or per-transport enum. BLE delivery of 3/4 on real firmware is arbitrated by the 0x09 state reply (expect SCP->4, AFC->5); owner retest pending. PD/VOOC/SVOOC have no ids anywhere (PC tool strings: zero VOOC/SVOOC) - still listed-disabled code=-1.
- Verified on Bloo17 demo end-to-end: SCP TX `AA 86 03 03 28 23 BD` -> ACK 0x86 -> state `AA 09 01 04 F9` (Active Trigger card Huawei SCP @8.96V); AFC TX `AA 86 03 04 28 23 2D` -> ACK -> state `AA 09 01 05 D8` (Samsung AFC @8.95V). Catalog default for other models now the verified five; FNB58 grid reordered to code order. 121 tests pass; v2.1.71 published (sha256 04bbbcbb...), installed on Pixel. REVERSE_ENGINEERING.md gained the addendum.

## 2026-12-15 (later) — DisplayedItems port: animated log-delete exit (FNB Studio 2.1.72)

- Audited BLOO uicommon (151 files) for the next emulator-verifiable gap; chose DisplayedItems (37 lines) over HeroMorphReadout (BLOO-car-specific), WiggleText (easter egg), AmbientActivity (tilt idle gate deliberately omitted for a live meter), SearchDock/ChoicePicker (larger). Ported condensed: pure mergeLeavingItems + rememberDisplayedItems (500ms hold, no hold under reduced motion) + Modifier.leavingFade (alpha + 0.96 scale, tween 480, latched). Logs single-pane and two-pane both consume it; fading rows inert.
- Deliberate deviation: BLOO's merge counts only survivors when slotting a leaving item, which scrambles order on rapid successive removals ([A,B,C]->[A] yields [B,C,A]); ours counts already-merged items too, keeping leaving items' relative order. Pinned by unit tests incl. multi-removal stability.
- Bug caught by emulator capture, not tests: unkeyed rows + positional latch meant the card after a deleted one inherited gone=true and stayed invisible all session (repo data intact - fresh composition showed both cards). Fix: key(session.id) around LogCard in both layouts. Re-verified: mid-fade frame ghosts the deleted card in place with the following card fully opaque; settled frame correct. 125 tests pass; v2.1.72 published (sha256 f05cf8c7...), installed on Pixel.
- Verification note for armed-delete adb sequences: arm expires in 4s, so arm+confirm taps must be issued in ONE in-device shell sequence (separate ssh round-trips re-arm instead of confirming).

## 2026-12-15 (later) — Session-once entrances (FNB Studio 2.1.73)

- Ported BLOO MotionExtras.entrance guard into fadeSlideEntrance (new optional entranceKey param): claimEntranceOnce over a process-session MutableSet (pure, 3 unit tests; 128 total pass). LogCards keyed log-<sessionId> in both layouts. pageTurn/pageOffsetFraction deliberately not ported (pager-only; Studio uses tab AnimatedContent).
- Emulator verification method worth reusing: first-entry burst capture caught the card at alpha 0 (positive control, region diff vs bg +7.4); same-timing capture after a Meter->Logs round trip showed the card fully opaque with region mean IDENTICAL to the settled baseline (187.2, diff -54.5) - no replay. Screencap bursts race input by ~one frame, so frame 1 often still shows the pre-tap screen; judge by frame 2+.
- Build infra note: first 2.1.73 release attempt lost the Gradle daemon mid-R8 (VM at 18G/23G used with 3 emulators up; daemon OOM-killed, stale 2.1.72 APK pulled by mistake - sha check caught it). Retry succeeded. Always sha-verify a pulled release APK against the previous release before publishing.

## 2026-12-15 (later) — Settings search, card level (FNB Studio 2.1.74)

- Condensed BLOO SettingsIndex to card level: docked M3 SearchBar (DeviceSheet InputField pattern) atop Settings; SETTINGS_SECTIONS catalog (9 sections, keywords) + settingsSectionMatches (token-AND substring, blank=all) pure in SettingsScreen.kt, 5 unit tests (133 pass). Cards gated by visible ids; while searching, collapsed forced false. Empty state + count line ("N section(s) match(es) “q”").
- Deliberately not ported: BLOO's per-row ToggleSpec catalog, title/keyword single-source-of-truth in SettingsCatalog, and search scoring - our settings rows are hand-composed per card; row-level search would mean restructuring every card into specs. Revisit only if settings grow past ~15 cards.
- Bugs only the emulator capture could catch: (1) brace patch inserted if-closings anchored on the next card's opener AFTER inserting the ifs, so closings landed inside the next if (empty ifs) and every card ended up gated by the PREVIOUS section (query "battery" showed blank - nested under appearance-if). Compile + unit tests were green throughout; the one-card-only screenshot exposed it. Repair = move each stray closing to after its card. (2) Inverted plural: "1 section match“x”" (missing space + wrong verb agreement). Both fixed and re-verified: battery->Help only, zzzqqq->empty state, theme->force-expanded persisted-collapsed Appearance.

## 2026-12-15 (later) — SliderEnds port (FNB Studio 2.1.75)

- Audited remaining BLOO uicommon/app candidates: GlassStops (owner removed glass settings - permanently N/A), SurfaceProfile (watch - N/A), ChargeSegmentBar (car charge-% hero metaphor, no FNB analog), SwitchTrack (visual-only switch; M3 Switch already animates, custom track would need disabled-state work for thumb-grow only). Chose SliderEnds (37 lines): range-bound labels under sliders were missing on all alert/electricity sliders. Ported into AnimatedSlider.kt (plain Text vs BLOO RevealText; reduced-motion branch without fades), wired via AlertSliderRow startLabel/endLabel; temperature ends reuse tempText so unit conversion matches the readout. Lab battery sliders skipped (existing captions carry range+step).
- Verified on Bloo17: ends visible under Low voltage (3.0/6.0 V) and High voltage (20.0/50.0 V). 133 tests pass (UI-only). v2.1.75 published (sha256 9eeb9538...), installed on Pixel; VM-side vs hub-side APK sha matched before publish.

## 2026-12-15 (later) — UpdateBadgedCard port + debug Available seed (FNB Studio 2.1.76)

- Ported BLOO UpdateBadgedCard condensed (UpdateBadge.kt: 12dp primary dot, surfaceContainerHigh 2dp ring, TopEnd offset -6/+6dp, scaleIn spring + fade; plain show under reduced motion; animateSize param dropped). Wired on the App updates SettingsCard, visible iff updateState is Available.
- Emulator GitHub API is rate-limited/offline (two Failed checks logged), so Available could not occur organically. Added DEBUG-only seed debug_force_update_available (inert in release, same pattern as debug_force_liquid): MainActivity overrides repoUpdateState with Available(v9.9.9 debug seed). Verified with FNB58_VERSION_NAME/CODE env-overridden debug build: seeded dialog -> Later -> dot on card corner + "v9.9.9 available" text. Instrumentation (BadgeDebug logs) removed pre-release.
- Seed saga worth remembering: root-pushed shared_prefs FILE into a root-created DIRECTORY loaded as EMPTY in-app (keys=[]) with logcat "Couldn't create directory for SharedPreferences file" - the pushed dir carried a wrong SELinux label (created by adbd before first launch), so SPImpl failed before reading anything. Working recipe: push file, chown file+dir to app uid, restorecon -R the dir, then launch. (In 2.1.70 the dir already existed app-created, which is why single-file restorecon sufficed then.)
- Also audited this round: ProgressBar (already effectively ported - LinearWavyProgressIndicator used directly in 3 places). 133 tests pass; v2.1.76 published (sha256 12f6088d...), installed on Pixel.

## 2026-12-15 (later) — TempColor port (FNB Studio 2.1.77)

- Adapted BLOO tempColor (climate setpoint F gradient for their slider accent) to meter temps: pure tempColorFor(celsius, dark) with knots 20/40/55/70 C, light stops 1565C0/2E7D32/E65100/B71C1C, dark stops 64B5F6/81C784/FFB74D/E57373; null -> Unspecified. rememberTempColor springs (snap under reduced motion), dark derived from scheme.background.luminance() so app theme override (Settings theme mode) is respected. Applied: Temperature MetricTile value (alert error outranks tint), hero temp InfoTag container+content. Log-detail max-temp stat skipped (DetailStat has no color param; revisit if a colored-stat pattern emerges). 5 new tests, 138 total.
- Verified on Bloo17 demo (~30 C -> teal tint on tile value + hero tag vs untinted neighbours). v2.1.77 published (sha256 9458a8ae...), installed on Pixel.
- Audit extras this round: ProgressBar already effectively ported (LinearWavyProgressIndicator used directly in 3 places).

## 2026-12-15 (later) — RotatingLog diagnostics export (FNB Studio 2.1.78)

- Ported BLOO RotatingLog condensed: queue + single daemon writer thread ("fnb-log-writer"), @Synchronized drain, rotate at 1MB keeping one .1 generation, quiet failures. Dir-taking secondary constructor for JVM tests (rotation checked per drain - tests must flush between batches via readAll). Every repo logEvent now also appends "HH:mm:ss LEVEL message" to files/diagnostics/fnb-studio.log (survives restart; in-memory list capped 80 and volatile). Export diagnostics button (Connection log card) snapshots header (version/build/generated) + readAll() oldest-first into cache/diagnostics/fnb-diagnostics-<stamp>.txt, shares via existing FileProvider (added diagnostics cache-path). Clear log unchanged (memory only; file history persists by design).
- Verified on Bloo17 end-to-end: demo-connect lines in rotating file; snapshot = 76B header + 130B lines = 206B file; system chooser shows "Sharing 1 file fnb-diagnostics-20261215-184317.txt". 141 tests pass; v2.1.78 published (sha256 65e20ee8...), installed on Pixel.

## 2026-12-15 (later) — RelativeTime port (FNB Studio 2.1.79)

- Ported BLOO RelativeTime condensed: relativeLabel(nowMs, thenMs) pure with injected clock (BLOO FormatUtils.relativeLabel reads System.currentTimeMillis() internally - untestable as-is; thresholds identical: <60s just now, <60m min, <24h hr, else day(s) with singular handling; null/<=0 -> ""). rememberRelativeTime: STARTED-gated ticker, delay tiers 10s/60s/900s by age. Applied as LogCard subtitle prefix (absolute date stays the title).
- Verified on Bloo17: demo log saved -> "just now · 00:11 · 12 samples"; after 75s idle on Logs the ticker alone rolled it to "1 min ago" (no recomposition trigger needed). 145 tests pass (+4); v2.1.79 published (sha256 08052de7...), installed on Pixel.
- Audited + deliberately skipped this round: ShadowTiles (9-slice pre-blurred shadow tiles - perf fix for BLOO's pager page-scale; Studio has no per-frame page scaling, no measured shadow cost).

## 2026-12-15 (later) — StartupFrameMonitor port (FNB Studio 2.1.80)

- Ported BLOO StartupFrameMonitor condensed: object started from MainActivity.onCreate (weak activity ref for reportFullyDrawn on first frame; BLOO starts in Application with a static current-activity ref - Studio has no Application class, onCreate is earliest equivalent). Window 6s/400 frames + Handler backstop settle; >32ms hitches to logcat tag FnbStartup; settle emits summary via synchronized one-shot listener (registered in Fnb58App LaunchedEffect -> repo.logEvent, so it lands in Connection log + rotating file + export). Pure frameBuckets/formatStartupSummary extracted + 3 tests (148 total).
- Verified on Bloo17 cold start: 8 hitch lines (worst 3433ms first-frame delta incl. swiftshader shader compile), settled summary "76 frames in 6002ms, avg 77.9ms, >16ms 76, >32ms 8, >50ms 6, >100ms 6, worst 3433.3ms" in logcat, Connection log card, and files/diagnostics/fnb-studio.log. Emulator frame times are swiftshader-pessimistic; buckets hiding in averages is exactly why they print. v2.1.80 published (sha256 39a58d59...), installed on Pixel.

## 2026-12-15 (later) — Diagnostics report enrichment + redaction (FNB Studio 2.1.81)

- Enriched the 2.1.78 snapshot toward BLOO LogReport shape: header gains build type, device manufacturer/model + Android release/API, connected-meter model+firmware (serial deliberately omitted). Body redaction (redactDiagnosticsText): BLE MAC regex -> <ble-address>, meter serial "SN <digits>" -> "SN <serial>" - added after the first emulator snapshot showed identity lines carrying the serial in prose while the header omitted it (header-only redaction is theatre). Pure diagnosticsHeader/redactDiagnosticsText in data/DiagnosticsReport.kt, 4 tests (152 total).
- Verified on Bloo17: exported snapshot header correct ("Device: Google sdk_gphone64_x86_64, Android 17 (API 37)" / "Meter: FNB58 · firmware V1.11"), body chronological across processes incl. startup summaries. Redaction itself proven by unit tests (no MAC/SN lines occur in demo logs to observe on device). v2.1.81 published (sha256 b6732a57...), installed on Pixel.

## 2026-12-15 (later) — ReadableText contrast guard (FNB Studio 2.1.82)

- Ported BLOO ReadableText core (BandLuma/bandOf/lerpBand/contrastRatio/worstContrast/readableOn binary search + LocalBackdropBand + Color.legible()); BLOO's photo-hero consumers (heroTitleColor/heroReadoutColor over HeroPhotoTone) deliberately not ported - Studio hero backdrop is a flat tint blend. Wired: glass hero publishes bandOf(lerp(surface, primaryContainer, 0.45)) (the veil tint over the page), opaque hero publishes bandOf(primaryContainer); legible() applied to LIVE POWER label, rolling digits, W unit, and HeroMetric label/value/unit. Token pairs already pass AA, so rendering is provably unchanged on device (screenshot identical) - the guard is preventive for dynamic-color/glass variance, and the nudge path is unit-proven (5 tests: endpoints, in-band=1, unchanged-when-readable, pale-gray-on-white nudged to >=4.5 hue-preserved, white-on-white earliest passing blend ~0.46 gray not pure black).
- 157 tests pass; v2.1.82 published (sha256 a5170a35...), installed on Pixel.

## 2026-12-15 (later) — SectionHeading port + DrawStat legible (FNB Studio 2.1.83)

- Ported BLOO SectionHeading condensed into components/Common.kt (drawableRes icon instead of ImageVector, titleLarge fixed, centered/watch variants dropped): Row + heading() semantics + weight-1f ellipsis title + optional trailing verdict. Applied at Saved logs, Protocol (trailing = live selected shortLabel), Wire log, Energy groups, Battery capacity. Also completed ReadableText adoption: DrawStat label/value/sub now legible() inside the banded hero (value gets explicit onPrimaryContainer.legible() instead of inherited content color - same rendering when passing).
- Verified on Bloo17: Logs heading with receipt icon; Lab Protocol heading with QC2 trailing verdict updating with selection. 157 tests pass (UI-only); v2.1.83 published (sha256 a1b51543...), installed on Pixel. components/Common.kt copied to skill repo wholesale this time (SectionHeading lives there; file also holds InfoTag/EmptyState/SettingSwitchRow reference copies).

## 2026-12-15 (later) — Traced system-trace sections (FNB Studio 2.1.84)

- Ported BLOO Traced verbatim-condensed (components/TraceSection.kt): inline @Composable begin/endSection wrapper, no try/finally (illegal around composable calls; UnclosedTrace suppressed). Wrapped the four screen dispatches in MainActivity (fnb58.meter/lab/logs/settings) and both heroInner call sites (fnb58.hero, glass + opaque).
- Verification plumbing learned the hard way: (1) perfetto cmdline category captures (gfx/view/sched) and all-category atrace do NOT surface app beginSection markers on this emulator; (2) track_event text config needs --txt and config under /data/misc/perfetto-configs (else EACCES), and empty track_event_config captures ~nothing; (3) the working recipe is `perfetto -t 9s -a <package>` (app attach: atrace+track_event for that app) during tab switches - trace strings then contain fnb58.meter/lab/logs/settings (4-5 events each). fnb58.hero not observed in two captures despite identical wrap (window timing suspected); recorded honestly rather than chased. 157 tests pass; v2.1.84 published (sha256 62e22401...), installed on Pixel.

## 2026-12-15 (later) — Wire log inside diagnostics exports (FNB Studio 2.1.85)

- diagnosticsSnapshotFile now appends wireLogSection(_wireLog.value) after the rotating log body: entries reversed to chronological (store is newest-first), "HH:mm:ss TX|RX label" + hex lines, section omitted when empty (wire log is per-session memory only, unlike the persistent rotating log - stated in the fn KDoc). Redaction runs over the concatenated body, so wire labels carrying serials ("RX FNB58 · fw V1.11 · SN <serial>" after redaction) are covered - verified in the exported snapshot on Bloo17 along with TX Get device info / RX info / TX Start stream frames from the demo handshake. Pure formatter + 3 tests (160 total); v2.1.85 published (sha256 9d05e9d5...), installed on Pixel.

## 2026-12-15 (later) — Row-level settings search (FNB Studio 2.1.86)

- Deepened 2.1.74 card-level search to rows: shared settingsRowMatches(haystack, query) token-AND matcher (settingsSectionMatches delegates to it), per-card rowGate(haystacks) in SettingsScreen - Alerts (8 rows) and Logging (4 rows + temp-unit block) hide non-matching rows while searching; if no row haystack matches, gate opens fully (keyword-only card match never renders empty). Appearance blocks deliberately left card-level (theme/font selectors are blocks, not rows). 2 new matcher tests (162 total).
- Verified on Bloo17: query "tone" -> Alerts card containing only the Alert tone row; count line and forced-expand unchanged. v2.1.86 published (sha256 def40c47...), installed on Pixel.

## 2026-12-15 (later) — Screen-reader detection (FNB Studio 2.1.87)

- Completed the AccessibilitySuite port: rememberTouchExplorationEnabled() (AccessibilityManager + TouchExplorationStateChangeListener, DisposableEffect cleanup) in components/AccessibilitySuite.kt; Appearance card shows BLOO's line ("A screen reader is on: every control is labelled and status changes are read out.") above Reduce motion while on. Resolution semantics UNCHANGED per BLOO data contract ("Reported to the user; it changes no setting by itself") - verified against BLOO shared Accessibility.kt before wiring (an earlier hypothesis that TalkBack holds reduce-motion was wrong).
- On-device verification saga: raw `settings put secure touch_exploration_enabled 1` resets to 0 (AMS owns it, no bound service); wrong TalkBack component (apps.common.accessibility.talkback.TalkBackService) also never binds (Bound services {}). Correct component from dumpsys package: com.google.android.marvin.talkback/.TalkBackService. With it bound (touchExplorationEnabled=true in dumpsys), note appeared LIVE on the already-composed Settings screen; disabling service removed it. TalkBack disabled again immediately after captures (emulator input semantics restored). 162 tests pass; v2.1.87 published (sha256 e016b2a8...), installed on Pixel.

## 2026-12-15 (later) — Settings appendix in diagnostics exports (FNB Studio 2.1.88)

- Snapshot body is now: header / rotating event log / wire section / settings appendix. settingsSection(AppSettings) dumps every field as key=value lines (thresholds formatted %.1f/%.2f US, collapsed cards sorted); the stored lastAddress is covered by the existing whole-body redaction (verified: redacted in test composition). Pure + 2 tests (164 total).
- Verified on Bloo17 via live export: appendix shows real persisted emulator values (liquidGlass=false from the debug seed prefs). Infra note: Bloo17 qemu died twice under VM memory pressure (18-19G/23G used with BlooWatch + builds); relaunched with -memory 3072 and it stayed up. APK size also grew this release (2,054,563B vs 2,038,179B) - new code only, no asset change.

## 2026-12-15 (later) — TitleSubtitle header + temp-tile legible (FNB Studio 2.1.89)

- Ported BLOO TitleSubtitle condensed into Common.kt (Column + RevealText titleLarge/bodySmall, ellipsis, maxLines=2; watch round-face cap dropped). First application: Lab Battery capacity header - replacing SectionHeading+Text also FIXED a double-icon bug introduced in 2.1.83 (IconBadge ic_calculate beside SectionHeading's ic_battery_charging_full; now badge + TitleSubtitle only). DeviceCard header deliberately NOT converted (eyebrow+title+subtitle three-line pattern differs).
- Temp MetricTile: value color now readableOn(bandOf(tileColor)) when temp-tinted (tileColor extracted to a val reused by Surface color); alert error still outranks. Completes ReadableText adoption outside the hero.
- Infra note: Bloo17 qemu died twice under VM memory pressure this session (19G/23G with BlooWatch + builds); relaunched with -memory 3072, adb port reassigned (5554). One blank-screen launch was a swiftshader hang on raced relaunch, recovered by force-stop + clean start. 164 tests pass; v2.1.89 published (sha256 bb30997b...), installed on Pixel.

## 2026-12-15 (later) — TempColor adoption complete + BLOO sweep closed (FNB Studio 2.1.90)

- DetailStat gains optional valueColor; both Max temperature call sites pass rememberTempColor(session.maxTempC), rendered through readableOn(bandOf(surfaceContainerLowest)) like the live tile. TempColor now covers hero tag + live tile + log detail. Verified on Bloo17 detail sheet (30.4C teal vs untinted stats).
- Full uicommon re-sweep this session: AccessibilitySuite remainder done (2.1.87), TitleSubtitle done (2.1.89). Remaining files audited-and-skipped with reasons: SegmentMath/MorphSegmented (selection-stretch geometry; our PressGrowthGroup water-fill covers segmented controls differently - adopting would churn every selector), ShadowTiles (pager-scale shadow perf, no such path here), SwitchTrack (M3 Switch suffices; custom track needs disabled-state rework), PebbleTitle swell (already dropped in PebbleShell condensation), StandardButtonIcon/SheetParts/FullScreenDialog/SearchList (bespoke equivalents in place), weather/map/photo/watch surfaces N/A, AmbientActivity idle-tilt gate (deliberately omitted for a live meter), WiggleText/ChargeSegmentBar/HeroMorphReadout/Fireworks (car/gimmick). BLOO port surface for this app is now exhausted; future increments should be features or hardware-driven fixes.

## 2026-12-15 (later) — Energy-target alert feature (FNB Studio 2.1.91)

- First post-sweep feature increment (BLOO port surface exhausted): AppSettings.energyTargetWh (0=off, persisted energy_target_wh), AlertKind.ENERGY_TARGET, pure AlertEvaluator.withEnergyTarget(alerts, energyWh, targetWh, alertsEnabled) applied after evaluate() at all three repo sites (live-reading, recording-sample with event emission, settings-change) - membership derived per tick from drawStats.totalWh, so raising the target/stopping releases it and crossing fires exactly once via the existing new-kind event path (banner+haptic+tone under the Threshold alerts master switch). Logging-card AlertSliderRow (0..2Wh, Off label at 0, SliderEnds Off/2.00 Wh) gated in row-level search; logging section keywords gained "energy target" (without it the card itself hid from search - caught at scoping time).
- Verified on Bloo17 end-to-end: seeded pref energy_target_wh=0.02 (root push + chown + restorecon -R recipe), demo recording crossed ~14s in, banner "Energy target reached" showing at TOTAL 0.0346 Wh; settings search "energy" shows slider at 0.02 Wh. 165 tests pass (+1 membership). v2.1.91 published (sha256 17674b32...), installed on Pixel.

## 2026-12-15 (later) — Clear-all logs (FNB Studio 2.1.92)

- Feature increment (post-sweep): repo clearAllSessions() (empty store + persist + logEvent) and an armed two-tap ClearAllLogsButton shared by single-pane (under Saved logs heading) and two-pane (above list), shown only when live sessions > 1, reusing the detail pane's wide armed-MorphButton styling (errorContainer+error border when armed, "Confirm clear all"). Screen-level clearAllSessions() also nulls detail/selection like deleteSession. Rows exit through the existing DisplayedItems hold.
- Verified on Bloo17: built two demo logs (one fresh, one 2hr-old from earlier relative-time capture - ticker tiers visible in same frame), arm tap -> red "Confirm clear all", confirm tap (single in-device sequence, arm expiry) -> "No logs yet" empty state. 165 tests pass; v2.1.92 published (sha256 b4c95bb0...), installed on Pixel.

## 2026-12-15 (later) — Lab wire-log quick export (FNB Studio 2.1.93)

- Feature: Export wire log button (MorphButton, transparent/primary) under the Lab Wire log SectionHeading, shown with the section. Repo wireLogExportFile() reuses buildDiagnosticsHeader() (extracted from diagnosticsSnapshotFile) + redactDiagnosticsText(wireLogSection(_wireLog.value)) -> cache/diagnostics/fnb-wire-<stamp>.txt, shared via the existing startExport pattern extended with startExportWireLog in MainActivity. No new formatter/tests (wireLogSection already covered; 165 pass).
- Verified on Bloo17: Lab wire section shows button; chooser shares fnb-wire-20261215-212620.txt containing header + chronological TX/RX handshake frames with SN redacted. Lab scroll note: mid-page swipes landing on AnimatedSliders get eaten by TapOrDrag - start drags on passive text/edge margins or drag at the page edge. v2.1.93 published (sha256 e73486fa...), installed on Pixel.

## 2026-12-15 (later) — Glass only on the FAB (owner direction, FNB Studio 2.1.95)

- Owner correction (live, on their Pixel): liquid glass must touch ONLY the bottom FAB; everything else Material 3 Expressive always. (2.1.94 intermediate restructure to expressive toolbars with glass FAB was superseded same-session by this stronger rule; never separately published.)
- Bar: HorizontalFloatingToolbar/VerticalFloatingToolbar (material3 1.5.0 API: expanded=true, floatingActionButtonPosition=FloatingToolbarHorizontalFabPosition.End, floatingActionButton slot - no fabPlacement param, no VerticalFloatingToolbarFABPosition) with standard secondaryContainer destination selection. FAB: glass on = LiquidGlassSurface circle with CLEAR tint (mostly transparent; refraction+rim+sheen across the whole FAB, BLOO-normal profile unchanged), glass off = standard FloatingActionButton primaryContainer (1.5.0 has no VibrantFloatingActionButton and no FAB enabled param - disabled via container alpha). Recording pulse behind FAB in both materials.
- Stripped glass from: pair hero, live hero, MetricTile wash, DetailStat cheap blur, Lab trigger pill, GlassCardShell (opaque), MeterChart card, toasts, dialogs (platform + layer + sheet shell), StatusPill, StudioTopBar (opaque; StatusBarScrim deleted), DeviceSheet/LogDetailSheet containers. cheapGlassEffect deleted (no callers). LocalGlassHazeState provider remains for the FAB haze path. Tilt sheen now only ever reaches the FAB surface.
- Verified live on owner's Pixel 9 (compact): material bar both modes, glass FAB (clear tint, bright rim) vs solid FAB swap on the Liquid glass switch, restored on afterwards. Vertical toolbar compiled, pending a large-window device check. 165 tests pass; v2.1.95 published (sha256 e44bb938...), installed on Pixel. Skill repo: FloatingGlassBar.kt replaced by StudioFloatingBar.kt.
- Capture note: demo entry points are BuildConfig.DEBUG-only (split-menu item + DeviceSheet DemoCard), so release-build Pixel captures need the real meter - sheet "not scrolling" was a red herring (nothing below the fold in release).

## 2026-12-15 (later) — Mostly-transparent glass FAB (FNB Studio 2.1.96)

- Owner refinement on 2.1.95: FAB glass should be mostly transparent with refraction over all of it. GlassFab now passes tint=Color.Transparent to LiquidGlassSurface (veil gone; BLOO-normal refraction/rim/she­en profile unchanged) - on dark backdrops it reads dark-glass by physics, over content it refracts. Verified live on owner's Pixel 9 (rim-lit translucent FAB vs solid material FAB with setting off; setting restored on). Published v2.1.96 (sha256 6a01bc1a...).
- Capture attempt same session: Pixel unlocked, app scanning BLE (14 other devices seen) but no FNB advertising (meter asleep/off or in USB mode) - cadence/chip/Cascade captures + SCP/AFC retest remain blocked on powering/waking the real meter. Demo entry points are DEBUG-only by design (split-menu item + DeviceSheet DemoCard both BuildConfig.DEBUG-gated), which also explains earlier "sheet won't scroll" confusion on release builds: there is nothing below the info card in release.

## 2026-12-15 (later) — Vertical bar device-verified (MEDIUM+EXPANDED); AdaptiveState derived-prop tests (no release)

- Closed the "vertical toolbar compiled, pending a large-window device check" gap on Bloo17 via `wm size` overrides (density stays 420): 1800x2400 = 685dp MEDIUM (collapsed WideNavigationRail + VerticalFloatingToolbar pill with keyboard button and solid FAB fully on-screen under the 96dp gutter, hero clear of the pill) and 2240x2400 = 853dp EXPANDED (expanded rail icon+label, content capped, pill keyboard button placed). EXPANDED FAB is present with glass rim over the DeviceSheet scrim (seeded `debug_force_liquid`, clear-tint glass over dark = rim-lit, same as compact). Caveat: in two cold-start EXPANDED frames 6-9s after launch the FAB region is flat background (PIL-proven: min 248, 0 dark px) while the static keyboard button renders — consistent with the FAB's scale-from-0 entrance + AnimatedContent icon fade being frame-starved while other agents saturate the shared VM (same slot renders minutes later in the sheet frame; MEDIUM warm second launch shows it settled). Not a layout bug by any evidence; settled-state EXPANDED FAB pixel capture remains a quiet-VM recheck.
- New unit tests (+4, 169 total): AdaptiveState derived flags (isWide/railExpanded/useTwoPaneMeter/useTwoPaneLogs incl. vertical-hinge-only splits and horizontal/tabletop never splitting) and HingeLayout derived (isFoldableHalfOpened/twoPane) — previously only the pure width/cap/scale functions were pinned. No app-code change, no version bump (tests-only increment; rides the next release).
- Infra (reusable): Bloo17 headless launch segfaults under `QT_QPA_PLATFORM=offscreen` (exit 139, clean log, no OOM in dmesg — earlier deaths misattributed to OOM; dmesg OOM kills that night were other projects' javas + one qemu from 21:33). Working recipe: `setsid xvfb-run -a -s "-screen 0 1280x800x24" emulator -avd Bloo17 -no-audio -no-snapshot -no-boot-anim -gpu swiftshader_indirect -memory 4096` (boot ~30s; AVD forces 4096MB regardless of -memory). Plain offscreen/nohup launches die silently within seconds. `uiautomator dump` produced no file on this Android 17 emulator image. Shared-VM warning: another agent was actively driving emulator-5554 (bluelink) plus BlooWatch the same evening — graceful emu-stop kills and foreground flips observed mid-verification; quiet windows matter for animation-dependent captures.

## 2026-12-15 (later) — Clear glass FAB in every state (FNB Studio 2.1.97)

- Owner direction: glass clearer, and not only on the disconnected (bluetooth) FAB state — the whole FAB in every primary state. Three changes: (1) clarity-1.0 profile (backing 0.18->0.02, blur 4.8->1.5dp, specular 0.7->0.3, ambient 0.45->0.15, veil sheen stops 0.09/0.01/0.04 -> 0.035/0.005/0.015, CHEAP blur 22dp->8dp). (2) RecordingPulse layering bug: the 32dp halo (max ~38dp) was drawn BEFORE the 56dp FAB surface in both GlassFab and VibrantFab, hence fully covered and invisible in every state; now drawn over the surface and under the icon in both (VibrantFab's icon moved out of the FAB content into an overlay Box so pulse-under-icon ordering matches). (3) Root cause of the milky disc, measured on the owner's Pixel 9: disc interior lum 62 vs 14-lum page despite clear tint + clarity-1.0 constants, and specular/ambient cuts changed the median by <1 lum — the docked FAB sat dead-center on the backdrop's bottom-end tertiary glow hotspot (radial alpha 0.18 at offset 90/70dp). Pushing the glow out (150/110dp) and fading it (0.07) dropped the disc to lum 37 with rim/refraction intact. Lesson added to SKILL.md section 10: on smooth-gradient backdrops the backdrop VALUE under the glass dominates; measure disc-vs-page luminance on device before tuning optics constants, and never park a glow hotspot under the docked FAB.
- Verified live on Pixel 9 (compact, dark): clear disc over dark page, rim + bottom refraction arc, icon crisp. Record/stop pulse-over-glass verified by composition order (same proven icon-overlay pattern as the sheet frame); emulator state captures blocked by shared-VM contention (other agent driving 5554). Published v2.1.97 (sha256 ae706247...), installed on Pixel. 169 tests pass. Skill: SKILL.md section 10 updated (clear profile params + glow-hotspot bullet), LiquidGlass.kt + StudioFloatingBar.kt re-synced.

## 2026-12-15 (later) — Clear glass main bar too (FNB Studio 2.1.98)

- Owner direction (supersedes the FAB-only glass rule from 2.1.95): on the Pixel the main bar was still material — with Liquid glass on, the floating bar pill now carries the same clarity-1.0 glass as the FAB. Technique (M3 1.5.0, verified against the AAR): keep Horizontal/VerticalFloatingToolbar geometry and destinations; when on, pass colors = standardFloatingToolbarColors().copy(toolbarContainerColor = Transparent) + explicit stadium shape, and apply Modifier.glassBarEffect (LIQUID refraction / CHEAP 8dp blur / FLAT untouched) with the shared rim behind the content. One pure gate barGlassActive(on, hazeReady, tier) drives bar + FAB so they cannot disagree; glass off or flat tier restores stock material colors + vibrant FAB byte-identical geometry (shape param is passed always as RoundedCornerShape(50), the toolbar's stadium default).
- Verified live on owner's Pixel 9 both ways: ON - Settings segmented buttons visible through the transparent pill, pill interior lum 18 vs 27 material, rim outline, destinations readable, FAB clear; OFF - opaque pill + solid periwinkle FAB (lum 90.7). Setting restored ON afterwards. Vertical pill shares the code path (compiled; emulator re-check pending a quiet VM). Published v2.1.98 (sha256 2972d949...), installed on Pixel. 170 tests pass (+barGlassActive gate).
- Skill: SKILL.md section 10 bullet retitled/extended (FAB+bar, toolbar container technique, verified AAR API); LiquidGlass.kt + StudioFloatingBar.kt re-synced.

## 2026-12-15 (later) — Clean glass bar outlines + universal glass (FNB Studio 2.1.99)

- Owner feedback on 2.1.98: broken outline around the main bar covering the bluetooth (FAB) button, and glass not applying universally. Root causes: (1) glass effect + rim applied to the whole HorizontalFloatingToolbar bounds — the stadium border slices behind the FAB slot (visible arcs above/below/behind the disc). Fixed structurally: custom assembly, BarPillSurface (stadium LiquidGlassSurface for destinations) + PrimaryFab disc beside it with a 12dp gap; each rim closes on its own surface. Vertical bar mirrors it. The 2.1.98 toolbar-colors approach (glassBarEffect/barGlassActive) removed entirely. (2) Non-universal glass: glassReady deferral flashed material at every launch, inert-frost freeze flipped bar to material mid-transition, FLAT tier drew material, and powerTier sampled once at startup latched FLAT from the cold-start frame-governor hitch. Fixes: glassOn no longer waits for glassReady — readTier returns CHEAP (blur) until the compile window passes, then a LaunchedEffect(glassReady) refreshes to LIQUID; frozen/flat tiers draw veil+rim glass (LiquidGlassSurface behavior) instead of material; a LaunchedEffect on FrameGovernor.struggling flips refreshes the tier on recovery.
- Verified live on Pixel 9: settled frame (clean closed pill rim ending before the gap, complete FAB rim), 1s-after-launch frame (already glassy blur + rim, pill lum 17.3), tab-switch transition frame and Logs settled frame (lum constant 25.3 across all phases — no material flash). Glass-off path unchanged from 2.1.98 verification. Published v2.1.99 (sha256 7636acbc...), installed on Pixel. 169 tests pass.
- Skill: SKILL.md section 10 bar paragraph replaced (custom assembly rule + universal-glass rules); LiquidGlass.kt + StudioFloatingBar.kt re-synced.

## 2026-12-15 (later) — Modular equal-height bar (FNB Studio 2.1.100)

- Owner: pill taller than the FAB module; modularize and improve significantly. The 2.1.99 custom pill was 64dp (48dp destinations + 8dp vertical padding) against the 56dp FAB. Split StudioFloatingBar.kt into FloatingBar.kt (assemblies, BarPillSurface, DestinationButton, ToolbarIconButton) and PrimaryFab.kt (PrimaryFab/GlassFab/VibrantFab, AnimatedPrimaryIcon, RecordingPulse, fabEntrance; PrimaryFab widened private->internal for cross-file use), with one BarMetrics token object owning all geometry: fabSize == pillHeight == pillWidth == 56dp in both orientations, gap 12dp, destinations 48dp centered in the 56dp pill (height token, no vertical padding), selected disc 40dp, material pill shadowElevation 6dp for glass/material parity.
- Verified on owner's Pixel 9 by pixel measurement (contiguous-run scan, threshold just above page background): pill 147px = 56.0dp, FAB 145px = 55.2dp (rim antialiasing) — equal-height modules, clean separate rims retained from 2.1.99. Published v2.1.100 (sha256 227ab524...), installed on Pixel. 169 tests pass.
- Skill: FloatingBar.kt + PrimaryFab.kt replace StudioFloatingBar.kt in components/; SKILL.md section 10 gains the modularize/BarMetrics + pixel-height-measurement guidance.

## 2026-12-15 (later) — Live glass through motion; grey-dim cascade fix; MetricTile (FNB Studio 2.1.101)

- Owner: stop pausing the glass background while in motion. Inert-frost freeze removed entirely (LocalGlassFrozen + effectiveTier deleted; MainActivity transition effect no longer freezes; GlassFreezeTest deleted). Glass refracts through tab transitions; flat look only from the power tier itself. SKILL.md inert-frost bullet replaced with the live-through-motion rule.
- Owner: sometimes part of Settings looks grey-overlayed. Reproduced on the owner's Pixel 9: every Settings visit, cards after Appearance stayed at ~35-55% alpha indefinitely (deep-scroll captures). Root cause in Cascade claiming: the root driver reset the claim counter inside the post-composition LaunchedEffect, i.e. AFTER first composition had already claimed indexes 0..n. Reset zeroes the counter under remembered indexes -> total collapses to max(1,0)=1 -> reached=index -> cascadeWindowRaw start saturates at 0.9 -> vis stuck at smoothstep(0.4)=0.352 for every item from index 2 on (top two cards looked fine; Meter/Lab have <=2 claimants so never showed it). Fix: reset during composition via remember(selectedTab) before children claim; effect only snapTo+animate. Verified on Pixel 9 (deep-scrolled Settings fully bright; logcat GlassFreeze count 0). SKILL.md cascade bullet now carries the reset-timing warning.
- Components built/tested this round: MetricTile extracted from MeterScreen into components/MetricTile.kt (pure metricTileColors: alert outranks tint, tinted values contrast-guarded via readableOn(bandOf(tile)); extraction also fixed a dropped modifier parameter — Row weights were silently ignored). New tests: MetricTileTest (4), SessionStoreCsvTest (3, previously untested pure CSV formatter), CascadeClaimTest (3, claim/reset/progress semantics). 177 tests pass. Published v2.1.101 (sha256 4ce130c0...), installed on Pixel. Skill: MetricTile.kt added, LiquidGlass.kt re-synced (freeze removed), SKILL.md updated.

## 2026-12-15 (later) — Session consolidation: everything learned, component catalog (owner request)

Owner directive: log everything learned and every component built into this repo so other projects pointed at it get good results. Consolidating the session (FNB Studio 2.1.95-2.1.101 + pending 2.1.102) into SKILL.md §14 (component catalog: every standard M3 Expressive component, where it lives, Ships/Stock/Absent) + this entry. Per-increment details remain in the entries above; this is the index.

### Glass system (final form)
- Liquid glass ONLY on floating chrome: FAB + main bar pill (owner reversed FAB-only on 2026-12-15). Everything else opaque material always (heroes, cards, dialogs/sheets shells, toasts, tiles, chart, status pill, top app bar). cheapGlassEffect deleted.
- Clear profile (clarity 1.0): backing alpha 0.02, blur 1.5dp, displacement 18dp, edge 16dp, specular 0.3, chromatic 0.4, ambient 0.15, veil sheen stops 0.035/0.005/0.015, tint = Transparent. CHEAP tier = 8dp plain blur. FLAT = veil + rim only (still glassy, never opaque material).
- Backdrop glow hotspot lesson: a radial glow centered under the docked FAB made the clear disc read milky (lum 62 vs 14 page) despite clarity-1.0 constants; specular/ambient cuts changed nothing measurable on the smooth gradient. Push glows out + fade them; measure disc-vs-page luminance on device before tuning optics.
- Bar assembly: custom Row/Column, BarPillSurface + PrimaryFab disc. NEVER rim the whole HorizontalFloatingToolbar bounds (border slices behind FAB slot = broken outline, owner-caught). Horizontal: separate equal-height (56dp) pill + disc with 12dp gap. Vertical: ONE stadium surface containing buttons + FAB (split islands read as trash in landscape).
- BarMetrics single token source (fabSize == pillHeight 56dp; pillWidth 64dp = fab + 4dp insets; destinations 48dp centered). Verify equality by pixel measurement (contiguous-run scan just above page background), not by eye.
- Universal glass: blur-first (CHEAP) until ~1.2s shader-compile window passes (no material flash at launch), live refraction through transitions (inert-frost freeze DELETED per owner - backdrop never pauses), tier refreshes on FrameGovernor.struggling flips (startup-sample latch bug), glass off = stock material bar + vibrant FAB same geometry.

### Motion system
- Cascade claim-reset timing (grey-dim bug): reset counters DURING composition (remember(tab)) before items claim. Resetting in the post-composition effect zeroes the counter under already-claimed indexes -> total=1 -> reached=index -> items 2+ strand at vis 0.352 forever. Reproduced on device (Settings cards below Appearance grey), fixed + pinned with CascadeClaimTest.
- Session-once entrances (fadeSlideEntrance keyed claim), DisplayedItems leaving-row hold (key rows by stable id - latch bug), AnimatedSlider rubber-band/settle/keyboard, MorphButton border sweep, app-wide ripple removal + focus rings, press-growth segments, tilt rim sheen (LIQUID + motion only), RevealText, RollingNumber (per-char, reduced-motion swap), frame governor (step-1 voting, GPU hint sessions, struggling->FLAT with recovery refresh).

### Components built/tested this session (all in components/)
FloatingBar+PrimaryFab (modular, BarMetrics), ExtendedFab (2.1.102), StudioTextField (2.1.102), MetricTile (+pure metricTileColors; extraction fixed dropped modifier), ComponentsGalleryScreen (2.1.102, 7-tap version entry, live demos), RollingNumber (synced 2.1.102), SessionStore CSV formatter tests, Cascade claim tests. Previously shipped: LiquidGlass, GlassDialog/DialogLayer, Toasts, MorphButton/MorphIconButton, AnimatedSlider+SliderEnds, Cascade, RevealText, MotionEntrance, PressGrowthGroup, Common (StatusPill/InfoTag/SettingSwitchRow/SectionHeading/TitleSubtitle), AdaptiveLayout, KeyboardShortcuts, AccessibilitySuite, ReadableText (contrast guard), TempColor, Tilt, FrameGovernor, TraceSection, UpdateBadge, RelativeTime, DisplayedItems, RotatingLog, DiagnosticsReport, StartupFrameMonitor, LiveUpdates, UpdateChecker.

### Infra lessons
- Headless emulator: QT_QPA_PLATFORM=offscreen SEGFAULTS (exit 139, clean log, no OOM - do not misattribute); use xvfb-run. AVD forces 4096MB RAM regardless of -memory. uiautomator dump produced no file on Android 17 image.
- Shared VM contention: other agents drive emulator-5554 + Gradle daemons nightly (graceful emu-stop kills, foreground flips, OOM kills in dmesg). Animation-dependent captures need quiet windows; entrance-animated elements (scale-from-0 FAB) can appear absent in cold frames under load.
- Verify APIs in the AAR (javap) instead of guessing: FloatingToolbarColors.copy(toolbarContainerColor=...) confirmed that way. Compile + on-device screenshot beat speculation (toast clearance bug hypothesis refuted by reading the frac branches; disc milkiness refuted specular theory by identical medians).
- Release hygiene that worked: sha-verify pulled APKs (stale-artifact trap hit twice), delete output APK before rebuild, tests-before-publish counts in commit messages, debug seeds inert in release (debug_force_liquid, debug_force_update_available), demo entry points DEBUG-gated.

## 2026-12-15 (later) — Vertical bar single-surface + gallery verification (FNB Studio 2.1.102)

- Owner: rebuilt side bar looks trash; test horizontally and vertically; build/test every standard component and try it in-app overnight. Vertical (landscape/medium+) assembly rebuilt as ONE stadium surface (BarPillSurface containing pair/keyboard buttons + PrimaryFab with 8dp spacing, 4dp horizontal FAB inset, pillWidth 64dp): the split pill-disc/FAB-disc islands are gone, one clean outline, FAB disc inset inside it. Verified on the owner's Pixel 9 rotated to landscape (expanded rail + single-surface vertical bar, glass rim complete). Horizontal bar unchanged (separate equal-height modules).
- New components: ExtendedFab (icon+label stadium, same surface/pulse/icon layering as PrimaryFab) and StudioTextField (stadium outlined field). Live ComponentsGalleryScreen behind a 7-tap version-line easter egg (full-screen overlay, back button exits): MorphButton variants, MorphIconButtons, badged icon, PrimaryFab state cycling (pair/record/stop incl. pulse), ExtendedFab, glass toggle, FilterChip/AssistChip/InfoTag, SettingSwitchRows, AnimatedSlider+SliderEnds, StudioTextField, wavy progress indicators. Gallery-found defects fixed pre-release: gallery content under status bar (added status/nav insets), shrink-wrapped section cards (fillMaxWidth), and MorphButton disabled rendering identical to enabled (MorphChrome now falls back to M3 disabled tokens: onSurface 12% container / 38% content when no explicit disabled color).
- Verified on Pixel 9: gallery opens via 7 taps, top inset clear, Disabled visibly dimmed vs Filled, sections full-width; landscape vertical bar single outline. Published v2.1.102 (sha256 632a41b6...), installed on Pixel. 177 tests pass. Skill: §14 catalog + consolidation entry pushed this session; MorphButton/Gallery re-synced.
- Overnight goal continues: component completeness sweep per §14 (range slider, skeleton, pickers remain Absent-by-design stock), gallery tranche 2 candidates (segmented PressGrowthGroup demo, split button demo, dialog/sheet demos, menu demo), DeviceSheet migration to StudioTextField.

## 2026-12-15 (later) — Gallery tranche 2 + Skeleton (FNB Studio 2.1.103)

- Overnight component run continues: gallery tranche 2 demos added and tapped live on the owner's Pixel 9 (portrait + landscape): PressGrowthGroup segmented (Day/Week/Month), stock SplitButtonLayout with anchored DropdownMenu (leading "Pair tapped" result text; trailing chevron opens menu - note tap targets are the segments, measure pixel bbox before tap-testing), stock TabRow, stock RangeSlider (steps matched to quantization), GlassAlertDialog through the app DialogLayer (pop + scrim over the gallery, verified the layer draws above the full-screen gallery overlay), stock ModalBottomSheet. New SkeletonBox component (pulse placeholder, static under reduced motion) with gallery demo.
- Catalog §14 status updates: range slider + tabs now Stock-with-gallery-demo; skeleton Ships (Skeleton.kt). Remaining Absent by design: navigation drawer, checkbox/radio/date/time pickers (stock when needed), dual-thumb custom slider (stock RangeSlider covers).
- Published v2.1.103 (sha256 3896bdb0...), installed on Pixel; device restored to portrait auto-rotation, Meter tab. 177 tests pass. Skill: Skeleton.kt + updated gallery synced.
- Remaining overnight candidates: DeviceSheet migration to StudioTextField (only if a plain labeled field appears - its SearchBar InputField is the correct stock pattern per §10 and stays), gallery tranche 3 (PressGrowthGroup icons variant, menu standalone, toast trigger demo, switch-row variants), FAB-menu demo, emulator large-window pass when the VM is quiet.

## 2026-12-16 (overnight) — Gallery tranche 3: selection, pickers, toast, menus, drawer (FNB Studio 2.1.104)

- Tranche 3 verified live on the owner's Pixel 9: checkbox + radio selection, stock DatePickerDialog and TimePickerDialog (opened, read, dismissed), the app ToastState fired from the gallery (toast pill appears at the bottom), the custom FAB-menu pattern on the new ExtendedFab, a standalone DropdownMenu, and the stock ModalNavigationDrawer with its items.
- Drawer restructure: a drawer composed INSIDE a scrollable column gets squeezed into the flow and scrolls away. Correct shape: gallery root is a Box(fillMaxSize); the scrollable content is one child and `if (showDrawer) ModalNavigationDrawer(...)` is a SIBLING overlay. Give the drawer an explicit panel surface (`Surface(Modifier.fillMaxHeight().width(300.dp))`) and open it with `rememberDrawerState(DrawerValue.Closed)` + `LaunchedEffect(Unit) { drawerState.open() }` (animate from closed, no instant pop).
- ExtendedFab bug: internal Surface/LiquidGlass layers used `fillMaxSize()`, which in a Column stretched the FAB to full width. Inner layers of a wrap-content component must be `matchParentSize()`.
- API gotchas hit this round: `TimePickerDialog` has a REQUIRED `title` parameter; `DrawerValue.Open` is the value name in material3 1.5 (not `Expanded`); `ModalNavigationDrawer`'s drawerContent should carry its own surface when it is a debug overlay.
- adb input testing lesson (important): `input swipe` can be too fast/coalesced for a Compose scrollable to register as a drag (a swipe that scrolled Settings did nothing in the gallery). Use stepped raw events instead: `input motionevent DOWN x y`, several `MOVE`s with small sleeps, then `UP`. Also `uiautomator dump` is unreliable on the Pixel (no output file) - prefer pixel measurement (PIL row-cluster scans), focus navigation (`keyevent 61` TAB scrolls focused items into view), and native-resolution crops over guessing from scaled previews.
- Long-gallery inspection trick: temporarily `wm density 170` (then `wm density reset`) fits ~2.5x more of a long scrollable per screenshot; always restore density afterwards.
- 177 tests pass; published v2.1.104 (sha256 7b0fbc22...), installed on Pixel.

## 2026-12-16 (continued) — Gallery tranche 4: tooltip, animated list delete, rolling number, glass card (FNB Studio 2.1.105)

- Tranche 4 verified rendering on the Pixel 9 at native density 420: stock TooltipBox/PlainTooltip (tooltip shown live by long-press), ListItem rows with animated delete (rememberDisplayedItems + animateFloatAsState alpha on graphicsLayer), RollingNumber + RevealText, GlassCardShell.
- adb input lesson (important): clicks can silently stop registering while long-press and drags keep working. `input tap` and even `motionevent DOWN; sleep 0.15; UP` did nothing, but `DOWN; sleep 1.2; UP` fired the tooltip's long-press and stepped motionevent drags still scrolled. Long-press fires on timeout while the pointer is still down, so it survives a lost UP; a click needs the UP. When clicks misbehave, verify interactions by long-press or keyboard focus+ENTER, and treat tap failures as an input-injection problem, not an app bug.
- Ruler overlays drawn with PIL onto native screenshots are the reliable way to locate controls; scaling-based estimates from previews were off by ~100 px twice. Row-cluster luminance scans also mislead when text is dim - draw gridlines and read coordinates off the full-res image.
- Long galleries at density 170 on this build stopped receiving taps entirely; always `wm density reset` before interaction testing.
- 177 tests pass; v2.1.105 published (sha256 21428872...), installed on Pixel.

## 2026-12-16 (continued) — Gallery tranche 5: loading indicators, shapes, app bars, snackbar, swipe, search (FNB Studio 2.1.106)

- Added and verified rendering on the Pixel 9: expressive `LoadingIndicator`/`ContainedLoadingIndicator`, a `MaterialShapes` row (Cookie9Sided, Clover4Leaf, Burst, Gem, Pill via `polygon.toShape()`), stock app bars (`TopAppBar` with actions + overflow menu, `CenterAlignedTopAppBar`, `BottomAppBar` with FAB slot), stock `Snackbar` through `SnackbarHost`, `SwipeToDismissBox`, and the `SearchBar` state API (`rememberSearchBarState`, `SearchBarDefaults.InputField(textFieldState = rememberTextFieldState(), searchBarState, onSearch)`, `ExpandedFullScreenSearchBar`).
- API gotchas hit this round: `SearchBarDefaults.InputField` names its first parameter `textFieldState`, not `state`; app bars inside an inset-padded scroll should get `windowInsets = WindowInsets(0,0,0,0)` to avoid double padding; the `SearchBar` composable renders only the collapsed bar, the expanded UI is a separate `ExpandedFullScreenSearchBar` composable you render while `state.currentValue != SearchBarValue.Collapsed`.
- Device input quirks observed again: adb-injected clicks were flaky across sessions while long-presses, TAB focus and stepped motionevent drags kept working; verify interactive components by long-press or keyboard when clicks misbehave. `input swipe` can be too fast for a Compose scrollable - use stepped `motionevent DOWN/MOVE/UP`.
- 177 tests pass; v2.1.106 published (sha256 01ab4b3f...), installed on Pixel.

## 2026-12-16 (continued) — Gallery tranche 6: core components (FNB Studio 2.1.107)

- Added: `ToggleButton` row (expressive toggle group - `ButtonGroup`'s content lambda is non-composable in material3 1.5, so ToggleButtons are demoed in a plain `Row` instead), stock `IconButton` / `FilledIconButton` / `FilledTonalIconButton` / `OutlinedIconButton`, `BadgedBox` with numbered + dot badges, `ExposedDropdownMenuBox` (`OutlinedTextField` anchor with `.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)` + `ExposedDropdownMenuDefaults.TrailingIcon` + `ExposedDropdownMenu` items), stock `AlertDialog` (icon, title, text, confirmButton, dismissButton), and `RichTooltip` (title + body) inside a `TooltipBox` with `TooltipDefaults.rememberRichTooltipPositionProvider()`.
- API gotchas hit this round: `ExposedDropdownMenu` is an extension on `ExposedDropdownMenuBoxScope` and needs `import androidx.compose.material3.ExposedDropdownMenu` (without it: "Unresolved reference"); `ToggleButton`'s content lambda requires a composable context, so it can't live inside `ButtonGroup`'s non-composable `ButtonGroupScope.() -> Unit` in this version; `Carousel` (HorizontalMultiBrowseCarousel etc.) and `PullToRefreshBox` are absent from material3 1.5.0 - grep the AAR classes.jar before promising them.
- Verification note: sections rendered in the gallery on the Pixel 9, but interactive checks (expanding the dropdown, opening the dialog) were blocked by flaky adb input injection (taps, swipes and motionevent drags intermittently not registering; `uiautomator dump` hung and was killed). When input injection dies mid-session, restart the app for a fresh input state, and fall back to source review + unit tests for interaction correctness.
- 177 tests pass; v2.1.107 published (sha256 7dac46a0...), installed on Pixel.

## 2026-12-16 (continued) — Gallery tranche 7: segmented buttons, more chips, stock progress, navigation rail, stock buttons (FNB Studio 2.1.108)

- Added: `SingleChoiceSegmentedButtonRow` / `MultiChoiceSegmentedButtonRow` with `SegmentedButton` + `SegmentedButtonDefaults.itemShape(index, count)`, `SuggestionChip` + `InputChip` (with `InputChipDefaults.AvatarSize` / `IconSize` avatar and trailing icon), stock `LinearProgressIndicator` / `CircularProgressIndicator` (determinate `progress = 0.6f` + indeterminate), `NavigationRail` + `NavigationRailItem`, and the stock `Button` family (`Button`, `FilledTonalButton`, `ElevatedButton`, `OutlinedButton`, `TextButton`).
- API gotchas hit this round: `SegmentedButton` is an extension on `SingleChoiceSegmentedButtonRowScope` / `MultiChoiceSegmentedButtonRowScope` (single choice takes `selected`/`onClick`, multi choice takes `checked`/`onCheckedChange`); `FloatingToolbar` classes exist in the material3 1.5.0 AAR but there is no public composable (only `rememberFloatingToolbarState`) - verify with `javap` on classes.jar before using an API that only appears in the sources.
- Verification workflow that worked: install APK, open the gallery (Settings scroll to bottom + 7 taps on version row), then capture a contact sheet of sequential 800ms swipes (`input swipe 540 1900 540 500 800`) - slow swipes register reliably on Compose scrollables where fast ones and motionevent drags die.
- 177 tests pass; v2.1.108 published (sha256 f724cc41...), installed on Pixel.

## 2026-12-16 (continued) — Gallery tranche 8: cards, navigation and dialogs (FNB Studio 2.1.109)

- Added: stock `Card` / `ElevatedCard` / `OutlinedCard`, `ShortNavigationBar` + `ShortNavigationBarItem`, `WideNavigationRail` + `WideNavigationRailItem` (`railExpanded = state.targetValue == WideNavigationRailValue.Expanded`), `HorizontalDivider` / `VerticalDivider`, `ExtendedFloatingActionButton`, and `BasicAlertDialog` (you supply the Surface + content).
- Naming gotcha: in material3 1.5 the bottom-bar item is `ShortNavigationBarItem` (the classic `NavigationBarItem` no longer exists as a public composable; `NavigationBar` itself still does). Always grep the full sources jar for `fun X(` before assuming a component exists.
- When adb input injection dies on a physical device (taps, TAB, D-pad and motionevent all ignored even after app restart), do NOT keep retrying: boot a headless AVD on the build VM (`emulator -avd Bloo17 -no-window -no-audio -gpu swiftshader_indirect`) and verify there. Emulator input is reliable, `uiautomator dump` works, and you can also do interactive checks (e.g. tap a button and confirm the dialog content appears in the second dump).
- Verify a tap target with a dump taken immediately before the tap; a swipe between dump and tap invalidates the coordinates.
- 177 tests pass; v2.1.109 published (sha256 14ee2990...), installed on Pixel.

## 2026-12-17 (continued) — Gallery tranche 9: material-free (BLOO) components + adaptive reflow (FNB Studio 2.1.110)

- Added to the gallery: an Adaptive layout panel (live `LayoutMode`, window dp, hinge posture, content cap, and a pane grid that reflows 1-2-3 columns), a `MetricTile` grid (2 columns from medium width up), `PressGrowBox` sharing an interaction source with `MorphButton`, Relative time + `UpdateBadged` dot, Legible text on glass (`legible()` with `LocalBackdropBand provides bandOf(color)`), and `MeterChartCard` on synthetic `Sample`s.
- The gallery root now reflows like the rest of the app: `Box(contentAlignment = TopCenter)` + `Column(Modifier.fillMaxHeight()...widthIn(max = adaptive.contentMaxWidth).fillMaxWidth())`. Do NOT chain `fillMaxSize().widthIn(max)`: fillMaxSize fixes min=max to the parent, so widthIn cannot shrink it. Use fillMaxHeight (or none) before widthIn, then fillMaxWidth inside.
- Test reflow as pure Kotlin instead of screenshots: `layoutModeForWidth` (600/840 breakpoints), `contentMaxWidthForWidth` (680/760/900/1040/1180 tiers), and derived `AdaptiveState` decisions (isWide, railExpanded, useTwoPaneLogs, useTwoPaneMeter, hinge promotion) are unit-testable without Compose - added `AdaptiveLayoutTest` (4 tests, suite now 181).
- On-device reflow checks: `wm density` / `wm size` do NOT recreate the activity when the manifest declares `configChanges` with density|screenSize|screenLayout|smallestScreenSize, so an open gallery reflows in place. Capture at 420 dpi (411dp compact), 240 dpi (720dp medium), 160 dpi (1080dp expanded) and e.g. 2560x1600 @240 for tablet, then `wm size reset` / `wm density reset`.
- uiautomator dump gotcha: attribute ORDER is not fixed, so one regex expecting text before content-desc before bounds silently matches nothing. Parse each `<node ...>` tag into a dict of attributes and read text/content-desc/bounds independently.
- Positioning a target section for a screenshot: scroll monotonically to the TOP first, then step DOWN (~300px swipes) and fine-tune (~200px) once the node is found. Scrolling to the end and back up with a narrow acceptance window can jump over the target between dumps.
- Shared emulator hygiene: when another app keeps grabbing the foreground, `pm disable-user --user 0 <pkg>` it for the session and re-enable it afterwards; verify `mCurrentFocus` before trusting any uiautomator dump.

## 2026-12-17 (continued) — Gallery tranche 10: remaining first-party components (FNB Studio 2.1.111)

- Added to the gallery: `StudioTopBar` (MediumFlexibleTopAppBar + actions), the real `StudioHorizontalFloatingBar` (destinations shrink from 4 to 3 on compact; from medium width the `StudioVerticalFloatingBar` is shown beside it in a 320dp-tall Row), `ShortcutsDialog` opened from the gallery, `Modifier.fadeSlideEntrance(delayMillis, entranceKey)` with a replay counter in the key, `Modifier.cascadeItem()` inside `CompositionLocalProvider(LocalCascade provides newCascade { progress })` animated with an `Animatable`, and `rememberTouchExplorationEnabled()` for a live screen-reader state row.
- Notes: `entranceKey` guards play-once per key per session (a global set), so a replay needs a NEW key (include a counter) rather than clearing state. `newCascade { ... }` must be `remember`ed, otherwise every recomposition creates a new Cascade and each `cascadeItem()` re-claims its index. The vertical floating bar needs bounded height (wrap in a Row with `Modifier.height(320.dp)`).
- Adaptive gallery root: `Box(contentAlignment = TopCenter)` + `Column(fillMaxHeight, widthIn(max = adaptive.contentMaxWidth), fillMaxWidth)` is the pattern that makes a whole screen fill phones and cap on tablets. Never `fillMaxSize().widthIn(max)` (fillMaxSize pins min=max to the parent).
- Emulator verification: at 420dpi (411dp compact) all sections render; at 240dpi (720dp medium) the horizontal bar shows 4 destinations and the wide rail expands. `wm density` changes reflow in place because the manifest handles density/screenSize config changes.
- 181 tests pass; v2.1.111 published (sha256 89a215cb...), installed on Pixel.

## 2026-12-17 (continued) — Gallery tranche 11: Tilt + Toasts pile (FNB Studio 2.1.112)

- Added to the gallery: a Tilt section (`rememberTilt(active = true)` + `CompositionLocalProvider(LocalTilt provides tilt)`, live x/y/hold readout, sheen/glint helpers, a pebble in `graphicsLayer { rotationX/rotationY }`) and a Toasts pile demo (`repeat(3) { onToast(...) }` through the app's real ToastHost: tap fans, hold pauses, long-press copies).
- `rememberTilt(active = false)` returns a zeroed state and stands the sensor listener down - gate it with the same power-tier/reduced-motion flags the root uses.
- Emulator reality check on the Bloo17/FnbCheck AVDs: `pm disable-user` does NOT stop an already-running process - always `am force-stop` the package right after disabling, otherwise its activity keeps stealing the foreground. And when `pm list packages` says "Can't find service: package", system_server has crashed: nothing else you do will stick until it restarts.
- uiautomator dumps can be STALE: a failed dump leaves the previous /sdcard/ui.xml in place, and pulling it silently matches old content forever. `rm -f /sdcard/ui.xml` before every dump and only trust files produced by a successful dump.

## 2026-12-18 (continued) — Gallery tranche 12: DeviceSheet + LiquidGlassSurface (FNB Studio 2.1.113)

- Added to the gallery: the real `DeviceSheet` opened from a section button with a fake `MeterUiState(scan = ScanState(devices = ...))` (FNB58, FNB48P, Headphones), and a standalone `LiquidGlassSurface` demo (a gradient Box with one `liquid = true` chip and one `liquid = false` flat-fallback chip).
- `DeviceSheet` needs a `MeterUiState` + six callbacks; on open it launches the BLE permission request when not granted, so pre-grant BLUETOOTH_SCAN/CONNECT (`adb shell pm grant`) if you want a clean screenshot.
- `LiquidGlassSurface` is public and self-contained: without a `hazeState` it still draws the veil + BLOO rim, so it makes a fine standalone demo over any colorful backdrop.
- Emulator war story (Bloo17/FnbCheck on VM 117): do NOT trust `uiautomator dump` output for scroll targeting - a failed dump leaves the old XML and you silently match stale content. Even with `rm -f /sdcard/ui.xml` before each dump and verified focus, section-position matching can land on the wrong screen; a plain swipe sweep + contact sheet is more reliable.
- `pm disable-user` does not stop a running app and can lose its effect when system_server restarts; if `pm list packages` answers "Can't find service: package", the guest system has crashed and every subsequent command is unreliable until it recovers.

## 2026-12-18 (continued) — JVM render tests: gallery screenshots at every size class (FNB Studio 2.1.113)

- Added `GalleryRenderTest`: it renders the real `ComponentsGalleryScreen` under `Fnb58Theme` with Robolectric + Compose UI test and saves a PNG of each new section at compact (411dp), medium (720dp), expanded (1080dp) and tablet (1706dp) - visual verification with no device or emulator.
- Deps: `testImplementation(platform(compose-bom))`, `androidx.compose.ui:ui-test-junit4`, `org.robolectric:robolectric`, `androidx.test:core`; `debugImplementation(androidx.compose.ui:ui-test-manifest)` (the ComponentActivity must be merged into the APP manifest - testImplementation is too late for Robolectric), plus `testOptions.unitTests.isIncludeAndroidResources = true`.
- `@RunWith(RobolectricTestRunner) @GraphicsMode(NATIVE) @Config(sdk=[35], qualifiers="w411dp-h891dp-mdpi")`; change size per test with `@Config(qualifiers="w1080dp-h900dp-mdpi")`. Robolectric only runs SDKs whose android-all jar it supports - SDK 36 failed with UnsupportedOperationException, 35 worked.
- The gallery never settles (indeterminate animations), so `mainClock.autoAdvance = false` and advance manually. Consequence: `performScrollTo()` refuses to run ("cannot scroll because mainClock.autoAdvance is false"), so scroll with `onRoot().performTouchInput { swipeUp() }` + `mainClock.advanceTimeBy(500)` until the target node's bounds are inside the viewport.
- `captureToImage().asAndroidBitmap()` gives real pixels in NATIVE mode; write them to `build/render/<size>/*.png`.

## 2026-12-18 (continued) — Render tests extended to every section + overflow assertion

- `GalleryRenderTest` now walks ALL 61 gallery section titles at all four size qualifiers (244 PNGs) and, after scrolling each section into view, walks the unmerged semantics tree asserting every node's `boundsInRoot` stays within the viewport width (tolerance 1px). That turns "reflows on every size" into a precise automated check instead of eyeballed contact sheets - all sections pass at 411/720/1080/1706dp.
- Interactive checks remain best-effort in Robolectric: the DeviceSheet's permission launcher restarts the composition (pre-grant with `Shadows.shadowOf(app).grantPermissions(...)`), dialog windows report as not displayed and cannot be captured to bitmaps. Hosting DeviceSheet directly and asserting its header text works.

## 2026-12-18 (continued) — Starter project: the component set proven to build outside FNB Studio

- Added `starter/`: a minimal Compose app (AGP 9.4.1 + built-in Kotlin, compose plugin only, no version catalog needed) that boots into the gallery. Its app module adds `../../components` as a `kotlin.srcDir` - one copy of every component in the repo, always the latest.
- Support code vendored from FNB Studio: `ui/theme/Theme.kt`, `data/Models.kt`, the `protocol/` package, `FnbDeviceCatalog.kt`, a split-out `MeterUiState.kt` (+ `hasBlePermissions`), all drawables and the Atkinson font.
- Package lesson: mixed package conventions across components/ (com.example.app vs com.lordreset.fnb58) break cross-file references when the whole set compiles together (185 errors). Restored the shipping layout (com.lordreset.fnb58.*) for every file - one coherent library. LiveUpdates (skill-only) normalized to the app root package so MainActivity/R resolve.
- Keep `namespace = com.lordreset.fnb58` (R + BuildConfig belong to it) but give the starter its own `applicationId = com.lordreset.starter`, otherwise it collides with the real app on install ("version downgrade"): relative manifest names resolve against the namespace, not the applicationId.
- `buildFeatures.buildConfig = true` is needed because DeviceSheet gates a demo card on `BuildConfig.DEBUG`.
- Included DeviceSheet's real dependencies rather than stubbing: it needs `MeterUiState`, `FnbModel`, `BuildConfig`, `R`.
- Verified: `:app:assembleDebug` BUILD SUCCESSFUL, `:app:testDebugUnitTest` 4/4, APK installs on the Pixel and the activity starts (process alive, no crash; visible screen blocked by the keyguard).

## 2026-12-18 (continued) — Expressive polish: motion scheme everywhere, all shapes + colors (FNB Studio 2.1.114)

- Motion: hand-rolled `spring(...)`/`tween(...)` specs in components are now `MaterialTheme.motionScheme.defaultSpatialSpec<T>()` / `fastSpatialSpec<T>()` / `fastEffectsSpec<T>()` / `defaultEffectsSpec<T>()` - the M3 Expressive motion scheme the theme already configures (`MotionScheme.expressive()`). Spatial for movement/shape, effects for color/alpha.
- `motionScheme` is `@Composable`: it CANNOT be called inside `transitionSpec`, `LaunchedEffect` or other non-composable lambdas. Hoist the specs into vals above the lambda.
- `animateContentSize` animates `IntSize`, not `Float`: use `defaultSpatialSpec<IntSize>()`.
- Gallery now demos ALL 35 `MaterialShapes` (named, FlowRow) and ALL 48 color roles of the live scheme as swatches; section cards use `MaterialTheme.shapes.largeIncreased`.
- Render-test lesson (big one): `performTouchInput { swipeUp() }` silently does NOT scroll the list under Robolectric with a held clock, and offscreen semantics nodes report an EMPTY rect (0,0,0,0) - a naive `top >= 0` visibility check passes instantly, so every "section" screenshot was really the gallery top. Fix: check `!bounds.isEmpty`, and scroll with the ScrollBy semantics action on the largest-area scrollable (`onAllNodes(hasScrollAction())[index].performSemanticsAction(SemanticsActions.ScrollBy)`). Accept the title anywhere in the upper viewport instead of requiring the whole section to fit, or the loop oscillates on tall sections.

## 2026-12-18 (continued) — Real module split: :core, :app, :gallery (FNB Studio 2.1.115)

- Split: `:core` (android library - all first-party components, theme, data models, protocol, drawables/fonts), `:app` (the real app; gallery removed), `:gallery` (the M3 test app: the 61-section gallery + its render tests, applicationId com.lordreset.fnb58.gallery).
- R classes: each module has its own R under its namespace. Set `android.nonTransitiveRClass=false` so the app keeps seeing library resources without touching hundreds of references; moved component files import the library's R explicitly (`import com.lordreset.fnb58.core.R`). Same for BuildConfig (`buildFeatures.buildConfig = true` in the library).
- Kotlin `internal` is module-private: any component API the app uses must be public once it lives in a library (same for tests - component tests move INTO the library module or the app test can no longer reach internals).
- Cross-module smart casts stop working ("public API property declared in different module"): assign to a local first (`val source = st.source ?: return`).
- A property with a private setter and an explicit `fun setClosing` clash at JVM level once public (`setClosing(Z)V` twice): rename the function (`updateClosing`).
- The skill's starter now uses namespace `com.lordreset.fnb58.core` so the vendored components' R imports resolve unchanged.

## 2026-12-18 (continued) — Render coverage: orientations and extremes

- GalleryRenderTest now runs 9 configurations: compact (411dp), medium (720dp), expanded (1080dp), tablet (1706dp), landscape phone (891x411), landscape tablet (1024x768), small phone (320dp), desktop (1920dp), plus the interactive device-sheet check - 61 sections each, every node asserted against the horizontal viewport, all green (190 tests total).
- Robolectric qualifiers set the window size per test: `@Config(qualifiers = "w320dp-h640dp-mdpi")` etc. `wm size`/`wm density` tricks are unnecessary in JVM tests - one config annotation per orientation/size.
- A `NoSuchFileException: .../binary/in-progress-results-generic.bin` from a test task is a stale-result artifact, not a test failure: `rm -rf <module>/build/test-results <module>/build/reports` and rerun.

## 2026-12-18 (continued) — Animate everything: scroll-triggered section entrances (FNB Studio 2.1.116)

- Pattern: `val LocalGalleryScroll = compositionLocalOf<ScrollState?> { null }`, provided around the scrollable content; each section does `derivedStateOf { scroll.value + scroll.viewportSize >= topPx }` and flips a one-way `appeared` flag, then `animateFloatAsState(..., motionScheme.defaultSpatialSpec())` drives alpha + translationY. Content y is measured ONCE at scroll 0 (`positionInWindow().y + scroll.value`) - measuring later would fold the scroll offset in.
- Compose APIs that are EXTENSION imports (easy to miss): `androidx.compose.ui.layout.positionInWindow`, `androidx.compose.animation.core.animateFloat` (on InfiniteTransition). A substring-based import guard (`if "animateFloat" not in s`) skips `animateFloat` when `animateFloatAsState` is already imported - check imports as a line list, not substrings.
- Brace counting to close an inserted block can eat the NEXT sibling's brace if the block was never closed in the first place: the first depth-0 close you meet may be the enclosing container's. Verify nesting (or count from the enclosing function and insert before its close).
- `motionScheme` specs stay unusable inside `transitionSpec`/`LaunchedEffect` - hoist them, always.
- Under the held test clock an entrance spring needs ~1.2s of advanceTimeBy before a capture is fully opaque; 600ms can capture a mid-fade frame.

## 2026-12-18 (continued) — Full stock-API coverage: 73 gallery sections (M3 test app)

- Inventory every public composable in the material3 AAR sources (`grep "^public fun" commonMain/.../*.kt`) and compare against the gallery section titles - that is how you find what is undemoed (bottom app bar, floating toolbars, FAB sizes, icon-toggle matrix, chip matrix, toggle-button variants, top app bar variants, tab variants, drawer variants, stock text fields, tri-state checkbox, drag handle).
- Render-test list order MUST match the on-screen section order: the scroll helper only steps in one direction once bounds go empty (an offscreen node reports an EMPTY rect, which carries no direction). Extract the titles in file order from the gallery source and paste them into the test.
- Acceptance window: requiring the title in the upper part of the viewport fails for the LAST section at max scroll (it can never move higher). Accept any fully visible title (`top in [0, height - 40]`).
- 73 sections x 9 configurations with the per-node overflow assertion: all green, 190 tests overall.

## 2026-12-18 (continued) — Remaining stock APIs + overlay interaction tests (83 sections)

- Added the last undemoed stock APIs: DockedSearchBar/TopSearchBar, loading indicators (LoadingIndicator/ContainedLoadingIndicator), SecureTextField (new TextFieldState API: `rememberTextFieldState`), VerticalSlider (construct `SliderState(value=...)` directly), ModalWideNavigationRail, grouped menu items (Selectable/CheckableDropdownMenuItem need `shapes`, DropdownMenuGroup needs `MenuGroupShapes`), BottomSheetScaffold, FlexibleBottomAppBar, DateRangePicker, Primary/SecondaryScrollableTabRow.
- Nested scrollables in the gallery's scroll column crash at measure time ("infinity maximum height"): any lazy grid (DateRangePicker) must be bounded in a fixed-height Box.
- Overlay interaction tests: host the overlay directly (`var open by remember`, `if (open) overlay { open = false }`), click the opener, advance the held clock ~1.5s, then check the expected text exists in the semantics tree. Dialog, ModalBottomSheet, DropdownMenu and ModalDrawerSheet all verified this way (dialogs cannot be bitmap-captured in Robolectric, but their content IS in the tree).
- Exact-parameter API drift: TopSearchBar takes NO content; DockedSearchBar DOES (trailing lambda); DropdownMenuGroup requires shapes. Check each signature in the sources before writing the demo.

## 2026-12-18 (continued) — Last stock APIs + tooltip/snackbar interaction tests (87 sections, 196 tests)

- Added: FloatingActionButtonMenu with FloatingActionButtonMenuItem (scope extension), ToggleFloatingActionButton, SegmentedListItem (trailing content lambda, NOT headlineContent - it follows ListItem's shape), Scrim bounded in a Box, ExpandedFullScreenSearchBar behind a button.
- Interaction tests now cover six overlays automatically: AlertDialog, ModalBottomSheet, DropdownMenu, ModalDrawerSheet, TooltipBox (long click via performTouchInput { longClick() }) and SnackbarHost (showSnackbar from a LaunchedEffect; clicking the action label flips the returned SnackbarResult). Dialogs cannot be bitmap-captured in Robolectric but their content is in the semantics tree.
- Section count is now 87; always regenerate the test's section list from the source (`re.findall(r'GallerySection\("([^"]+)"')`) instead of editing it by hand.

## 2026-12-18 (continued) — AppBarRow/AppBarColumn: the last undemoed API (88 sections)

- The AppBar DSL (`AppBarDsl.kt`): inside `AppBarRow { }` / `AppBarColumn { }` you declare items with `clickableItem(onClick, icon, label)`, `toggleableItem(checked, onCheckedChange, icon, label)` or `customItem(appbarContent, menuContent)`; overflow beyond `maxItemCount` goes into an automatic menu built from the labels.
- With that demoed, every public composable in the material3 1.5 sources is now represented in the gallery (88 sections), except internals and components with no public entry point.
- 9 configurations x 88 sections + 6 overlay interaction tests: all green.

## 2026-12-18 (continued) — Interaction tests for the remaining interactive components

- Added automated open/verify tests for: expanded full-screen search (must start `SearchBarValue.Expanded` - it renders nothing collapsed), segmented list item click, app bar `clickableItem`.
- Compose-test gotchas: overlay menu text can sit under `ClearAndSetSemantics` in the merged tree - query with `useUnmergedTree = true`. `assertIsOn/Off` reads the semantics ToggleableState, which lags the animation; assert the hoisted state variable the component drives instead.
- Two interactions resist the JVM harness: FloatingActionButtonMenu expand/collapse and ToggleFloatingActionButton checked state - semantics clicks and injected taps both fail to reach their handlers under Robolectric, so those stay manual-on-device checks. Honest split: 18 gallery tests automate what the harness can actually drive.
- Full-capture inspection at compact and tablet: all 88 sections render in sequence with content capped/centered on wide windows.

## 2026-12-18 (continued) — FAB-menu interactions confirmed un-automatable; all 9 size sheets inspected

- FloatingActionButtonMenu items wrap their content in ClearAndSetSemantics (no click action anywhere in the subtree) and injected taps never reach their pointer handlers under Robolectric; ToggleFloatingActionButton's onCheckedChange also never fires, even with a realistic down/advance/up press and a stepped clock. Both are manual-on-device checks; removed from the suite (18 gallery tests stay green).
- Inspected the full 88-section capture set at ALL nine configurations (compact, medium, expanded, tablet, landscape phone, landscape tablet, small phone 320dp, desktop 1920dp): every section renders in every size/orientation - one column on narrow windows, width-capped and centered on wide ones, no clipped or broken frames.

## 2026-12-18 (continued) — More automatable interactions: switch, checkbox, slider, text field

- These DO work under Robolectric: Switch and Checkbox via performClick (assert the callback's state), Slider via `performSemanticsAction(SemanticsActions.SetProgress) { it(0.8f) }`, StudioTextField via `performTextInput("hello")` (SetText semantics). Gallery suite is now 20 tests (9 size sweeps + 11 interactions), 201 tests overall.
- `isToggleable()` matches EVERY toggle in the tree - hosting two (switch + checkbox) fails with "found 2 nodes". Tag ambiguous nodes with `Modifier.testTag(...)` and use `onNodeWithTag`.
- `isSlider()` and `hasSetProgressAction()` do not exist in this compose-test version; tag the slider and drive SetProgress directly.

## 2026-12-18 (continued) — The two un-automatable interactions verified by hand on the Pixel

- With adb input working again, FloatingActionButtonMenu expand (Action one/two appear) and collapse (tap an item), plus ToggleFloatingActionButton checked state (record -> stop icon, square -> circle morph, dim -> bright container) were verified on the Pixel. The JVM harness cannot drive these; a real screen closes them.
- Reaching a target in a long gallery without uiautomator (it gets SIGKILLed on the device): scroll until the screenshot stops changing, then locate the control by COLOR BLOB DETECTION in the screenshot (filter pixels by the container color, group contiguous y-bands, tap the band's center). Eyeballed dp->px scaling was off by ~90px; pixel detection was exact.

## 2026-12-18 (continued) — One shared corner scale, BLOO-style (FNB Studio 2.1.117)

- Adopted Bloo's strongest pattern: ONE file owns every look-and-feel value (BlooValues.kt: BlooShape for corners, BlooSize for the corner steps, one spacing unit, one alpha scale, one motion list). The FNB equivalent is `StudioShape` in ui/theme/ShapeTokens.kt: a single `Base = 16.dp` and every corner is a named step derived from it (Hairline = Base/8 ... Max = Base*7/2, Pill = 50 percent).
- Replacing literals: map every `RoundedCornerShape(N.dp)` (and named corner params) to the token with the SAME value, so the refactor is visually identical while making the base the only knob. After the swap, `grep -rhoE "RoundedCornerShape\([0-9]"` should return nothing outside the token file.
- Concentric nesting (BLOO): card Large(24) > panel Standard(16) > tile Small(12), so an inner corner never bulges against its parent.
- Test the scale like BlooShapesTest: each token is a whole eighth of the base, tokens are strictly ordered, and the theme slots are monotonic - note the expressive order is large < largeIncreased < extraLarge < extraLargeIncreased < extraExtraLarge (largeIncreased is NOT above extraLarge).
- `RoundedCornerShape.topStart` is a CornerSize, not a Dp: resolve with `toPx(Size(1000f, 1000f), Density(1f))` in tests.

## 2026-12-18 (continued) — Content behind frosted top/bottom chrome

- Gallery restructured: the scrolling content is the HAZE SOURCE (`Modifier.hazeSource(haze)`) and the top bar (Back + title) and bottom bar (size-class readout + scroll-to-top TextButton) are `LiquidGlassSurface(shape = RectangleShape, hazeState = haze, tint = surface @ 0.72)` overlays aligned in the Box. Content keeps `statusBarsPadding`/`navigationBarsPadding` OFF itself (they move onto the bars) so it truly scrolls behind them, with top/bottom padding reserving the bar heights.
- This is the pattern for edge-to-edge chrome anywhere: source = content, chrome = glass surface over it; the bars' own insets belong to the bars.
- All 88 sections x 9 configurations still pass the overflow assertions with the chrome overlaid.

## 2026-12-18 (continued) — Owner direction: no fixed bars, floating FABs only

- SUPERSEDES the frosted top/bottom chrome entry above: fixed bars are banned ("fixed in place... gross, only FABS"). The gallery keeps its header inside the scroll and adds a floating glass FAB (scroll-to-top) that only exists once scrolled (`AnimatedVisibility(galleryScroll.value > 0)`), aligned BottomEnd with navigationBarsPadding. Content stays the haze source so the FAB is real glass over it.
- Rule for future apps: chrome floats (FAB/glass pill), it never docks to an edge.

## 2026-12-18 (continued) — Edge-to-edge is a requirement

- The scroll container must span the WHOLE screen (`.fillMaxSize().verticalScroll(state)` first) and the system-bar insets become CONTENT PADDING INSIDE the scroll (`.statusBarsPadding().navigationBarsPadding()` AFTER verticalScroll). Putting them before verticalScroll insets the viewport instead, which is not edge-to-edge.
- `enableEdgeToEdge()` in the activity is necessary but not sufficient - the first composable must actually draw under the bars.
- Floating elements (the glass FAB) still carry `navigationBarsPadding()` themselves so they stay clear of the gesture bar.
- Verified on the Pixel: content visibly passes under the status bar icons while scrolling.

## 2026-12-18 (continued) — Use-case component batch (FNB Studio 2.1.118)

- Seven new components covering the non-primitive needs of a real app: `EmptyState`/`ErrorState` (expressive-shape icon holder + action), `SettingsGroup`/`SettingRow`, `MessageBubble` (tail corner points at the sender), `StudioTable`/`TableColumn` (numeric columns right-aligned with tabular figures, one-line ellipsized cells), `StepIndicator` (labels never squeeze the row - the label lives under the discs), `TagEditor` (comma/enter commit, case-insensitive dedupe that keeps the typed case) and `Gauge`/`Sparkline` (arc fraction read from a State INSIDE the draw scope, so animation frames invalidate draw, not composition).
- Write the pure logic as top-level functions (`normalizedTags`, `gaugeSweep`, `sparklinePoints`, `stepPhase`) so it is unit-tested without Compose - a component's math should never need a renderer.
- Gallery is now 95 sections; the render suite regenerates its section list from the source order each time, so new sections are covered automatically.

## 2026-12-18 (continued) — Second use-case batch (FNB Studio 2.1.119)

- Added InlineNotice (tone enum -> container/content/icon triple), StatCard (delta arrow rotated for direction, tabular value), QuantityStepper, PinInput (hidden BasicTextField drives the boxes so paste/autofill work), RatingStars, MediaPlayerBar, OnboardingPager (foundation HorizontalPager + widening dots) and CodeBlock (horizontalScroll so code never wraps).
- Missing glyphs are vector drawables in :core (ic_play, ic_pause, ic_star) - do not fake icons with unicode text.
- `RowScope.weight` is a scope member, not an import: `import androidx.compose.foundation.layout.weight` fails with "internal in file". Use it inside Row/Column scope only.
- A pager advance from a button needs `rememberCoroutineScope()`, not `MainScope()`.
- Gallery 103 sections, 211 tests (pure logic: quantity clamp, PIN sanitization, rating fraction).

## 2026-12-18 (continued) — Map + popup experience and acrylic system bars (FNB Studio 2.1.120)

- StudioMap: procedural map (street grid from pan/zoom modulo spacing, deterministic blocks, river bezier) with `rememberTransformableState` for pan/pinch, markers positioned via `Modifier.offset { }` (layout-phase reads only), glass zoom/recenter controls, and an `AnimatedVisibility` popup card aligned BottomCenter that slides in when a marker is picked. Projection math is a pure function (`mapScreenPosition`) and unit-tested.
- `Modifier.offset { }` has no access to the parent's size: track it with `onSizeChanged` into state and read that in the lambda.
- Acrylic behind the system bars: since content is edge-to-edge, overlay thin `LiquidGlassSurface` strips whose height is the status/navigation inset and whose haze source is the scrolling content - transparent bars, real blur beneath. This is explicitly wanted (unlike docked UI bars, which stay banned).
- CalendarHeatmap intensity buckets (`heatLevel`) and avatar initials (`avatarInitials`) are pure and tested.

## 2026-12-18 (continued) — Measured performance evidence: recomposition counting

- Performance claim turned into a test (`mapInteractionsDoNotRecompose`): a counter incremented inside a composable scope proves the method (a control state read in that scope recomposes it), then driving StudioMap's zoom buttons leaves the counter unchanged - pan/zoom really live in draw/layout-phase reads.
- Two traps learned the hard way: (1) a state read inside a nested lambda (Column content, button content) only recomposes that lambda - put both the counter and the read in the SAME scope; (2) under `mainClock.autoAdvance = false`, callbacks fire but RECOMPOSITION FRAMES NEVER RUN - interaction tests with a held clock only ever assert callback state, never the UI. Use the normal advancing clock (plus waitForIdle) whenever the content has no endless animation.

## 2026-12-18 (continued) — Map popup interaction test

- StudioMap markers now carry a `contentDescription` (their label) and a `clickable(onClickLabel = ...)`: accessible AND testable by name. The popup itself is covered by `mapPopupOpensAndCloses` (tap marker -> card appears -> close -> gone), run with the normal advancing clock.
- A custom Canvas surface gets no semantics for free - every interactive child drawn over it must declare its own role/label.

## 2026-12-18 (continued) — Gallery jank fix: LazyColumn, measured on device

- A gallery of 107 sections in a plain Column(verticalScroll) composes and lays out ALL of it up front: on a Pixel 9 that was 42.09% janky frames with a 30ms median frame. Converting to LazyColumn (sections as keyed items, dialogs/sheets hosted outside the lazy scope) gave 3.25% janky and 7ms median with the same scroll pattern - measure with `adb shell dumpsys gfxinfo <pkg> reset` then read the percentiles after driving the scroll.
- In a LazyColumn body only item {}/items() calls are allowed - plain composables (a header Row, a Spacer, an if(showDialog){...}) do not compile there. Move overlays next to the list (inside the Box) and wrap inline UI in item {}.
- Offscreen lazy items do not exist in the semantics tree, so an ordered section-list scroll test still works (scroll until the title appears), but any "read bounds of offscreen node" trick does not.

## 2026-12-18 (continued) — Transparent system bars with pure mild blur

- The acrylic strips are NOT a glass surface: `LiquidGlassSurface` draws a veil + rim + sheen, which reads as a tinted band. For a completely transparent bar, use the no-veil blur path directly: `Modifier.hazeBlur(input = HazeInput.Backdrop(haze), style = HazeBlurStyle { blurRadius(6.dp); noiseFactor(0f) }, performanceMode = HazePerformanceMode.Performance)`.
- Bound it exactly to the bars: `height(WindowInsets.statusBars.asPaddingValues().calculateTopPadding())` (and navigationBars for the gesture bar), aligned TopCenter/BottomCenter inside the root Box - an overlay reserves no space, so nothing else moves.
- 6dp blur is "mild" (the floating glass uses 8dp): enough to soften text passing under, not enough to read as a panel.

## 2026-12-18 (continued) — Blur strips need a soft edge, not a hard cut

- A haze blur bounded to the system-bar height ends in a visible hard line where the blur stops (half a glyph sharp, half smeared). Mask the strip: `graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }` then `drawWithContent { drawContent(); drawRect(Brush.verticalGradient(0f to Black, .6f to Black, 1f to Transparent), blendMode = BlendMode.DstIn) }` - opaque over the bar, fading to nothing at the inner edge. The Offscreen strategy is required or DstIn blends against the whole window, not the strip.
- Bottom strip uses the reversed gradient (transparent at the top edge, opaque at the bottom).

## 2026-12-18 (continued) — Content must scroll BEHIND the blur strips

- `statusBarsPadding()`/`navigationBarsPadding()` as MODIFIERS on the scroll container inset the whole viewport, so nothing ever passes under the system bars and a blur strip over them blurs empty background. For content-behind-bars: no modifier insets - put the bar heights into the list's `contentPadding` (top = status + gutter, bottom = nav + gutter) instead. Scrolled content then flows under the bars while the first/last rows stay readable.

## 2026-12-18 (continued) — ProgressiveBlur: depth, not a pane

- `ProgressiveBlur` (core/ui/components) stacks haze layers: each layer i has a LARGER radius but a SHORTER reach, drawn weakest-first so the strongest blur ends up on top at the edge. Each layer is masked with a vertical gradient (DstIn over an Offscreen-composited layer), so the blur strength itself ramps down inward - a real progressive blur, unlike a single uniform blur with an alpha fade.
- The bottom blur is a pill (`CircleShape`, ~220dp wide, navInset tall) aligned BottomCenter: acrylic around the gesture bar only, not the whole width.
- `matchParentSize` is a BoxScope member (no import); `RectangleShape` lives in androidx.compose.ui.graphics, not foundation.shape.

## 2026-12-18 (continued) — ProgressiveBlur: make the ramp actually read

- Four layers at 24dp peak (radii 6/12/18/24dp) with a smoothstep-style mask (full strength for the first ~30% of each layer's reach, then eased out) reads as one continuous depth gradient. Too few layers / too small a peak / linear masks look like a flat pane with a fade, which is not progressive blur.
- In a dark theme over dark content the effect is inherently subtle - judge it by the sharp-to-smeared transition on a crossing card, not by the bar area alone.

## 2026-12-18 (continued) — Fuzzy edges: feather both axes

- A blur masked only along the gradient axis still ends on a hard outline at the shape's sides (visible as a clipped pane around a pill). Add a second DstIn pass with a horizontal gradient (transparent at the ends) when the shape is not full-width - now the blur melts into sharp content on every side.
- Peak radius matters: 24-28dp at the edge is what makes the edge read as fuzzy; 8-16dp reads as "slightly soft".

## 2026-12-18 (continued) — A short blur area cannot show a ramp

- A progressive blur needs room: a 36dp strip squeezed four layers into a few pixels and read as a sharp edge. Give it ~50-60dp (`navInset + 32dp`) and it becomes a soft feathered oval.
- Also feather the cross axis (horizontal gradient) on non-full-width shapes, or the blur visibly stops on the shape's outline.

## 2026-12-18 (continued) — ProgressiveBlur rebuilt from scratch

- New algorithm: N layers that each blur at a DIFFERENT radius (full at the edge, stepping down inward), drawn weakest-and-tallest first so the strongest sits on top at the edge, each fading at its inner boundary. Fading one uniform blur with alpha only lets sharp content through - strength must vary per layer for a real depth gradient.
- Edge hold matters: an early fade reads as "slightly soft"; keep the layer opaque for ~half its reach before easing out.
- Stripes at the screen edge were blurred CONTENT (rows under the bar), not rendering artifacts - crop and look before "fixing" an artifact that is not one.

## 2026-12-18 (continued) — Acrylic blur, final: single pass beats stacking

- Stacking several masked haze blurs looks muddy: each layer's alpha lets sharp content through and the layers wash each other out. ONE full-quality blur pass with a long eased gradient mask (opaque across the bar, falling off over ~40dp more) is the acrylic that reads right.
- Give the blur area more height than the bar itself; a strip exactly as tall as the bar has no room for a ramp and reads as a hard smear no matter the mask.
- Drop `performanceMode = Performance` when you care how it looks - it trades blur quality for speed.

## 2026-12-18 (continued) — ProgressiveBlur: opaque slices, hard outside soft inside

- Owner spec: a THIN piece at the top (exactly the status bar), the bottom just behind the gesture bar, hard blur at the screen edge easing to soft inward, progressive.
- Implementation: N overlapping slices, slice i at radius maxBlur*(1-i/N), each drawn FULLY blurred and opaque across its slice, feathering ONLY at the seams (one gradient stop pair per slice). Opaque slices avoid the mud of alpha-faded stacked blurs.
- Keep the strips thin when asked - a taller blur area is only for cases where the ramp needs room; the owner prefers bar-height strips.

## 2026-12-18 (continued) — The blur converged: one moderate pass

- Final form after many iterations: a single 8dp blur over exactly the bar's own height, held across it and released only in the last quarter at the inner boundary. No bands, no tints, no taller area.
- Inside a bar-height strip a multi-band progressive ramp cannot read as a gradient - it compresses into a halo or a smear. Progressive layering belongs on areas tall enough to show a ramp; behind a system bar, restraint wins.

## 2026-12-19 — OpenCode Android: custom-to-standard remakes + per-server channels

- Scripted branch deletions (dual-skin cleanup) mis-cut braces twice when an
  else-block's lambda close shared the `if` indent: always re-read the edited
  region and let the module suite judge. Generic transforms must classify
  return-pattern vs if/else per site.
- Syncing to a build VM without `--delete` leaves deleted files behind to
  shadow their replacements (duplicate-definition compile errors in files
  that no longer exist locally). Always rsync with `--delete` (excludes for
  build dirs/local.properties are protected from deletion).
- Reading `MaterialTheme.motionScheme` inside `remember {}` fails to compile
  (not a composable context) — capture specs in the composable body and pass
  them into controllers.
- Per-server notification channels: id `<kind>:<sanitized persistenceID>`
  (persistence IDs contain URLs — sanitize to `[A-Za-z0-9_-]`), name
  `"<server> • <kind>"`, importance from the kind's base channel, base channel
  kept as fallback. `createNotificationChannel` on an existing id updates the
  name but not importance — set importance right the first time.
- Version-per-push: derive from max(release tags, git tags) + 1, or a deleted
  release / failed publish reissues a colliding number. Publish signed
  releases only; never upload the debug APK as a release.

## 2026-12-19 — When NOT to replace a custom recognizer with anchoredDraggable

- Evaluated replacing OpenCode's drawer `DirectionalPan` (Initial-pass
  watcher + `DrawerSpring` settle) with Foundation `anchoredDraggable`.
  Blockers with no stock equivalent: touch-point region arbitration
  (registered layout regions for drawer/list/card, exclusion zones for
  controls that own sideways drags, text-selection handle claims,
  horizontal-scroller ownership at the touch point, leading-edge width),
  hold-yield (a long-press drag that already began keeps the touch),
  a second gesture on the same surface (rightward drag on the open list
  reveals row times instead of moving the card), and settle semantics
  pinned by tests (arrival event within 1dp for haptics, hard stop at
  the edge on flicks, velocity-preserved retarget).
- `AnchoredDraggableState` also needs a Compose frame clock to animate,
  which JVM unit tests driving the physics directly do not have; the
  swap would delete ~1200 lines of pinned gesture coverage for a
  behavior regression risk on the app's primary navigation gesture.
- Rule: convert springs/colors/geometry to the motion scheme freely
  (done), but keep recognizers whose decision table is the product.
  Document the decision table as pure functions so it stays testable.

## 2026-12-23 (continued) — Test app becomes an app; more components; the shared folder grows foreign files

- Gallery app shell: a segmented FAB (All / Stock / Custom / Settings) plus a real Settings page that drives the theme (AppSettings hoisted in GalleryActivity). Section style is classified by title marker (`(BLOO` = custom) with a pure, tested function. A local function inside the LazyColumn body can call `item {}` - it captures the LazyListScope receiver - which is how 100+ call sites got filtered without touching each one.
- New core components: DonutChart/BarChart (tested normalization), AvatarStack, FileRow, DetailRows, Breadcrumbs, ChecklistRow, PasswordStrength (tested score), ChatInputBar, ExpandableCard.
- components/ is shared across projects now (GlassWidgets and wear exports land here too): the starter must scope its srcDir with a fileTree(include/exclude) for widget/wear/orphaned files instead of assuming every file compiles in a phone app. Add real artifacts (material-icons-core) rather than excluding a file whose only need is a dependency.

## 2026-12-23 (continued) — Feed/live/palette batch (FNB Studio 2.1.123)

- New: NotificationRow, ProductRow, PollOption (pollFractions tested), ProfileStats, LiveDot, Waveform (waveLevel pure + tested; phase read in the draw scope), DateNavigator (shiftIsoDate tested across month/leap boundaries), CommandPalette (filterCommands tested: title, hint and keywords, case-insensitive) + KeyCap/KeyCapRow.
- CommandPalette is deliberately NOT a Dialog window: it lives in the app composition with a scrim, so it can animate with the app and be tested in the semantics tree.
- Test-list regeneration bug: after renaming call sites (GallerySection -> gallerySection) the regex matched only the old name and the sweep silently shrank to 11 sections while still passing. Always assert the generated list's size against the source and match every call form (`[gG]allerySection\("`).

## 2026-12-23 (continued) — Commerce/auth/input/timer batch (FNB Studio 2.1.124)

- New: PlanCard, OrderSummary (orderTotal/formatCents tested), SignInForm + PermissionCard (isPlausibleEmail tested: exactly one @, a dot in the domain, nothing empty), NumberPad (appendDigit/backspace tested - digits only, capped), ColorSwatchPicker, TimerDisplay (formatElapsed tested incl. hours and negatives), CardCarousel (foundation pager with contentPadding peek).
- A local @Composable fun inside another composable (the dial-pad key) is fine; keep it small and non-restartable-heavy.
- Validation in the field itself (isError + supportingText) reads better than a banner under a form - the SignInForm pattern.

## 2026-12-23 (continued) — Interaction batch (FNB Studio 2.1.125)

- New: HoldToConfirmButton (a hold, not a tap, for destructive actions; fill fraction read in graphicsLayer so frames never recompose; holdFraction tested), SuccessCheck (draw-phase check), SegmentedProgress (segmentShares tested), SelectionActionBar, PhotoGrid, CallControls, TicketCard (dashed tear line via PathEffect).
- `matchParentSize` is a BoxScope member - importing it is an error ("Unresolved reference").
- Missing glyphs are new vector drawables in :core (ic_mic, ic_videocam) - never reuse a semantically wrong icon just because it exists.

## 2026-12-23 (continued) — List/social/feedback batch (FNB Studio 2.1.126)

- New: StickyHeaderList, CollapsiblePanel (animated rail width + faded content), VoteRow (voteScore/formatCompactCount tested), ShareRow, CopyableValue, TypingIndicator (phase read in draw scope), LoadingButton (Crossfade label <-> spinner).
- `stickyHeader` in this Compose version is a MEMBER of LazyListScope (no import); the only sticky classes in the AAR are internal placement machinery - if `import androidx.compose.foundation.lazy.stickyHeader` fails, drop the import and call it directly.
- `Column(...)`'s first positional parameter is `modifier`, not `verticalArrangement` - `Column(Arrangement.spacedBy(6.dp))` is a type error.

## 2026-12-23 (continued) — Comparison/nav/overlay batch (FNB Studio 2.1.127)

- New: ComparisonTable (boolean feature matrix), SectionHeaderWithAction, ReactionRow (reactionTotal tested), AvatarWithPresence, SwipeTabs (TabRow + HorizontalPager kept in sync - the tab follows the swipe because selectedTabIndex reads pager.currentPage), ProgressDialog, UpdateCard and SearchHighlightText.
- highlightRanges: case-insensitive, all occurrences, advancing by the query length (non-overlapping). The pure range list and the AnnotatedString builder are tested separately from the composable - text styling is exactly the kind of logic that belongs in unit tests.
- Writing the expected values is where the bugs were: "abc abc"/"abc" has TWO matches, "aaaa"/"aa" gives [0..2),[2..4) - count them before asserting.

## 2026-12-23 (continued) — Chat/transfer/nav batch (FNB Studio 2.1.128)

- New: ChatListRow (clampUnread tested: capped "99+", never negative), ReplyPreview, DownloadRow, SyncStatusRow (syncStateLabel tested for every state), StoryRow, PillTabs, CollapsingHeroHeader (heroTitleSp tested and clamped), CountdownChip (countdownText tested, reuses formatElapsed).
- The recurring `NoSuchFileException: .../binary/in-progress-results-generic.bin` from a test task is stale Gradle output, not a failure: `rm -rf <module>/build/test-results <module>/build/reports` and rerun.

## 2026-12-23 (continued) — Port sweep result + reconnect docs

- Full sweep (ports 1-65535) of the Pixel with the adb CNXN-signature probe found NO listener: wireless debugging is off or unpaired at the device. A sweep can find an open adb port but cannot enable one - the device has to advertise it.
- SKILL.md gained section 15 "Reconnecting a lost Android device": try the legacy 5555, sweep with the protocol signature (six-uint32 header!), then ask the user for USB or the Wireless-debugging port + pairing code. Never guess pairing codes, never widen the sweep to other hosts.

## 2026-12-23 (continued) — Central adb host is the VM

- The VM's adb server holds the Pixel's wireless-debugging connection (random port, e.g. 192.168.86.36:44815; two emulators also run there). The hub's adb cannot reach the device - install from the VM: `ssh vm`, `adb devices`, `adb -s <ip>:<port> install -r ...`.
- Verified: app 2.1.128 and the latest gallery installed from the VM onto the Pixel and the gallery ran on screen.

## 2026-12-23 (continued) — App FAB: stock FloatingActionButtonMenu, not a custom glass stack

- Replaced the hand-rolled segment stack (AnimatedVisibility + one LiquidGlassSurface per segment) with the stock expressive `FloatingActionButtonMenu` + `FloatingActionButtonMenuItem`: a real component, correct expand/collapse animation, and ONE glass surface (the button) instead of several overlapping haze consumers - the overlap is what reads as "glitchy glass".
- JVM interaction tests now pin the app FAB: opens (segments appear), closes, and nothing (palette/dialog/sheet/menu) exists on screen without a user action - 25 gallery tests.
- Emulator loop blocked this session: both AVDs sit on a keyguard that `locksettings set-disabled`, keyevent 82, dismiss-keyguard and swipes did not clear; the Pixel's wireless connection was absent from the VM. Live visual checking needs an unlocked device.

## 2026-12-23 (continued) — Media/UI/pager batch (FNB Studio 2.1.129)

- New: LanguageRow, InlineEditRow, CameraViewfinder (corner brackets via drawBehind), AudioMessageBubble (reuses Waveform + formatElapsed), VideoCard, PullQuote, EmojiPicker, Pagination.
- paginationWindow is the classic page-window algorithm (first and last always shown, -1 for a gap, window centred on the current page, clamped) and is fully unit-tested - pagination bugs are always off-by-one bugs in that function.
- Loop variables shadow outer state: `forEachIndexed { index, (language, native) -> ... language == index }` compared a String to an Int and `this.language` pointed at the BoxScope, not the remembered state. Rename the state (`languageIndex`) instead of qualifying.

## 2026-12-23 (continued) — Settings/nav/media batch (FNB Studio 2.1.130)

- New: SearchableSettings (filterSettings tested: title + subtitle, case-insensitive, order kept), ToggleRowGroup, VerticalStepper, TableOfContents, MediaThumbnailStrip, TagCloud, AvatarUpload (+ ic_photo_camera).
- Keep test assertions simple and honest: a convoluted combined-query expectation is worse than two plain ones - it hides which behavior is actually pinned.

## 2026-12-23 (continued) — Patterns/diff/rating batch (FNB Studio 2.1.131)

- New: BannerCarousel (auto-advance keyed on settledPage so a manual swipe resets the dwell; skipped under reduced motion), SearchHistory (searchHistoryAdd tested: trim, case-insensitive dedupe, newest-first cap), SuccessScreen, DiffBlock (diffCounts tested), RatingSummary, SegmentedRing, WaveDivider (cubic path in drawBehind).
- Again the expected values, not the code, were the bugs: searchHistoryAdd([2,1], "3", max=2) is [3,2] - think "insert, then cap", not "cap, then insert".

## 2026-12-23 (continued) — Calendar/wallet/celebration batch (FNB Studio 2.1.132)

- New: WeekStrip + CalendarMonth (monthCells and weekDates tested: Monday-first grid, leap February, week boundaries), HabitRow, WalletCard, ImagePager, Confetti (confettiParticle tested - a stable per-index hash keeps each piece in its lane and the phase is read in the draw scope).
- Calendar math is java.time on purpose (LocalDate/YearMonth): no hand-rolled day arithmetic, and the pure functions are trivially testable.
