# Shared components

Vendor-copy these into your app. They are the exact files shipping in FNB Studio
(all packages are `com.lordreset.fnb58.*` - rename the namespace to your app id,
or keep it and only change the `applicationId`). The `starter/` project next to
this folder compiles them all.
This table is a highlights index, not exhaustive — see SKILL.md sections
3/6/9/10 for the full component notes (cascade, sliders, toasts, dialogs,
diagnostics, frame governor, floating bar assembly).

| File | What | App-side wiring |
|---|---|---|
| `LiquidGlass.kt` | BLOO-style liquid glass: `GlassBackdrop` (Haze source fields), `LiquidGlassSurface`, `Modifier.liquidGlassEffect(...)` (clarity-1.0 clear profile) | Deps: `dev.chrisbanes.haze:haze:2.0.0`, `haze-blur`, `haze-glass`. Gate: API 31+, Settings toggle; blur-first until the optics shader compiles (no material flash), live through transitions (no freeze). |
| `FloatingBar.kt` + `PrimaryFab.kt` | Modular floating bar: `BarMetrics` tokens (horizontal pill height == FAB 56dp; vertical pill is ONE surface containing buttons + FAB), separate glass pill surface + FAB disc horizontally (never rim the whole toolbar bounds — the border slices behind the FAB slot), destinations with press-scale + focus rings; FAB pair/record/stop states, extended FAB, recording pulse over the glass | Deps: LiquidGlass.kt. Glass on = clear pill + FAB in every power tier; off = material pill + vibrant FAB, same geometry. |
| `StudioTextField.kt` | Stadium-shaped outlined text field (M3 Expressive), one component for every labeled input | — |
| `RollingNumber.kt` | Per-character rolling digits for live readouts (reduced-motion plain swap) | — |
| `ComponentsGalleryScreen.kt` | Live gallery screen exercising EVERY component in this folder, in 61 sections from stock material3 to the first-party BLOO set (buttons, FABs, chips, sliders, fields, progress, badges, cards, rails, adaptive layout, tilt, toasts, device sheet, liquid glass) — include behind a debug flag or 7-tap version easter egg to eyeball a new app's theme/components before building screens | Deps: most files in this folder |
| `MetricTile.kt` | Live-reading stat tile (icon/label, tabular value+unit, footnote); pure `metricTileColors` (alert outranks tint, tinted values contrast-guarded) | Deps: ReadableText.kt (`readableOn`/`bandOf`), theme tile shapes. |
| `UpdateChecker.kt` | GitHub Releases self-update: semver compare, 24h gate + snooze (stamp-on-failure), Play-installer detection, download with progress, FileProvider install | Set `REPO` + `APK_ASSET_NAME`. Manifest: INTERNET + REQUEST_INSTALL_PACKAGES + FileProvider with `cache-path "updates/"`. Publish with `gh release create vX.Y.Z <APK>`. |
| `AdaptiveLayout.kt` | WindowSizeClass breakpoints, fold `Posture` hinge distillation, `contentMaxWidthForWidth` tiers (680→1180dp) | — |
| `KeyboardShortcuts.kt` | Root `onPreviewKeyEvent` handler (digits/Alt tabs, Ctrl+P/L/E, Ctrl+/, Esc) with tracked Ctrl/Alt state; pair with an Activity-level fallback in your MainActivity |
| `DeviceSheet.kt` | The pairing sheet: BLE permission flow, connected card, USB devices card, nearby-meter list (FNB badge, signal bars), search filter, demo-connect row | Deps: MeterUiState / ScanState / DiscoveredUserDevice models, MorphButton, GlassSheetShell. Uses `LocalDialogHost` when present. |
| `MeterChart.kt` | Live trend chart card: metric chips (power/voltage/current/temp), window selector (30s..all), tap-drag selection with per-series stats, tick labels, downsample + visible-window helpers | Deps: `Sample` model, MaterialShapes/theme. Pure helpers (`visibleSamples`, `buildSelection`) are unit-testable. |
| `StudioTopBar.kt` | `MediumFlexibleTopAppBar` with revealed title/subtitle and a actions slot | Deps: RevealText.kt, material3 1.5+ (MediumFlexibleTopAppBar). |
 — |

Floating-element rule: liquid glass is for floating chrome only (the bar
pill + FAB assembly). Content cards stay flat M3 surfaces. It is always
optional (Settings toggle) and inert below Android 12.
