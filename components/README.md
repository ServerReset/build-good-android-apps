# Shared components

Vendor-copy these into your app (change the `package` line + the marked
constants). They are the exact files shipping in FNB Studio, generalized.

| File | What | App-side wiring |
|---|---|---|
| `LiquidGlass.kt` | BLOO-style liquid glass: `GlassBackdrop` (Haze source fields), `LiquidGlassSurface`, `Modifier.liquidGlassEffect(...)` for applying the effect to a floating toolbar's own modifier | Deps: `dev.chrisbanes.haze:haze:2.0.0`, `haze-blur`, `haze-glass`. Gate: API 31+, Settings toggle, **enable only after first frame settles** (see SKILL.md §10 — shader compile can ANR on software renderers). Backdrop sources only in the bar zones, not full-window. |
| `UpdateChecker.kt` | GitHub Releases self-update: semver compare, 24h gate + snooze (stamp-on-failure), Play-installer detection, download with progress, FileProvider install | Set `REPO` + `APK_ASSET_NAME`. Manifest: INTERNET + REQUEST_INSTALL_PACKAGES + FileProvider with `cache-path "updates/"`. Publish with `gh release create vX.Y.Z <APK>`. |

Floating-element rule: liquid glass is for floating chrome only (bars,
pills, FAB-adjacent surfaces). Content cards stay flat M3 surfaces.
It is always optional (Settings toggle) and inert below Android 12.
| `FloatingGlassBar.kt` | `Modifier.floatingGlass(hazeState, shape)` + transparent vibrant toolbar colours — the floating-element-only application pattern (effect on the toolbar's own modifier, never a wrapper Box, never content cards) |
| `AdaptiveLayout.kt` | WindowSizeClass breakpoints, fold `Posture` hinge distillation, `contentMaxWidthForWidth` tiers (680→1180dp) |
| `KeyboardShortcuts.kt` | Root `onPreviewKeyEvent` handler (digits/Alt tabs, Ctrl+P/L/E, Ctrl+/, Esc) with tracked Ctrl/Alt state; pair with an Activity-level fallback in your MainActivity |
| `FloatingGlassBar.kt` | `GlassSheetBar` (one BLOO-style glass sheet: destinations + divider + primary inside), `GlassSheetDestination`, `GlassSheetPrimary` — use when glass is on; the real M3 `HorizontalFloatingToolbar`/`VerticalFloatingToolbar` + vibrant FAB when off |
