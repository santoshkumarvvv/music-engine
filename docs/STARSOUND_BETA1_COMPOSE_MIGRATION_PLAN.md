# StarSound beta1 → Mikasa Compose migration plan

Reference: StarSound tag `v0.1.0-beta1` (commit `c836dc6c`).
Target: Mikasa `main`, package `com.mikasa.music`, XML theme `@style/Theme.Mikasa`
(already applied in `AndroidManifest.xml`; Compose root is `IrideTheme` in
`ui/theme/Theme.kt`).

> License note: StarSound (and the Metrolist/Iride lineage) is GPL-3.0.
> Porting UI code is permitted under GPL-3.0 **provided** the license text and
> existing copyright notices are kept. Mikasa now ships a `LICENSE` file.
> Rebranding the visible app name/strings is fine; do not strip source
> copyright headers.

## Measured state (2026-12-29, line counts)

| Area | StarSound beta1 | Mikasa | State |
|---|---|---|---|
| Main player `ui/player/Player.kt` | 2227 lines | 2148 lines | Same lineage, diverged — port by hunk, not wholesale copy |
| Mini player `ui/player/MiniPlayer.kt` | 690 | 663 | Close; diff-review candidate |
| Artist `ui/screens/artist/ArtistScreen.kt` | 1856 | 1727 | Diverged; StarSound uses symbols absent in Mikasa (see Blockers) |
| Settings `ui/screens/settings/SettingsScreen.kt` | 499 | 430 | Diverged; Mikasa also has `UnifiedSettingsHubScreen` |
| Navigation `ui/screens/NavigationBuilder.kt` | 609 | 540 | Same `NavGraphBuilder.NavigationBuilder` shape |
| `MainActivity.kt` | 2119 | 1906 | Same scaffold shape; update flows differ (see updater note) |
| Song list item | (in `ui/component/Items.kt` etc.) | `java/com/mikasa/engine/ui/component/SongListItem.kt` | Different home; unify under `kotlin/com/mikasa/music/ui/component` when porting |

Widgets are already done: all seven `widget_*.xml` layouts in Mikasa are
byte-identical to StarSound beta1 except `Theme.Widget.StarSound` →
`Theme.Widget.Mikasa` (verified with `cmp`/`diff`).

## Theme / typography baseline in Mikasa today

- `Theme.Mikasa` (values): pure-black window background, transparent bars.
- `IrideTheme` (Compose): forced dark, OLED black surfaces
  (`surfaceContainer` `#121212`, variants `#0D0D0D`–`#282828`), accent from
  dynamic color / `DefaultThemeColor = 0xFFED5564`.
- Typography: `AppTypography` largely `SatoshiFontFamily`; `DmSansFontFamily`,
  `InterFontFamily`, `bbhBartle` also present. StarSound beta1 theme
  (`ui/theme/Theme.kt`) uses its own `IrideDesignTokens.DefaultAccent`.
- **Token port first:** before touching screens, map StarSound design tokens
  (accent, surface ramp, typography scale) into `ui/theme/` as named tokens so
  screen ports compile against Mikasa names, not copied StarSound names.

## Blockers to a wholesale copy

StarSound beta1 is multiplatform (`sharedUi`, `sharedLogic`, `sharedUiCore`,
`desktopApp`, … in its `settings.gradle.kts`); Mikasa's `settings.gradle`
includes only Android library modules. Beta1 screens also reference symbols
that do not exist in Mikasa, e.g. `navigation.AppRoutes`, `isExplicitSong`,
several `*CollectionExpansion*` helpers. Copying a screen file therefore
breaks compilation until its dependencies are ported or adapted.

## Phased plan (each phase ends with a green `assembleDebug` + screenshot diff)

1. **Theme tokens** — accent/surface/typography token mapping; no screen changes.
2. **MiniPlayer + Player** — hunk-by-hunk port of `ui/player/Player.kt`,
   `MiniPlayer.kt`, `Thumbnail*.kt`; keep Mikasa `PlayerConnection` API.
3. **NavigationBuilder + AppNavigation/FloatingBottomNavigation** — adapt to
   Mikasa routes; beta1 route names must not leak into Mikasa code.
4. **Artist + album sub-screens** — port after phase 3; supply or adapt the
   missing helpers listed above.
5. **Settings** — reconcile beta1 `SettingsScreen` with Mikasa's
   `UnifiedSettingsHubScreen` instead of replacing it blindly.
6. **Song list items** — move/port `SongListItem` usage to the music package.

Verification per phase: `:app:testDebugUnitTest`, `:app:lintDebug`,
`:app:assembleDebug` on CI, plus side-by-side screenshots (emulator/device)
for both light widget states and the player — pixel claims require rendered
output, which a headless clone cannot produce.

## Updater note (already landed locally, not part of the screen port)

Mikasa previously had three overlapping GitHub update implementations
(`engine.UpdateChecker`, `utils.AppUpdateChecker`, `utils.Updater`) plus the
Play Core `MikasaUpdateManager`. The automatic launch check is now owned by
`MikasaGitHubUpdateManager` (12-hour persisted throttle, Play-Store installs
skipped, sideload APK download + installer). Manual checks from Settings still
use the legacy checker/modal. Consolidating the remaining duplicates is a
follow-up, deliberately not bundled into the UI port.
