# Mikasa Full UI Port Map

Target repository: `santoshkumarvvv/music-engine` (`main`, package `com.mikasa.music`, app name `Mikasa`).

All UI layouts, tokens, primitives, settings screens, player modes, components, animations, drawables, strings, navigation routes, and widgets are mapped cleanly to `com.mikasa.music` with zero third-party branding.


## 0. Protected Playback Engine Files (Zero-Byte Diff Lock)

- `app/src/main/java/com/mikasa/engine/MusicPlayerController.kt` — LOCKED (0-byte modification allowed)
- `app/src/main/java/com/mikasa/engine/playback/MikasaPlaybackBridge.kt` — LOCKED (0-byte modification allowed)
- `app/src/main/java/com/mikasa/engine/SabrDataSource.kt` — LOCKED (0-byte modification allowed)
- `app/src/main/kotlin/com/mikasa/music/playback/MusicService.kt` — LOCKED (0-byte modification allowed)
- `app/src/main/kotlin/com/mikasa/music/utils/YTPlayerUtils.kt` — LOCKED (0-byte modification allowed)

## 1. Settings Suite (All 24+ Settings & Sub-Screens)

| Reference File | Target Path (`com.mikasa.music`) | Ref Bytes | Role / Key Composables |
|---|---|---|---|

| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AboutScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AboutScreen.kt` | 9482 | AboutScreen, AboutUpdateStatus |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AiIntegrationControls.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AiIntegrationControls.kt` | 28152 | AiIntegrationControls, GeminiQuickSetup, GeminiSetupStep, PreferredGeminiModelIds, preferredGeminiModels, AiModelPicker |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AiSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AiSettings.kt` | 39102 | AiSettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AlarmSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AlarmSettings.kt` | 22751 | AlarmSettingsSection, AlarmTimePickerDialog, AlarmSwitch, AlarmEditorDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AndroidAutoSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/AndroidAutoSettings.kt` | 18517 | AndroidAutoSection, serializeSections, deserializeSections, AndroidAutoSettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/BackupAndRestore.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/BackupAndRestore.kt` | 21515 | BackupAndRestore |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/ContentSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/ContentSettings.kt` | 68011 | ContentSettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/DesignTestScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/DesignTestScreen.kt` | 15798 | DesignTestScreen, HaloControls, SpraySection, SprayControl, percent, multiple |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/DiscordLoginScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/DiscordLoginScreen.kt` | 6352 | DiscordLoginScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/InterfaceSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/InterfaceSettings.kt` | 8051 | InterfaceSettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/LauncherIconSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/LauncherIconSettings.kt` | 7087 | launcherPreviewSize, launcherPreviewShape, launcherIconSettingsItem, LauncherIconPicker |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/MyAccountScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/MyAccountScreen.kt` | 42815 | MyAccountScreen, AccountService, SwipeToSignOut |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/NotesScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/NotesScreen.kt` | 10644 | NotesScreen, EmptyNotesState, LongPressToDeleteNoteRow, NoteRow, AlbumNoteRow, SongNoteRow |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/PlayerSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/PlayerSettings.kt` | 69750 | PlayerSettings, scratchBufferLabel, scratchBufferDescription, audioQualityLabel |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/PrivacySettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/PrivacySettings.kt` | 13046 | PrivacySettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/ProfilePhotoCropper.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/ProfilePhotoCropper.kt` | 11451 | PhotoCropInset, PhotoCropCorner, ProfilePhotoCropper, cropProfileBitmap |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/ProfilePhotoScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/ProfilePhotoScreen.kt` | 4292 | ProfilePhotoScreen, decodeProfilePhoto, saveProfilePhoto |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/RomanizationSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/RomanizationSettings.kt` | 15728 | defaultList, RomanizationSettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SettingsMosaic.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SettingsMosaic.kt` | 12287 | Gap, Modifier, String, SettingsMosaic, SettingsTile, settingsTitleStyle |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SettingsNavigationPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SettingsNavigationPanel.kt` | 5793 | String, settingsPageEnter, settingsPageExit, tileSharedBounds, AnimatedVisibilityScope |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SettingsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SettingsScreen.kt` | 20580 | SettingsScreen, SettingsLink, SettingsFooter, SettingsFooterRow, SettingsFooterLink, AccountProfileHeader |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SprayTextView.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SprayTextView.kt` | 20079 | SprayHalo, SpraySettings, SprayTextView |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/StorageSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/StorageSettings.kt` | 27110 | StorageSettings, TemporaryMemoryLimit, limitLabel, StorageOverview, StorageRing, ClearedMemory |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/UpdaterSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/UpdaterSettings.kt` | 8468 | UpdaterScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/VisualPerformanceSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/VisualPerformanceSettings.kt` | 5781 | VisualPerformanceSettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/DiscordSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/DiscordSettings.kt` | 49362 | DiscordSettings, RichPresence, SongProgressBar |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/IntegrationScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/IntegrationScreen.kt` | 3236 | IntegrationScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/LastFMSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/LastFMSettings.kt` | 33135 | LastFMSettings |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/ListenTogetherSettings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/integrations/ListenTogetherSettings.kt` | 39016 | ListenTogetherSettings, LogsDialog, ServerChooserDialog, LogEntryItem, BlockedUsersDialog |

## 2. Player Rendering Architecture (`app/src/main/rendering`)

| Reference File | Target Path | Ref Bytes | Symbols |
|---|---|---|---|

| `app/src/main/rendering/com/mikasa/music/ui/player/FolioArtistText.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioArtistText.kt` | 2589 | FolioArtistText |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioCapsuleTransport.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioCapsuleTransport.kt` | 9325 | FolioMiniPlayerControlGlyphSize, DrawScope, FolioMiniPlayerStarVisual, FolioPlayPauseVisual, FolioAnimatedSkipVisual, FolioMorphinOpenSourceayPauseGlyph |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioClickWheel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioClickWheel.kt` | 19626 | FolioClickWheel, BoxScope, FolioPlayerDialMenu, bottomActionIcon |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMiniPlayerBridge.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMiniPlayerBridge.kt` | 16341 | FolioMiniPlayerBridgeOverlay, FolioBridgeInfoActionsWidth, FolioBridgeInfoLineConvergence, BridgedInfoBlock, BridgedElement |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMinimalPlayer.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMinimalPlayer.kt` | 60654 | FolioMinimalPlayer, FolioMinimalCompactArtwork, MinimalTrackInfo, Modifier, MinimalTrackActions, FolioMinimalFavoriteButton |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMp3InfoActions.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3InfoActions.kt` | 6543 | FolioMp3InfoActions |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMp3Menu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Menu.kt` | 12469 | FolioMp3Menu, FolioMp3QueueArtwork |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMp3Playback.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Playback.kt` | 1241 | FolioMp3PlaybackGlyph, FolioMp3PlayerHandle |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMp3Player.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Player.kt` | 44022 | FolioMp3PlayerContent |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMp3Style.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Style.kt` | 7412 | FolioMp3BackgroundColor, FolioMp3SurfaceColor, FolioMp3PanelBorderColor, FolioMp3FrameInset, FolioMp3FrameHorizontalPadding, FolioMp3FrameShape |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMp3Track.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Track.kt` | 11990 | MinimalProgressSideExpansion, FolioMp3Progress, FolioMp3ClassicProgressTrack, FolioMp3CurrentTrack, FolioMp3CurrentTrackEstimatedHeight |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioMp3Transport.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Transport.kt` | 4456 | FolioMp3Transport |
| `app/src/main/rendering/com/mikasa/music/ui/player/FolioPlayerCovers.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioPlayerCovers.kt` | 33534 | FolioPlayerCovers, PlayerCover, CoverImageWithUpgrade, ProgressiveCoverImage, CoverImage, CoverWindowKeys |

## 3. Shared UI & Core Modules


### `sharedUiCore` (1 files)

| Reference File | Target Path | Ref Bytes | Symbols |
|---|---|---|---|

| `sharedUiCore/src/commonMain/kotlin/com/mikasa/music/ui/screens/library/SharedMusicLibraryScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/library/SharedMusicLibraryScreen.kt` | 7939 | SharedMusicTrackRow, SharedMusicLibraryScreen, SharedMusicLibraryTrackRow |

### `sharedUi` (194 files)

| Reference File | Target Path | Ref Bytes | Symbols |
|---|---|---|---|

| `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.android.kt` | `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.android.kt` | 126 | Kotlin UI module |
| `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.android.kt` | `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.android.kt` | 155 | Kotlin UI module |
| `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/screens/search/ScreenCoordinates.android.kt` | `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/screens/search/ScreenCoordinates.android.kt` | 319 | Kotlin UI module |
| `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.android.kt` | `sharedUi/src/androidMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.android.kt` | 629 | Kotlin UI module |
| `sharedUi/src/androidMain/res/font/inter_variable.ttf` | `sharedUi/src/androidMain/res/font/inter_variable.ttf` | 305912 | Resource / Asset |
| `sharedUi/src/commonMain/composeResources/font/anton.ttf` | `sharedUi/src/commonMain/composeResources/font/anton.ttf` | 170812 | Resource / Asset |
| `sharedUi/src/commonMain/composeResources/font/bbh_bartle_regular.ttf` | `sharedUi/src/commonMain/composeResources/font/bbh_bartle_regular.ttf` | 17880 | Resource / Asset |
| `sharedUi/src/commonMain/composeResources/font/dm_sans_variable.ttf` | `sharedUi/src/commonMain/composeResources/font/dm_sans_variable.ttf` | 240164 | Resource / Asset |
| `sharedUi/src/commonMain/composeResources/font/inter_variable.ttf` | `sharedUi/src/commonMain/composeResources/font/inter_variable.ttf` | 305912 | Resource / Asset |
| `sharedUi/src/commonMain/composeResources/font/satoshi_variable.ttf` | `sharedUi/src/commonMain/composeResources/font/satoshi_variable.ttf` | 127420 | Resource / Asset |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/models/ReverieMotion.kt` | `app/src/main/kotlin/com/mikasa/music/models/ReverieMotion.kt` | 1975 | ReverieContour, ReverieFigurePose, reveriePoses, reverieFigurePose, positivePoseIndex, reverieMorphRadius |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/shared/ui/ArtworkBorder.kt` | `app/src/main/kotlin/com/mikasa/music/shared/ui/ArtworkBorder.kt` | 1816 | Modifier, DrawScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/shared/ui/FolioDesignTokens.kt` | `app/src/main/kotlin/com/mikasa/music/shared/ui/FolioDesignTokens.kt` | 15742 | FolioDesignTokens |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/shared/ui/SharedUiContainer.kt` | `app/src/main/kotlin/com/mikasa/music/shared/ui/SharedUiContainer.kt` | 359 | SharedUiContainer |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/shared/ui/component/FolioSettingsControls.kt` | `app/src/main/kotlin/com/mikasa/music/shared/ui/component/FolioSettingsControls.kt` | 8027 | FolioSharedSwitch, FolioSharedSlider, SwitchShape |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/AlbumArtworkColor.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumArtworkColor.kt` | 3021 | AlbumArtworkPigment, albumArtworkPigments |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/AlbumBackdrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumBackdrop.kt` | 2513 | albumBackdropColor, albumFadeTravel |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/AlbumSleeveMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumSleeveMotion.kt` | 623 | AlbumSleeveMotion |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkFade.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkFade.kt` | 338 | artistArtworkPhotoOpacity |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.kt` | 107 | Kotlin UI module |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkPolicy.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkPolicy.kt` | 8595 | artistArtworkHasUniformCorners, artistArtworkCornerDistance, ArtistArtworkQuality, artistArtworkSelectionScore, canReplaceAppleArtwork, artistPortraitQuality |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkPresentation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkPresentation.kt` | 2334 | ArtistArtworkPresentation |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkResolution.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkResolution.kt` | 926 | artistArtworkCanUpgrade, artistArtworkDetailResolution, artistArtworkSquareSide |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistBackgroundColor.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistBackgroundColor.kt` | 5895 | isArtistBackgroundPigment, artistColorGroup, isPinkArtistPigment, artistRgbBucket, artistBackgroundColor |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistBackgroundScrollTracker.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistBackgroundScrollTracker.kt` | 1593 | ArtistScrollAnchor, ArtistBackgroundScrollTracker |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistBackgroundTransition.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistBackgroundTransition.kt` | 756 | artistBackgroundTintOpacity |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtistPhotoBlurProfile.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPhotoBlurProfile.kt` | 682 | artistPhotoBlurProgress |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtworkContentColor.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtworkContentColor.kt` | 281 | LocalArtworkContentColor |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtworkContrast.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtworkContrast.kt` | 2379 | linearArtworkChannel, artworkLuminance, isDarkArtworkPigment, artworkUsesDarkInk, readableArtistArtworkPigment, readableArtworkPigment |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/ArtworkPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtworkPlaceholder.kt` | 1422 | placeholderInk, FolioArtworkPlaceholderColor, FolioTitlePlaceholderColor, FolioSubtitlePlaceholderColor, ArtworkPlaceholder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/AutoResizeText.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AutoResizeText.kt` | 3231 | AutoResizeText, FontSizeRange |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioDisplayHeadings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioDisplayHeadings.kt` | 4090 | FolioDisplayHeadings, LocalFolioDisplayHeadings, LocalFolioTypewriterFont, folioTypewriterFontFamily, FolioHomeTypeRole, TextStyle |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/GenrePillsRow.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/GenrePillsRow.kt` | 5414 | GenreSongInfo, GenreFilterState, GenrePillsRow, FilterHeight, PlaylistFilterLabel |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioArtworkGradient.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtworkGradient.kt` | 2486 | Modifier, folioFadeStops |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioBottomDockMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioBottomDockMotion.kt` | 3244 | FolioBottomDockMotion, LocalFolioBottomDockMotion, rememberFolioBottomDockMotion, Modifier, dockTrackStep, dockTabAt |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioCheckbox.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioCheckbox.kt` | 4601 | FolioCheckbox, FolioTriStateCheckbox |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioCollectionTitle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioCollectionTitle.kt` | 1203 | FolioCollectionTitle |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioExpansionMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioExpansionMotion.kt` | 9690 | FolioArtworkBounds, FolioExpansionAnchor, CollectionArtworkPath, FolioExpansionMotion |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioFolioScrollbarGeometry.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioFolioScrollbarGeometry.kt` | 908 | FolioScrollbarThumb, folioScrollbarThumb |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioIconTile.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioIconTile.kt` | 1514 | FolioIconTile, FolioIconFrame |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioPunchAnimation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPunchAnimation.kt` | 1944 | FolioPunchAnimation, rememberFolioPunchAnimation, Modifier, folioPunchScaleAt |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioSettingsControls.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioSettingsControls.kt` | 2520 | FolioSwitch, FolioSlider |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioSharedOutlineIconButton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioSharedOutlineIconButton.kt` | 9041 | FolioPressEffect, effectDuration, FolioSharedOutlineIconButton |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioSharedPageTitle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioSharedPageTitle.kt` | 1510 | FolioSharedPageTitle, folioPageTitleTextStyle |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/FolioTypewriterMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioTypewriterMotion.kt` | 168 | Kotlin UI module |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/LyricsBackgroundStyle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsBackgroundStyle.kt` | 205 | LyricsBackgroundStyle |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/LyricsGlyphGeometry.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsGlyphGeometry.kt` | 808 | LyricsGlyphCell, lyricsGlyphClips |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/LyricsScrollPause.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsScrollPause.kt` | 611 | LyricsScrollPause |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/LyricsShareDimensions.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsShareDimensions.kt` | 1341 | LyricsShareDimensions |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/LyricsTouch.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsTouch.kt` | 766 | Modifier |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/Material3SettingsGroup.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/Material3SettingsGroup.kt` | 9555 | Material3SettingsGroup, MikasaFolioSettingsNavigationGroup, MikasaFolioSettingsPanel, FolioSettingsGroup, FolioSettingsItemRow, Material3SettingsItem |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/PlayerAnchorPolicy.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/PlayerAnchorPolicy.kt` | 242 | persistablePlayerAnchor |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/PlayerSlider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/PlayerSlider.kt` | 3770 | PlayerSliderTrack, DrawScope, stepsToTickFractions, calcFraction |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/RubberBandOverscroll.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/RubberBandOverscroll.kt` | 8165 | RubberBandPull, rememberRubberBandPull, RubberBandNavGate, Modifier, RubberBandConnection |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SearchSectionNavigation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SearchSectionNavigation.kt` | 1256 | NavController, usesSimpleSearchSectionMotion |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedCategoryPillsRow.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedCategoryPillsRow.kt` | 1398 | SharedCategoryPill, SharedCategoryPillsRow |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedExpandableSettingsSection.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedExpandableSettingsSection.kt` | 4719 | SharedExpandableSettingsSection |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedFolioCollectionControlPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedFolioCollectionControlPanel.kt` | 1274 | SharedFolioCollectionControlPanel |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedGeneratedPlaylistHeader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedGeneratedPlaylistHeader.kt` | 2669 | SharedGeneratedPlaylistHeader |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedGridItemLayout.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedGridItemLayout.kt` | 3880 | SharedGridItemLayout |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedHomeCarousels.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedHomeCarousels.kt` | 10686 | SharedQuickPicksLayoutPolicy |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedFolioSearchBox.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedFolioSearchBox.kt` | 5310 | SharedFolioSearchBox, Modifier, sharedFolioSearchLabelStyle |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedMediaListItemLayout.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedMediaListItemLayout.kt` | 8356 | LocalRankedTrack, LocalTrackLikedPageProgress, SharedMediaListItemLayout |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedPreferenceEntry.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedPreferenceEntry.kt` | 2589 | SharedPreferenceEntry |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedRankedSongRow.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedRankedSongRow.kt` | 5319 | SharedRankedSongRow |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedReverieBackdrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedReverieBackdrop.kt` | 3809 | SharedReverieBackdrop |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedReveriePrintFigure.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedReveriePrintFigure.kt` | 1488 | DrawScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SharedVinylPeekDisc.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedVinylPeekDisc.kt` | 4283 | SharedVinylPeekDisc |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/SongMenuPosition.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SongMenuPosition.kt` | 2500 | songMenuViewport, SongMenuPlacement, songMenuPlacement, songMenuPosition |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioBrowserSurface.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioBrowserSurface.kt` | 917 | MikasaFolioBrowserSurface |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioChoiceButton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioChoiceButton.kt` | 4463 | MikasaFolioFilter, MikasaFolioChoiceButton |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioMenuItems.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioMenuItems.kt` | 2959 | MikasaFolioMenuDivider, FolioSharedFolioMenuItem |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioMotion.kt` | 2365 | FolioContextFrame, MikasaFolioContextFrameConverter, MikasaFolioContextMotionSpec, MikasaFolioBackTranslationX |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioPanelBorder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPanelBorder.kt` | 657 | Modifier |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioScrollbar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioScrollbar.kt` | 5886 | FolioScrollbarBounds, MikasaFolioScrollbar |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioSectionEntranceOrder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioSectionEntranceOrder.kt` | 2642 | nextMikasaFolioEntrance, LocalFolioSectionEntranceOrder, MikasaFolioSectionEntranceOrder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioSectionSkeleton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioSectionSkeleton.kt` | 4538 | MikasaFolioSectionSkeleton |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/MikasaFolioShelfSkeleton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioShelfSkeleton.kt` | 3590 | MikasaFolioShelfSkeleton |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/TrackPlaceholderLine.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/TrackPlaceholderLine.kt` | 1758 | PlaceholderTextLines, Modifier |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/UnderlinePill.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/UnderlinePill.kt` | 3314 | UnderlinePill |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/shimmer/ButtonPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/ButtonPlaceholder.kt` | 766 | ButtonPlaceholder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/shimmer/ListItemPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/ListItemPlaceholder.kt` | 1731 | ListItemPlaceHolder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/shimmer/SharedGridItemPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/SharedGridItemPlaceholder.kt` | 1849 | SharedGridItemPlaceholder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/shimmer/ShimmerHost.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/ShimmerHost.kt` | 2816 | ShimmerHost, FolioShimmerTheme |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/component/shimmer/TextPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/TextPlaceholder.kt` | 1535 | TextPlaceholder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/menu/SongMenuNavigation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/SongMenuNavigation.kt` | 1209 | SongMenuArtistLabel, SongMenuNavigation, songMenuNavigation |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/navigation/FolioMainNavigationHost.kt` | `app/src/main/kotlin/com/mikasa/music/ui/navigation/FolioMainNavigationHost.kt` | 3740 | FolioMainNavigationHost |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/player/FolioMp3DisplayLayout.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3DisplayLayout.kt` | 1727 | FolioMp3DisplayLayout, folioMp3DisplayReservedFraction |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/player/FolioMp3WheelGeometry.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3WheelGeometry.kt` | 496 | FolioMp3WheelGeometry |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/player/SharedGridSnapLayoutInfoProvider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/SharedGridSnapLayoutInfoProvider.kt` | 3547 | sharedThumbnailSnapLayoutInfoProvider, sharedLazyGridSnapLayoutInfoProvider, sharedDistanceToDesiredSnapPosition, LazyGridLayoutInfo |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/AlbumDiscMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/AlbumDiscMotion.kt` | 2022 | angleOfTouch, AlbumDiscScratchPolicy |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/HomePresentation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/HomePresentation.kt` | 2586 | compactHomeTitle, HomeShelfOrder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/NavigationGestureIllustration.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/NavigationGestureIllustration.kt` | 6756 | NavigationDemo, SharedGestureCutaway, motionProgress |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/NavigationIdentityIllustration.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/NavigationIdentityIllustration.kt` | 5004 | NavigationIdentityArtwork, SharedNavigationIdentityIllustration, GraphicsLayerScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/OnboardingLaunchOverlay.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingLaunchOverlay.kt` | 3542 | LocalOnboardingLaunchReveal, OnboardingLaunchReveal, SharedOnboardingLaunchOverlay |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/SharedGestureWelcomePeek.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/SharedGestureWelcomePeek.kt` | 3284 | SharedGestureWelcomePeek |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/SharedOnboardingWelcomeMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/SharedOnboardingWelcomeMotion.kt` | 3600 | SharedOnboardingWelcomeBackdrop, OnboardingWelcomeEaseInOut, rememberWelcomeEntrance, Modifier |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/account/AccountContentType.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/account/AccountContentType.kt` | 234 | AccountContentType |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/album/SharedAlbumArtistSupport.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/album/SharedAlbumArtistSupport.kt` | 2480 | SharedAlbumArtistSupport |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/browse/SharedBrowseGridContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/browse/SharedBrowseGridContent.kt` | 1842 | SharedBrowseGridSection, SharedBrowseGridMetrics |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/charts/ChartFlagArt.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/charts/ChartFlagArt.kt` | 8799 | ice, graphite, blue, indigo, violet, pink |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/charts/SharedChartMarketCard.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/charts/SharedChartMarketCard.kt` | 1333 | SharedChartMarketCard |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/charts/SharedChartMarketGrid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/charts/SharedChartMarketGrid.kt` | 1930 | SharedChartMarketGridPolicy, LazyListScope, SharedChartSearchEmpty |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/equalizer/FolioBandTrimControls.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/FolioBandTrimControls.kt` | 4173 | FolioBandTrimControls, TrimSliderRow |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/equalizer/FolioEqualizerResponseCurve.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/FolioEqualizerResponseCurve.kt` | 5648 | FolioEqualizerResponseCurve, TopPad, BottomGap, HPad |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/equalizer/FolioVerticalGainSlider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/FolioVerticalGainSlider.kt` | 6414 | FolioVerticalGainSlider, FaderHeight, TravelPad, TrackWidth, HandleWidth, HandleHeight |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/equalizer/WorkingProfile.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/WorkingProfile.kt` | 167 | WorkingProfile |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/experience/SharedExperiencePage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/experience/SharedExperiencePage.kt` | 3748 | SharedExperiencePage, SharedExperienceBody |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/explore/SharedExploreContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/explore/SharedExploreContent.kt` | 5222 | SharedExploreSection, SharedExploreContent |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/explore/SharedExploreLoadingContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/explore/SharedExploreLoadingContent.kt` | 6587 | SharedExploreLoadingContent, exploreSectionHeadinOpenSourceaceholder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/library/SharedLibraryApp.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/library/SharedLibraryApp.kt` | 4690 | SharedLibraryApp |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/mood/SharedMoodAndGenresContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/mood/SharedMoodAndGenresContent.kt` | 4459 | SharedMoodAndGenresButton, SharedMoodAndGenresPlaceholder, LazyListScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingAccountChoicesPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingAccountChoicesPage.kt` | 2864 | SharedOnboardingAccountChoicesPage |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingAccountField.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingAccountField.kt` | 2494 | SharedOnboardingAccountField |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingArtistPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingArtistPage.kt` | 6924 | SharedOnboardingArtistPage |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingPagerContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingPagerContent.kt` | 1171 | SharedOnboardingPagerContent |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingPagerIndicator.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingPagerIndicator.kt` | 1946 | SharedOnboardingPagerIndicator |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingServiceButton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingServiceButton.kt` | 2322 | SharedOnboardingServiceButton |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingSpotifySignInPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingSpotifySignInPage.kt` | 2448 | BoxScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingWelcomeLayout.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingWelcomeLayout.kt` | 5148 | SharedOnboardingWelcomeLayout |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingYouTubeSignInPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/onboarding/SharedOnboardingYouTubeSignInPage.kt` | 1430 | BoxScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/performance/SharedDevicePerformancePage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/performance/SharedDevicePerformancePage.kt` | 2097 | performancePreviewLoadTarget, SharedDevicePerformancePage |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/performance/SharedMemoryLoadCard.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/performance/SharedMemoryLoadCard.kt` | 6286 | SharedMemoryLoadCard |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/recognition/SharedRecognitionHistoryContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/recognition/SharedRecognitionHistoryContent.kt` | 3161 | RecognitionHistoryRowPresentation, LazyListScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/recognition/SharedRecognitionHistoryItem.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/recognition/SharedRecognitionHistoryItem.kt` | 3863 | SharedRecognitionHistoryItem |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/releases/SharedReleaseAlbumCard.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/releases/SharedReleaseAlbumCard.kt` | 4252 | SharedReleaseAlbumCard |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/releases/SharedReleaseFeed.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/releases/SharedReleaseFeed.kt` | 5656 | SharedReleaseFeedHeading, SharedReleaseFeedContent, SharedReleaseFeedRow, SharedReleaseFeedPlan, LazyListScope, SharedReleaseSpotlightPlaceholder |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/releases/SharedReleaseSpotlight.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/releases/SharedReleaseSpotlight.kt` | 13634 | ReleaseSpotlightMetrics, SharedReleaseSpotlight, SharedCarouselPageIndicator, lerp, smoothstep |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/FolioSearchTextField.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/FolioSearchTextField.kt` | 3464 | FolioSearchTextField |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/ScreenCoordinates.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/ScreenCoordinates.kt` | 266 | Kotlin UI module |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SearchBackPull.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchBackPull.kt` | 3544 | SearchBackPull, LocalSearchResultBackPull, SearchBackTravel, SearchBackRowOverscan, SearchBackInfluenceDistance, Modifier |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SearchCompletion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchCompletion.kt` | 550 | searchCompletionText, searchCompletionPrefixLength |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SearchSceneEvent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchSceneEvent.kt` | 2172 | SearchSceneMode, SearchSceneEvent, searchRootReturnComplete, searchSceneHasResult, SearchBackAction, searchBackAction |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SearchSceneMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchSceneMotion.kt` | 3015 | SearchSceneFrame, SearchSceneSnapshot, SearchKeyboardSession, searchSceneCanAttach, SearchScenePose, searchScenePose |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SearchScenePlacement.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchScenePlacement.kt` | 3271 | SearchScenePlacement, searchSceneForegroundTop, searchSceneKeyboardSafeTop, searchSceneBlurRadius, searchRecallVisibleRows, searchArtworkPageOffset |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SearchSessionState.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchSessionState.kt` | 1532 | SearchSessionState |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SharedRockModuleFeed.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SharedRockModuleFeed.kt` | 4579 | SharedRockModuleContent, SharedRockModuleText, SharedRockModuleFeedPolicy, LazyListScope, SharedRockModuleMessage |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/search/SharedSearchGenreGrid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SharedSearchGenreGrid.kt` | 9571 | SearchGenreCardArtwork, genreCardHeights, searchGenreCardHeight, SharedSearchGenreGridBlock, SharedSearchGenreCard, GenreCover |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/settings/SettingsEnums.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SettingsEnums.kt` | 329 | DarkMode, NavigationTab, LyricsPosition |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/settings/SharedAboutContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SharedAboutContent.kt` | 10534 | AboutAcknowledgedApp, SharedAboutContent, SharedAboutAcknowledgements |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/settings/SharedNoteRow.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SharedNoteRow.kt` | 3674 | SharedNoteRow |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/settings/SharedToggleSettingsGroups.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/settings/SharedToggleSettingsGroups.kt` | 1817 | ToggleSettingPresentation, ToggleSettingsGroupPresentation, SharedToggleSettingsGroups |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/spotify/SharedSpotifyImportComponents.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/spotify/SharedSpotifyImportComponents.kt` | 10522 | SharedSpotifyImportCover, SharedSpotifyImportCard, SharedSpotifyImportDetail, SharedSpotifyImportTrackRow |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/stats/SharedStatsComponents.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/stats/SharedStatsComponents.kt` | 12164 | StatsSuperellipseShape, statsSuperellipsePath, sign, StatsCardShape, StatsBadgeShape, SharedStatsTopItemCard |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/SharedReverieHomeCards.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/SharedReverieHomeCards.kt` | 4614 | ReverieInk, SharedReverieHomeCard, SharedReverieAvailabilityCard |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/SharedWrappedStoryPager.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/SharedWrappedStoryPager.kt` | 794 | SharedWrappedStoryPager |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/components/AnimatedBackground.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/components/AnimatedBackground.kt` | 3978 | ShapeType, AnimatedBackground |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/components/AnimatedDecorativeElement.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/components/AnimatedDecorativeElement.kt` | 1794 | AnimatedDecorativeElement |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/components/AutoResizingText.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/components/AutoResizingText.kt` | 1269 | AutoResizingText |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedAlbumScreens.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedAlbumScreens.kt` | 12579 | WrappedAlbumItem, SharedWrappedTotalAlbumsScreen, SharedWrappedTopAlbumScreen, SharedWrappedTop5AlbumsScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedConclusionPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedConclusionPage.kt` | 2557 | SharedWrappedConclusionPage |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedIntroScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedIntroScreen.kt` | 7370 | BOTTOM_PADDING, SharedWrappedIntroScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedMinutesScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedMinutesScreen.kt` | 6979 | SharedWrappedMinutesScreen, FormattedText |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedMinutesTease.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedMinutesTease.kt` | 1750 | SharedWrappedMinutesTease |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedPlaylistPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedPlaylistPage.kt` | 4829 | WrappedPlaylistCreationUiState, SharedWrappedPlaylistPage |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTop5ArtistsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTop5ArtistsScreen.kt` | 5313 | SharedWrappedTop5ArtistsScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTop5SongsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTop5SongsScreen.kt` | 5277 | SharedWrappedTop5SongsScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTopArtistScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTopArtistScreen.kt` | 4104 | SharedWrappedTopArtistScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTopSongScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTopSongScreen.kt` | 5269 | SharedWrappedTopSongScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTotalArtistsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTotalArtistsScreen.kt` | 5042 | SharedWrappedTotalArtistsScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTotalSongsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/SharedWrappedTotalSongsScreen.kt` | 4378 | SharedWrappedTotalSongsScreen |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/CollectionArtworkShape.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/CollectionArtworkShape.kt` | 2873 | CollectionArtworkShape, concentricInsetShape, ConcentricCollectionArtworkShape, ConcentricSquircleShape |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/DmFonts.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/DmFonts.kt` | 212 | DmSansFontFamily |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioShape.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioShape.kt` | 2183 | FolioShape, DrawScope |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/Font.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/Font.kt` | 208 | bbhBartle |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/IBMPlexMono.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/IBMPlexMono.kt` | 377 | IBMPlexMonoFontFamily, IBMPlexMonoBoldFontFamily |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/InterFont.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/InterFont.kt` | 295 | InterFontFamily, SatoshiFontFamily |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioColorScheme.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioColorScheme.kt` | 2800 | ColorScheme |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioColors.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioColors.kt` | 2395 | ColorScheme |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioFontFamilies.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioFontFamilies.kt` | 2091 | FolioFontFamilies |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioShapes.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioShapes.kt` | 685 | FolioShapes |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioSharedTheme.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioSharedTheme.kt` | 1262 | FolioSharedTheme |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioThemeProvider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioThemeProvider.kt` | 1172 | FolioThemeProvider |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/FolioTypography.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/FolioTypography.kt` | 5298 | createFolioTypography |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/PlayerSliderColors.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/PlayerSliderColors.kt` | 1933 | PlayerSliderColors, playerSliderInactiveTrackColor |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/Type.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/Type.kt` | 405 | AppTypography |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/theme/bbh_bartle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/bbh_bartle.kt` | 209 | bbh_bartle |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/utils/FolioMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/FolioMotion.kt` | 1588 | FolioMotion |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/utils/ItemWrapper.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ItemWrapper.kt` | 414 | ItemWrapper |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/utils/KeyUtils.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/KeyUtils.kt` | 1218 | KeyUtils |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/utils/PressScale.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/PressScale.kt` | 2367 | Modifier |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/utils/ReducedMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ReducedMotion.kt` | 233 | LocalReducedMotion |
| `sharedUi/src/commonMain/kotlin/com/mikasa/music/ui/utils/ShapeUtils.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ShapeUtils.kt` | 402 | CornerBasedShape |
| `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/MainViewController.kt` | `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/MainViewController.kt` | 829 | MainViewController |
| `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.ios.kt` | `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.ios.kt` | 154 | Kotlin UI module |
| `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.ios.kt` | `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.ios.kt` | 244 | monotonicTimeOrigin |
| `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.ios.kt` | `sharedUi/src/iosMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.ios.kt` | 218 | Kotlin UI module |
| `sharedUi/src/jvmMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.jvm.kt` | `sharedUi/src/jvmMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.jvm.kt` | 126 | Kotlin UI module |
| `sharedUi/src/jvmMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.jvm.kt` | `sharedUi/src/jvmMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.jvm.kt` | 244 | monotonicTimeOrigin |
| `sharedUi/src/jvmMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.jvm.kt` | `sharedUi/src/jvmMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.jvm.kt` | 218 | Kotlin UI module |
| `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.wasmJs.kt` | `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/component/ArtistArtworkMath.wasmJs.kt` | 205 | Kotlin UI module |
| `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.wasmJs.kt` | `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/component/MonotonicClock.wasmJs.kt` | 159 | Kotlin UI module |
| `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/screens/search/ScreenCoordinates.wasmJs.kt` | `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/screens/search/ScreenCoordinates.wasmJs.kt` | 172 | Kotlin UI module |
| `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.wasmJs.kt` | `sharedUi/src/wasmJsMain/kotlin/com/mikasa/music/ui/theme/InterFontFamily.wasmJs.kt` | 743 | Kotlin UI module |

## 4. App UI Screens, Player, Components, Theme, Navigation & ViewModels

| Reference File | Target Path | Ref Bytes | Symbols |
|---|---|---|---|

| `app/src/main/kotlin/com/dpi/ActivityLifecycleManager.kt` | `app/src/main/kotlin/com/dpi/ActivityLifecycleManager.kt` | 4236 | Kotlin UI module |
| `app/src/main/kotlin/com/dpi/BaseLifecycleContentProvider.kt` | `app/src/main/kotlin/com/dpi/BaseLifecycleContentProvider.kt` | 1015 | Kotlin UI module |
| `app/src/main/kotlin/com/dpi/DensityConfiguration.kt` | `app/src/main/kotlin/com/dpi/DensityConfiguration.kt` | 3115 | DensityConfiguration |
| `app/src/main/kotlin/com/dpi/DensityScaler.kt` | `app/src/main/kotlin/com/dpi/DensityScaler.kt` | 1582 | DensityScaler |
| `app/src/main/kotlin/com/mikasa/music/App.kt` | `app/src/main/kotlin/com/mikasa/music/App.kt` | 18207 | App |
| `app/src/main/kotlin/com/mikasa/music/MainActivity.kt` | `app/src/main/kotlin/com/mikasa/music/MainActivity.kt` | 117890 | MainActivity, LocalDatabase, LocalPlayerConnection, LocalPlayerAwareWindowInsets, LocalDownloadUtil, LocalSyncUtils |
| `app/src/main/kotlin/com/mikasa/music/OpeningReveal.kt` | `app/src/main/kotlin/com/mikasa/music/OpeningReveal.kt` | 7277 | SplashScreen, OpeningRevealView |
| `app/src/main/kotlin/com/mikasa/music/ai/AiModels.kt` | `app/src/main/kotlin/com/mikasa/music/ai/AiModels.kt` | 885 | AiModelOption, AiServiceConfig |
| `app/src/main/kotlin/com/mikasa/music/ai/AiPreferences.kt` | `app/src/main/kotlin/com/mikasa/music/ai/AiPreferences.kt` | 1872 | AiProvider, AiRequestParametersKey, archiveAiProvider, Preferences |
| `app/src/main/kotlin/com/mikasa/music/ai/AiRequestParameters.kt` | `app/src/main/kotlin/com/mikasa/music/ai/AiRequestParameters.kt` | 1052 | AiRequestParameters |
| `app/src/main/kotlin/com/mikasa/music/ai/AiTextService.kt` | `app/src/main/kotlin/com/mikasa/music/ai/AiTextService.kt` | 15260 | AiServiceException, AiTextService |
| `app/src/main/kotlin/com/mikasa/music/api/DeepLService.kt` | `app/src/main/kotlin/com/mikasa/music/api/DeepLService.kt` | 7302 | DeepLService |
| `app/src/main/kotlin/com/mikasa/music/api/MistralService.kt` | `app/src/main/kotlin/com/mikasa/music/api/MistralService.kt` | 13821 | MistralService |
| `app/src/main/kotlin/com/mikasa/music/api/OpenRouterService.kt` | `app/src/main/kotlin/com/mikasa/music/api/OpenRouterService.kt` | 13926 | OpenRouterService |
| `app/src/main/kotlin/com/mikasa/music/api/OpenRouterStreamingService.kt` | `app/src/main/kotlin/com/mikasa/music/api/OpenRouterStreamingService.kt` | 16187 | OpenRouterStreamingService |
| `app/src/main/kotlin/com/mikasa/music/constants/Dimensions.kt` | `app/src/main/kotlin/com/mikasa/music/constants/Dimensions.kt` | 1976 | NavigationBarHeight, SlimNavBarHeight, MiniPlayerHeight, MinMiniPlayerHeight, MiniPlayerBottomSpacing, QueuePeekHeight |
| `app/src/main/kotlin/com/mikasa/music/constants/MediaSessionConstants.kt` | `app/src/main/kotlin/com/mikasa/music/constants/MediaSessionConstants.kt` | 1166 | MediaSessionConstants |
| `app/src/main/kotlin/com/mikasa/music/constants/PreferenceKeys.kt` | `app/src/main/kotlin/com/mikasa/music/constants/PreferenceKeys.kt` | 32270 | OfflineModeKey, EnableDynamicIconKey, EnableHighRefreshRateKey, DynamicThemeKey, SelectedThemeColorKey, DarkModeKey |
| `app/src/main/kotlin/com/mikasa/music/constants/StatPeriod.kt` | `app/src/main/kotlin/com/mikasa/music/constants/StatPeriod.kt` | 682 | statToPeriod |
| `app/src/main/kotlin/com/mikasa/music/data/remote/AlbumDeluxeRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/AlbumDeluxeRepository.kt` | 1547 | AlbumDeluxeRepository |
| `app/src/main/kotlin/com/mikasa/music/data/remote/AlbumReleaseDateRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/AlbumReleaseDateRepository.kt` | 1747 | AlbumReleaseDateRepository |
| `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistArtworkRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistArtworkRepository.kt` | 21258 | AppleMusicArtistEditorial, ArtistArtworkRepository, artistProfileEditorial |
| `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistTrackGenres.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistTrackGenres.kt` | 6630 | creditSeparator, guestCredit, titleKey, matchTrackGenres, rankedTrackGenres, artistTrackGenres |
| `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistVideoFrameLoader.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistVideoFrameLoader.kt` | 7627 | ArtistVideoFrameLoader |
| `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistVideoSegmentPlatform.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/ArtistVideoSegmentPlatform.kt` | 470 | firstArtistVideoSegment, resolveArtistVideoUrl |
| `app/src/main/kotlin/com/mikasa/music/data/remote/ChartMarketCatalog.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/ChartMarketCatalog.kt` | 980 | ChartMarkets |
| `app/src/main/kotlin/com/mikasa/music/data/remote/DailyChart.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/DailyChart.kt` | 1444 | ChartMarket, DailyChart, DailyChartParser |
| `app/src/main/kotlin/com/mikasa/music/data/remote/GenreArtworkRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/GenreArtworkRepository.kt` | 594 | GenreArtworkRepository |
| `app/src/main/kotlin/com/mikasa/music/data/remote/MusicBrainzRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/MusicBrainzRepository.kt` | 798 | MusicBrainzRepository |
| `app/src/main/kotlin/com/mikasa/music/data/remote/PlayerArtworkRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/PlayerArtworkRepository.kt` | 14342 | PlayerArtworkRepository |
| `app/src/main/kotlin/com/mikasa/music/data/remote/ReleaseEditorialArtworkRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/ReleaseEditorialArtworkRepository.kt` | 14649 | ReleaseHeroArtworkSource, ReleaseHeroArtwork, ReleaseEditorialArtworkRepository, ReleaseEditorialArtworkParser, AppleMusicRequestThrottle |
| `app/src/main/kotlin/com/mikasa/music/data/remote/SearchGenreCardsRepository.kt` | `app/src/main/kotlin/com/mikasa/music/data/remote/SearchGenreCardsRepository.kt` | 16670 | genreArtistIds, artworkPalette, Palette, chroma, CachedSearchGenreCardArtwork, SearchGenreCardsRepository |
| `app/src/main/kotlin/com/mikasa/music/db/Converters.kt` | `app/src/main/kotlin/com/mikasa/music/db/Converters.kt` | 1145 | Converters, java, kotlinx |
| `app/src/main/kotlin/com/mikasa/music/db/MusicDatabase.kt` | `app/src/main/kotlin/com/mikasa/music/db/MusicDatabase.kt` | 15901 | MusicDatabase, MediaMetadata |
| `app/src/main/kotlin/com/mikasa/music/db/entities/AlbumEntityAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/db/entities/AlbumEntityAndroid.kt` | 548 | AlbumEntity |
| `app/src/main/kotlin/com/mikasa/music/db/entities/ArtistEntityAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/db/entities/ArtistEntityAndroid.kt` | 765 | ArtistEntity |
| `app/src/main/kotlin/com/mikasa/music/db/entities/PlaylistEntityAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/db/entities/PlaylistEntityAndroid.kt` | 582 | PlaylistEntity |
| `app/src/main/kotlin/com/mikasa/music/db/entities/SongEntityAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/db/entities/SongEntityAndroid.kt` | 1281 | EntitySyncScope, SongEntity |
| `app/src/main/kotlin/com/mikasa/music/di/AppModule.kt` | `app/src/main/kotlin/com/mikasa/music/di/AppModule.kt` | 3318 | AppModule |
| `app/src/main/kotlin/com/mikasa/music/di/LyricsHelperEntryPoint.kt` | `app/src/main/kotlin/com/mikasa/music/di/LyricsHelperEntryPoint.kt` | 412 | LyricsHelperEntryPoint |
| `app/src/main/kotlin/com/mikasa/music/di/NetworkModule.kt` | `app/src/main/kotlin/com/mikasa/music/di/NetworkModule.kt` | 705 | NetworkModule |
| `app/src/main/kotlin/com/mikasa/music/di/Qualifiers.kt` | `app/src/main/kotlin/com/mikasa/music/di/Qualifiers.kt` | 409 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/di/WrappedModule.kt` | `app/src/main/kotlin/com/mikasa/music/di/WrappedModule.kt` | 867 | WrappedModule |
| `app/src/main/kotlin/com/mikasa/music/discovery/AndroidAlbumRecommendationsDataSource.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/AndroidAlbumRecommendationsDataSource.kt` | 955 | AndroidAlbumRecommendationsDataSource |
| `app/src/main/kotlin/com/mikasa/music/discovery/DiscoveryLanguage.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/DiscoveryLanguage.kt` | 1343 | DiscoveryLanguage |
| `app/src/main/kotlin/com/mikasa/music/discovery/DiscoveryWeeklyGenerator.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/DiscoveryWeeklyGenerator.kt` | 4865 | DiscoveryWeeklyGenerator |
| `app/src/main/kotlin/com/mikasa/music/discovery/DiscoveryWeeklySync.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/DiscoveryWeeklySync.kt` | 3417 | DiscoveryWeeklySync |
| `app/src/main/kotlin/com/mikasa/music/discovery/HeroCarouselGenerator.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/HeroCarouselGenerator.kt` | 7381 | HeroCarouselGenerator |
| `app/src/main/kotlin/com/mikasa/music/discovery/HomeArtistMix.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/HomeArtistMix.kt` | 4169 | selectRadioSeed, radioGuests |
| `app/src/main/kotlin/com/mikasa/music/discovery/HomeMixStore.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/HomeMixStore.kt` | 24203 | Context, mixDays, HomeMixStore, portraitAccents, cachedArtistMixAccent |
| `app/src/main/kotlin/com/mikasa/music/discovery/MixPosterRenderer.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/MixPosterRenderer.kt` | 9822 | MixPosterRenderer |
| `app/src/main/kotlin/com/mikasa/music/discovery/MixPosterRepository.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/MixPosterRepository.kt` | 21603 | Entry, MixPosterRepository |
| `app/src/main/kotlin/com/mikasa/music/discovery/MoodPageCache.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/MoodPageCache.kt` | 2123 | MoodPageCache |
| `app/src/main/kotlin/com/mikasa/music/discovery/MoodRosetteGeometry.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/MoodRosetteGeometry.kt` | 1327 | moodPhotoColorFilter, moodRosettePath |
| `app/src/main/kotlin/com/mikasa/music/discovery/MusicDatabaseSearchPersonalCatalog.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/MusicDatabaseSearchPersonalCatalog.kt` | 438 | MusicDatabase |
| `app/src/main/kotlin/com/mikasa/music/discovery/MusicVideoArtworkVerifier.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/MusicVideoArtworkVerifier.kt` | 3605 | MusicVideoArtworkVerifier |
| `app/src/main/kotlin/com/mikasa/music/discovery/NewReleaseSchedule.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/NewReleaseSchedule.kt` | 1277 | NewReleaseSchedule |
| `app/src/main/kotlin/com/mikasa/music/discovery/NewReleases.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/NewReleases.kt` | 5749 | NewReleaseCatalog, NewReleaseSelection |
| `app/src/main/kotlin/com/mikasa/music/discovery/OnboardingArtists.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/OnboardingArtists.kt` | 1920 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/discovery/RapDiscovery.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/RapDiscovery.kt` | 22578 | marks, separators, key, italianRap, RapDiscovery |
| `app/src/main/kotlin/com/mikasa/music/discovery/WelcomePlaylist.kt` | `app/src/main/kotlin/com/mikasa/music/discovery/WelcomePlaylist.kt` | 1273 | cache, rememberWelcomePlaylist |
| `app/src/main/kotlin/com/mikasa/music/eq/AudioDeviceMonitor.kt` | `app/src/main/kotlin/com/mikasa/music/eq/AudioDeviceMonitor.kt` | 3299 | AudioOutput, AudioDeviceMonitor |
| `app/src/main/kotlin/com/mikasa/music/eq/EqDeviceManager.kt` | `app/src/main/kotlin/com/mikasa/music/eq/EqDeviceManager.kt` | 1389 | EqDeviceManager |
| `app/src/main/kotlin/com/mikasa/music/eq/EqualizerService.kt` | `app/src/main/kotlin/com/mikasa/music/eq/EqualizerService.kt` | 5507 | EqualizerService, EqualizerInfo |
| `app/src/main/kotlin/com/mikasa/music/eq/audio/CustomEqualizerAudioProcessor.kt` | `app/src/main/kotlin/com/mikasa/music/eq/audio/CustomEqualizerAudioProcessor.kt` | 11727 | CustomEqualizerAudioProcessor |
| `app/src/main/kotlin/com/mikasa/music/eq/data/EQProfileRepository.kt` | `app/src/main/kotlin/com/mikasa/music/eq/data/EQProfileRepository.kt` | 10282 | SavedEQProfile, EQProfileRepository |
| `app/src/main/kotlin/com/mikasa/music/eq/data/ParametricEQParser.kt` | `app/src/main/kotlin/com/mikasa/music/eq/data/ParametricEQParser.kt` | 893 | ParametricEQParser |
| `app/src/main/kotlin/com/mikasa/music/extensions/AlbumReleaseDate.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/AlbumReleaseDate.kt` | 590 | parseAlbumReleaseDate, List |
| `app/src/main/kotlin/com/mikasa/music/extensions/ContextExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/ContextExt.kt` | 1218 | Context |
| `app/src/main/kotlin/com/mikasa/music/extensions/CoroutineExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/CoroutineExt.kt` | 875 | SilentHandler, LoggingHandler |
| `app/src/main/kotlin/com/mikasa/music/extensions/FileExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/FileExt.kt` | 502 | InputStream, OutputStream |
| `app/src/main/kotlin/com/mikasa/music/extensions/MediaItemExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/MediaItemExt.kt` | 3704 | MediaItem, Song, SongItem, MediaMetadata |
| `app/src/main/kotlin/com/mikasa/music/extensions/PlayerExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/PlayerExt.kt` | 4210 | Player |
| `app/src/main/kotlin/com/mikasa/music/extensions/QueueExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/QueueExt.kt` | 3978 | Queue, PersistQueue |
| `app/src/main/kotlin/com/mikasa/music/extensions/StringExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/StringExt.kt` | 1277 | combiningDiacriticalMarksRegex, String, matchesNormalizedQuery |
| `app/src/main/kotlin/com/mikasa/music/extensions/UtilExt.kt` | `app/src/main/kotlin/com/mikasa/music/extensions/UtilExt.kt` | 254 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/listentogether/ListenTogetherActionReceiver.kt` | `app/src/main/kotlin/com/mikasa/music/listentogether/ListenTogetherActionReceiver.kt` | 1929 | ListenTogetherActionReceiver |
| `app/src/main/kotlin/com/mikasa/music/listentogether/ListenTogetherClient.kt` | `app/src/main/kotlin/com/mikasa/music/listentogether/ListenTogetherClient.kt` | 63752 | ListenTogetherClient |
| `app/src/main/kotlin/com/mikasa/music/listentogether/ListenTogetherManager.kt` | `app/src/main/kotlin/com/mikasa/music/listentogether/ListenTogetherManager.kt` | 75970 | ListenTogetherManager |
| `app/src/main/kotlin/com/mikasa/music/lyrics/BetterLyricsProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/BetterLyricsProvider.kt` | 1421 | BetterLyricsProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/BetterLyricsSillabaProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/BetterLyricsSillabaProvider.kt` | 1456 | BetterLyricsSillabaProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/BetterLyricsUnisonProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/BetterLyricsUnisonProvider.kt` | 1451 | BetterLyricsUnisonProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/JapaneseDictManager.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/JapaneseDictManager.kt` | 10444 | JapaneseDictManager |
| `app/src/main/kotlin/com/mikasa/music/lyrics/KuGouLyricsProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/KuGouLyricsProvider.kt` | 1090 | KuGouLyricsProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/LrcLibLyricsProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/LrcLibLyricsProvider.kt` | 1068 | LrcLibLyricsProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsHelper.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsHelper.kt` | 19501 | LyricsDebugLog, LyricsHelper, LyricsResult, LyricsWithProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsPlusProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsPlusProvider.kt` | 1258 | LyricsPlusProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsProvider.kt` | 772 | LyricsProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsProviderRegistry.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsProviderRegistry.kt` | 1788 | LyricsProviderRegistry |
| `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsTranslationHelper.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsTranslationHelper.kt` | 25024 | LyricsTranslationHelper |
| `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsUtils.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/LyricsUtils.kt` | 67687 | LINE_REGEX, TIME_REGEX, RICH_SYNC_LINE_REGEX, RICH_SYNC_WORD_REGEX, PAXSENIX_AGENT_LINE_REGEX, PAXSENIX_BG_LINE_REGEX |
| `app/src/main/kotlin/com/mikasa/music/lyrics/PaxsenixLyricsProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/PaxsenixLyricsProvider.kt` | 2471 | PaxsenixLyricsProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/YouTubeLyricsProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/YouTubeLyricsProvider.kt` | 1319 | YouTubeLyricsProvider |
| `app/src/main/kotlin/com/mikasa/music/lyrics/YouTubeSubtitleLyricsProvider.kt` | `app/src/main/kotlin/com/mikasa/music/lyrics/YouTubeSubtitleLyricsProvider.kt` | 585 | YouTubeSubtitleLyricsProvider |
| `app/src/main/kotlin/com/mikasa/music/models/MediaMetadata.kt` | `app/src/main/kotlin/com/mikasa/music/models/MediaMetadata.kt` | 4946 | MediaMetadata, Song, SongItem, EpisodeItem |
| `app/src/main/kotlin/com/mikasa/music/models/MonthlyReveriePlatform.kt` | `app/src/main/kotlin/com/mikasa/music/models/MonthlyReveriePlatform.kt` | 1539 | YearMonth, completedReverieMonths, firstFullReverieMonth, coveredReverieMonths, homeReverieMonth, ReverieMonth |
| `app/src/main/kotlin/com/mikasa/music/models/PersistPlayerState.kt` | `app/src/main/kotlin/com/mikasa/music/models/PersistPlayerState.kt` | 478 | PersistPlayerState |
| `app/src/main/kotlin/com/mikasa/music/models/PersistQueue.kt` | `app/src/main/kotlin/com/mikasa/music/models/PersistQueue.kt` | 1426 | PersistQueue, QueueType, QueueData |
| `app/src/main/kotlin/com/mikasa/music/models/ReverieEditionPlatform.kt` | `app/src/main/kotlin/com/mikasa/music/models/ReverieEditionPlatform.kt` | 406 | reverieEdition, reverieChapterOrder |
| `app/src/main/kotlin/com/mikasa/music/models/ReveriePalettePlatform.kt` | `app/src/main/kotlin/com/mikasa/music/models/ReveriePalettePlatform.kt` | 523 | reverieMonthPalette, reverieChapterPalettes |
| `app/src/main/kotlin/com/mikasa/music/models/ReverieRecap.kt` | `app/src/main/kotlin/com/mikasa/music/models/ReverieRecap.kt` | 6985 | ReverieGenre, ReverieRank, ReverieRecap, rankReverieGenres, createReverieRecap |
| `app/src/main/kotlin/com/mikasa/music/playback/DownloadUtil.kt` | `app/src/main/kotlin/com/mikasa/music/playback/DownloadUtil.kt` | 20006 | Download, DownloadUtil |
| `app/src/main/kotlin/com/mikasa/music/playback/ExoDownloadService.kt` | `app/src/main/kotlin/com/mikasa/music/playback/ExoDownloadService.kt` | 4056 | ExoDownloadService |
| `app/src/main/kotlin/com/mikasa/music/playback/MediaLibrarySessionCallback.kt` | `app/src/main/kotlin/com/mikasa/music/playback/MediaLibrarySessionCallback.kt` | 38729 | MediaLibrarySessionCallback |
| `app/src/main/kotlin/com/mikasa/music/playback/MusicService.kt` | `app/src/main/kotlin/com/mikasa/music/playback/MusicService.kt` | 217812 | MusicService |
| `app/src/main/kotlin/com/mikasa/music/playback/PlaybackArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/playback/PlaybackArtwork.kt` | 9660 | PlaybackArtwork |
| `app/src/main/kotlin/com/mikasa/music/playback/PlayerConnection.kt` | `app/src/main/kotlin/com/mikasa/music/playback/PlayerConnection.kt` | 27663 | PlayerConnection |
| `app/src/main/kotlin/com/mikasa/music/playback/PreparedPreviewAudio.kt` | `app/src/main/kotlin/com/mikasa/music/playback/PreparedPreviewAudio.kt` | 6704 | PreparedPreviewAudio |
| `app/src/main/kotlin/com/mikasa/music/playback/ReverieAudio.kt` | `app/src/main/kotlin/com/mikasa/music/playback/ReverieAudio.kt` | 6889 | ReverieAudioFactory, ReverieAudio |
| `app/src/main/kotlin/com/mikasa/music/playback/SleepTimer.kt` | `app/src/main/kotlin/com/mikasa/music/playback/SleepTimer.kt` | 5860 | SleepTimer |
| `app/src/main/kotlin/com/mikasa/music/playback/VideoEdition.kt` | `app/src/main/kotlin/com/mikasa/music/playback/VideoEdition.kt` | 2275 | MediaMetadata, favoriteMetadataForEdition, proportionalVideoPosition, rankVideoEditions, isAllowedOfficialVideoTitle, isOfficialMusicVideoForArtist |
| `app/src/main/kotlin/com/mikasa/music/playback/VideoPlayback.kt` | `app/src/main/kotlin/com/mikasa/music/playback/VideoPlayback.kt` | 27882 | VideoPlaybackState, VideoPlayback |
| `app/src/main/kotlin/com/mikasa/music/playback/VideoRangeDataSource.kt` | `app/src/main/kotlin/com/mikasa/music/playback/VideoRangeDataSource.kt` | 4331 | VideoRangeDataSource |
| `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmReceiver.kt` | `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmReceiver.kt` | 1577 | MusicAlarmReceiver |
| `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmRescheduleReceiver.kt` | `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmRescheduleReceiver.kt` | 996 | MusicAlarmRescheduleReceiver |
| `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmScheduler.kt` | `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmScheduler.kt` | 4287 | MusicAlarmScheduler |
| `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmStore.kt` | `app/src/main/kotlin/com/mikasa/music/playback/alarm/MusicAlarmStore.kt` | 6236 | MusicAlarmEntry, MusicAlarmStore |
| `app/src/main/kotlin/com/mikasa/music/playback/audio/OnboardingDissolveAudioProcessor.kt` | `app/src/main/kotlin/com/mikasa/music/playback/audio/OnboardingDissolveAudioProcessor.kt` | 1978 | OnboardingDissolveAudioProcessor |
| `app/src/main/kotlin/com/mikasa/music/playback/audio/ScratchAudioProcessor.kt` | `app/src/main/kotlin/com/mikasa/music/playback/audio/ScratchAudioProcessor.kt` | 11252 | ScratchAudioProcessor |
| `app/src/main/kotlin/com/mikasa/music/playback/audio/SilenceDetectorAudioProcessor.kt` | `app/src/main/kotlin/com/mikasa/music/playback/audio/SilenceDetectorAudioProcessor.kt` | 4757 | SilenceDetectorAudioProcessor |
| `app/src/main/kotlin/com/mikasa/music/playback/audio/VisualizerTapAudioProcessor.kt` | `app/src/main/kotlin/com/mikasa/music/playback/audio/VisualizerTapAudioProcessor.kt` | 6527 | AudioBandLevels, VisualizerTapAudioProcessor |
| `app/src/main/kotlin/com/mikasa/music/playback/audio/VocalMixAudioProcessor.kt` | `app/src/main/kotlin/com/mikasa/music/playback/audio/VocalMixAudioProcessor.kt` | 6435 | VocalMixAudioProcessor |
| `app/src/main/kotlin/com/mikasa/music/playback/audio/VocalTimelineAudioSink.kt` | `app/src/main/kotlin/com/mikasa/music/playback/audio/VocalTimelineAudioSink.kt` | 2480 | VocalTimelineAudioSink |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/InnerTubeXResolver.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/InnerTubeXResolver.kt` | 17056 | InnerTubeXResolver |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/MeloPlayback.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/MeloPlayback.kt` | 4336 | MeloPlayback |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/JavaScriptUtil.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/JavaScriptUtil.kt` | 5228 | parseChallengeData, parseIntegrityTokenData, stringToU8, u8ToBase64, descramble, base64ToU8 |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenException.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenException.kt` | 634 | PoTokenException, BadWebViewException, buildExceptionForJsError |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenGenerator.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenGenerator.kt` | 7339 | PoTokenMinter, PoTokenGenerator |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenLog.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenLog.kt` | 640 | PoTokenLog |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenPage.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenPage.kt` | 9145 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenResult.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenResult.kt` | 361 | PoTokenResult |
| `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenWebView.kt` | `app/src/main/kotlin/com/mikasa/music/playback/melo/potoken/PoTokenWebView.kt` | 22603 | PoTokenWebView |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/AlbumRadioContinuation.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/AlbumRadioContinuation.kt` | 1756 | AlbumRadioContinuation |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/DailyChartQueue.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/DailyChartQueue.kt` | 1816 | DailyChartQueue |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/EmptyQueue.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/EmptyQueue.kt` | 501 | EmptyQueue |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/LibraryRotationQueue.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/LibraryRotationQueue.kt` | 2173 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/ListQueue.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/ListQueue.kt` | 771 | ListQueue |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/LocalAlbumRadio.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/LocalAlbumRadio.kt` | 1403 | LocalAlbumRadio |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/Queue.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/Queue.kt` | 2503 | Queue, List, MediaItem |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/YouTubeAlbumRadio.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/YouTubeAlbumRadio.kt` | 1550 | YouTubeAlbumRadio |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/YouTubePlaylistQueue.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/YouTubePlaylistQueue.kt` | 2911 | YouTubePlaylistQueue |
| `app/src/main/kotlin/com/mikasa/music/playback/queues/YouTubeQueue.kt` | `app/src/main/kotlin/com/mikasa/music/playback/queues/YouTubeQueue.kt` | 4900 | YouTubeQueue |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/SpleeterNative.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/SpleeterNative.kt` | 5158 | SpleeterNative |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalDataSource.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalDataSource.kt` | 1664 | VocalDataSource |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalMediaDataSource.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalMediaDataSource.kt` | 1834 | VocalMediaDataSource |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalNativeRuntime.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalNativeRuntime.kt` | 6256 | VocalNativeRuntime |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalPcmDecoder.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalPcmDecoder.kt` | 6145 | VocalPcmDecoder |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalSeparation.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalSeparation.kt` | 15130 | VocalPreparation, VocalPreparationException, VocalSeparationState, VocalSeparation |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalStemWriter.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalStemWriter.kt` | 4043 | VocalStemWriter |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalStreamDecoder.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalStreamDecoder.kt` | 6700 | VocalStreamDecoder |
| `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalTimeline.kt` | `app/src/main/kotlin/com/mikasa/music/playback/vocals/VocalTimeline.kt` | 1571 | VocalTimeline |
| `app/src/main/kotlin/com/mikasa/music/quicksettings/MusicRecognizerTileService.kt` | `app/src/main/kotlin/com/mikasa/music/quicksettings/MusicRecognizerTileService.kt` | 1447 | MusicRecognizerTileService |
| `app/src/main/kotlin/com/mikasa/music/recognition/AudioResampler.kt` | `app/src/main/kotlin/com/mikasa/music/recognition/AudioResampler.kt` | 3725 | DecodedAudio, AudioResampler |
| `app/src/main/kotlin/com/mikasa/music/recognition/MusicRecognitionService.kt` | `app/src/main/kotlin/com/mikasa/music/recognition/MusicRecognitionService.kt` | 6683 | MusicRecognitionService |
| `app/src/main/kotlin/com/mikasa/music/recognition/RecognitionForegroundService.kt` | `app/src/main/kotlin/com/mikasa/music/recognition/RecognitionForegroundService.kt` | 12802 | RecognitionForegroundService |
| `app/src/main/kotlin/com/mikasa/music/recognition/RecognitionLaunchActivity.kt` | `app/src/main/kotlin/com/mikasa/music/recognition/RecognitionLaunchActivity.kt` | 1776 | RecognitionLaunchActivity |
| `app/src/main/kotlin/com/mikasa/music/repository/ChartDirectoryRepository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/ChartDirectoryRepository.kt` | 2990 | ChartDirectoryRepository |
| `app/src/main/kotlin/com/mikasa/music/repository/ChartListeningHistory.kt` | `app/src/main/kotlin/com/mikasa/music/repository/ChartListeningHistory.kt` | 988 | ChartListeningHistory |
| `app/src/main/kotlin/com/mikasa/music/repository/ChartPlaylistIdentity.kt` | `app/src/main/kotlin/com/mikasa/music/repository/ChartPlaylistIdentity.kt` | 1679 | ChartPlaylistIdentity, shouldUpdateSavedChart, chartRankingFingerprint, shouldReplaceSavedChart |
| `app/src/main/kotlin/com/mikasa/music/repository/DailyChartRepository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/DailyChartRepository.kt` | 12172 | DailyChartRepository |
| `app/src/main/kotlin/com/mikasa/music/repository/GlobalTop50Repository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/GlobalTop50Repository.kt` | 1025 | GlobalTop50Repository |
| `app/src/main/kotlin/com/mikasa/music/repository/MonthlyReverieRepository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/MonthlyReverieRepository.kt` | 4450 | MonthlyReverieRepository, LocalDate |
| `app/src/main/kotlin/com/mikasa/music/repository/NewReleasesRepository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/NewReleasesRepository.kt` | 42943 | NewReleasesRepository |
| `app/src/main/kotlin/com/mikasa/music/repository/PlaylistDraftRepository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/PlaylistDraftRepository.kt` | 15623 | PlaylistDraftRepository, MediaMetadata, playlistDraftRecommendations |
| `app/src/main/kotlin/com/mikasa/music/repository/SavedChartPlaylistRepository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/SavedChartPlaylistRepository.kt` | 2060 | SavedChartPlaylistRepository |
| `app/src/main/kotlin/com/mikasa/music/repository/SharedContentRepository.kt` | `app/src/main/kotlin/com/mikasa/music/repository/SharedContentRepository.kt` | 561 | SharedContentRepository |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AddToCategorySheet.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AddToCategorySheet.kt` | 11857 | AddToCategorySheet, CategoryRow, NewCategoryRow, CreateCategoryDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumCoverBackground.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumCoverBackground.kt` | 14065 | albumCoverSize, backdrops, rememberCollectionBackdrop, darken, CoverScroll, rememberCoverScroll |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumFilterBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumFilterBar.kt` | 176 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumHeader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumHeader.kt` | 9070 | AlbumTitleGap, CreatorAvatarSize, CreatorAvatarNameGap, creatorNameTextStyle, CreatorNameTextColor, AlbumTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumSleeve.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumSleeve.kt` | 5689 | AlbumSleeve |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumSleeveContour.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlbumSleeveContour.kt` | 649 | albumSleeveContour |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AlphabetSlider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AlphabetSlider.kt` | 6071 | CollapsedWidth, ExpandedWidth, AlphabetSlider |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AnimatedAlbumGradientBackground.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AnimatedAlbumGradientBackground.kt` | 21263 | WhiteMappedGray, DarkGrayBlack, FallbackColors, AlbumGradientStyle, rememberAlbumGradientTime, DrawScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AppNavigation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AppNavigation.kt` | 19909 | isRouteSelected, AppNavigationRail, AppNavigationBar, TopNavigationBar |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AppUpdateDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AppUpdateDialog.kt` | 9269 | AppUpdateDialog, AvailableUpdateActions |
| `app/src/main/kotlin/com/mikasa/music/ui/component/AppleMusicMotionArtworkPlayer.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/AppleMusicMotionArtworkPlayer.kt` | 9746 | AppleMusicMotionArtworkPlayer, ArtistMotionTextureView |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkFrost.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkFrost.kt` | 1028 | frostedArtistBitmap |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkLoader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkLoader.kt` | 33330 | ArtistArtworkLoader, squareArtistBitmap, ArtistArtworkEntryPoint, rememberArtistArtworkLoader, rememberArtistThumbnail |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkThumbnail.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistArtworkThumbnail.kt` | 566 | artistArtworkDownloadUrl |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistBackgroundScroll.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistBackgroundScroll.kt` | 1748 | ArtistBackgroundScrollState, rememberArtistBackgroundScroll |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistMixArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistMixArtwork.kt` | 5920 | ArtistMixArtwork, rememberHomeArtistMix |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPanelGesture.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPanelGesture.kt` | 4578 | FolioPanelGestureMotion, rememberFolioPanelGesture |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPhotoBlur.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPhotoBlur.kt` | 5330 | ArtistPhotoBlurEffects, ArtistCachedBlurredPhoto, ArtistCompatBlurredPhoto, ArtistPhotoBlurKernels |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPortraitDetector.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPortraitDetector.kt` | 2202 | ArtistPortraitDetector |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPortraitFinish.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPortraitFinish.kt` | 3303 | artistProfilePigment, Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPortraitTransition.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtistPortraitTransition.kt` | 18229 | ArtistPortraitNavigation, LocalArtistPortraitTransitionActive, LocalArtistPortraitNavigation, FolioArtistNavigationTransitions, LocalArtistControlMotion, Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtworkAmbientHalos.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtworkAmbientHalos.kt` | 1781 | DrawScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ArtworkHeaderGradientBackground.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ArtworkHeaderGradientBackground.kt` | 8248 | ArtworkHeaderPalettes, ArtworkHeaderGradientBackground |
| `app/src/main/kotlin/com/mikasa/music/ui/component/BetterAnimatedGradientBackground.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/BetterAnimatedGradientBackground.kt` | 12478 | rememberGradientElapsedTime, gradientAngle, BetterAnimatedGradientBackground, DrawScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/BigSeekBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/BigSeekBar.kt` | 2016 | BigSeekBar |
| `app/src/main/kotlin/com/mikasa/music/ui/component/BlackBorderCropTransformation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/BlackBorderCropTransformation.kt` | 2976 | BlackBorderCropTransformation |
| `app/src/main/kotlin/com/mikasa/music/ui/component/BottomSheet.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/BottomSheet.kt` | 24840 | LocalPlayerSheetGestureLock, BottomSheet, BottomSheetState, PlayerSheetSettleStiffness, rememberBottomSheetState, bottomSheetDragSlop |
| `app/src/main/kotlin/com/mikasa/music/ui/component/BottomSheetMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/BottomSheetMenu.kt` | 10656 | LocalMenuState, LocalSongMenuPopupState, LocalMenuActionScope, rememberMenuActionScope, MenuState, AnimatedBottomSheet |
| `app/src/main/kotlin/com/mikasa/music/ui/component/BottomSheetPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/BottomSheetPage.kt` | 1861 | LocalBottomSheetPageState, BottomSheetPageState, BottomSheetPage |
| `app/src/main/kotlin/com/mikasa/music/ui/component/CarouselPageIndicator.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/CarouselPageIndicator.kt` | 614 | CarouselPageIndicator |
| `app/src/main/kotlin/com/mikasa/music/ui/component/CategoryPills.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/CategoryPills.kt` | 2256 | CategoryFilterState, CategoryPillsRow, CategoryColorPresets, parseCategoryColor |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ChartCover.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ChartCover.kt` | 3829 | chartArtworkResource, ChartCover |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ChipsRow.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ChipsRow.kt` | 20772 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/ui/component/CollectionStatBadge.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/CollectionStatBadge.kt` | 485 | Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/CreatePlaylistDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/CreatePlaylistDialog.kt` | 3583 | CreatePlaylistDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/component/DebugBubble.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/DebugBubble.kt` | 10046 | syncStatusLabel, DebugBubble |
| `app/src/main/kotlin/com/mikasa/music/ui/component/DeferredHomeState.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/DeferredHomeState.kt` | 2700 | LocalHomeContentSnapshot, ObserveHomeContent |
| `app/src/main/kotlin/com/mikasa/music/ui/component/DetailEntrance.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/DetailEntrance.kt` | 7492 | LocalDetailMotion, EntranceSlot, DetailMotion, rememberDetailMotion, Modifier, dockPreview |
| `app/src/main/kotlin/com/mikasa/music/ui/component/DeviceCornerPanelShape.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/DeviceCornerPanelShape.kt` | 21032 | DeviceCornerInfo, physicalCornerProfile, readDeviceCorners, rememberDeviceCornerInfo, rememberDeviceMatchedBottomPanelShape, Path |
| `app/src/main/kotlin/com/mikasa/music/ui/component/Dialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/Dialog.kt` | 13578 | DefaultDialog, ActionPromptDialog, ListDialog, InfoLabel, TextFieldDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/component/DockNavigationIcon.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/DockNavigationIcon.kt` | 4308 | DockIconSize, PressSpec, bounce, ReleaseSpec, DockFaces, homeFaces |
| `app/src/main/kotlin/com/mikasa/music/ui/component/DraggableLyricsProviderList.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/DraggableLyricsProviderList.kt` | 4140 | DraggableLyricsProviderItem, DraggableLyricsProviderList |
| `app/src/main/kotlin/com/mikasa/music/ui/component/DraggableScrollBarOverlay.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/DraggableScrollBarOverlay.kt` | 10297 | DraggableScrollbar |
| `app/src/main/kotlin/com/mikasa/music/ui/component/EditableAccountAvatar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/EditableAccountAvatar.kt` | 5465 | EditableAccountAvatar, BoxScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/EditableCollectionTitle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/EditableCollectionTitle.kt` | 3689 | EditableCollectionTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/EmptyPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/EmptyPlaceholder.kt` | 3482 | EmptyPlaceholder, LibraryEmptyState |
| `app/src/main/kotlin/com/mikasa/music/ui/component/EnumDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/EnumDialog.kt` | 2812 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ExpandableSettingsSection.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ExpandableSettingsSection.kt` | 1090 | ExpandableSettingsSection |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ExpandableText.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ExpandableText.kt` | 3351 | LinkSegment, ExpandableText |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ExperimentalLyrics.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ExperimentalLyrics.kt` | 79936 | LyricsPillController, LyricsPill, LYRICS_ITEM_FALLBACK_HEIGHT_DP, LYRICS_ITEM_GAP_DP, LYRICS_FADE_TOP_DP, LYRICS_FADE_BOTTOM_DP |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ExportifyWebView.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ExportifyWebView.kt` | 42258 | PlaylistExportService, ExportifyPageError, ExportifyWebView, exportFile, isSpotifyArtworkUrl, ExportifyDownloadBridge |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FloatingBottomNavigation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FloatingBottomNavigation.kt` | 24695 | FloatingBottomNavigationHeight, BottomDockSelectionInset, BottomDockPressedSelectionInset, BottomDockHighlightLead, BottomDockHighlightTrail, FloatingBottomNavigation |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FloatingPill.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FloatingPill.kt` | 51669 | placeholderMediaMetadata, NavRowHeight, FloatingPillHeight, FloatingPillBottomSpacing, FolioMiniPlayerCoverSize, FolioBottomDockTouchTargetSize |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioDissolveAction.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioDissolveAction.kt` | 1322 | folioDissolveAction |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPerformanceMode.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPerformanceMode.kt` | 1814 | FolioLowPerformanceSurfaceColor, rememberFolioDeviceProfile, FolioEffect, AdvancedLyricsEffectsKey, LocalPerformance, rememberSimplifiedFolioEffect |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FrostBackdropInvalidation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FrostBackdropInvalidation.kt` | 3623 | FrostBackdropCaptureKey, Modifier, FrostBackdropCaptureNode, FrostBackdropChangesNode |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FrostedMiniPlayerBackdrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FrostedMiniPlayerBackdrop.kt` | 7018 | folioPlayerExpansionPhase, folioPlayerDockBottomSpacing, folioPlayerPanelCornerRadius, rememberFolioMinimalDockShape, FrostedPlayerNavigationBackdrop |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FrostedTopBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FrostedTopBar.kt` | 17391 | FrostBackdrop, Modifier, FrostBackdropObserverNode, LocalScreenFrostBackdrop, LocalScreenFrostBackground, rememberFrostBackdrop |
| `app/src/main/kotlin/com/mikasa/music/ui/component/GenreArtworkLoader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/GenreArtworkLoader.kt` | 14885 | GenreArtworkLoader, squareGenreArtwork, GenreArtworkEntryPoint, rememberGenreArtworkLoader, rememberGenreArtwork |
| `app/src/main/kotlin/com/mikasa/music/ui/component/GenreFilterChips.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/GenreFilterChips.kt` | 4467 | genreOrder, rememberGenreFilter |
| `app/src/main/kotlin/com/mikasa/music/ui/component/GlassPlaylistCover.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/GlassPlaylistCover.kt` | 7314 | GlassPlaylistCover |
| `app/src/main/kotlin/com/mikasa/music/ui/component/GridMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/GridMenu.kt` | 6438 | GridMenuItemHeight, GridMenu, LazyGridScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/HideOnScrollFAB.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/HideOnScrollFAB.kt` | 11310 | FolioFlatFAB, BoxScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/HomeEntrance.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/HomeEntrance.kt` | 828 | LocalHomeEntrance, HomeEntrance, rememberHomeEntrance |
| `app/src/main/kotlin/com/mikasa/music/ui/component/HomeFollowedReleases.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/HomeFollowedReleases.kt` | 5341 | PreloadHomeFollowedReleases, HomeFollowedReleases |
| `app/src/main/kotlin/com/mikasa/music/ui/component/IconButton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/IconButton.kt` | 3645 | ResizableIconButton, IconButton |
| `app/src/main/kotlin/com/mikasa/music/ui/component/IntegrationCard.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/IntegrationCard.kt` | 1216 | IntegrationCard, IntegrationCardItem |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioAnchoredSongMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioAnchoredSongMenu.kt` | 12756 | LocalSongMenuFooterHeight, SongMenuAnchor, SongMenuIconButton, Modifier, FolioAnchoredSongMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtistArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtistArtwork.kt` | 6288 | rememberFolioArtistArtwork, FolioArtistBackground, FolioArtistArtworkImage, artistArtworkMotionModifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtistEditorial.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtistEditorial.kt` | 7961 | rememberFolioArtistEditorialArtwork, FolioArtistEditorialMotion, Bitmap, FolioArtistEditorialTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtistPageSurface.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtistPageSurface.kt` | 1387 | FolioArtistPageSurface |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtworkColors.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtworkColors.kt` | 4121 | Bitmap, Color |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtworkSurface.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioArtworkSurface.kt` | 6238 | LocalArtworkBackgroundColor, LocalPageNavigationAppearance, LocalFloatingPanelAppearance, rememberFloatingPanelAppearance, PageNavigationAppearance, FolioArtworkSurface |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioBottomDockMotionAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioBottomDockMotionAndroid.kt` | 4051 | rememberFolioBottomDockMotion, Modifier, DockEntrance, LocalDockEntrance, rememberDockEntrance |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioChartArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioChartArtwork.kt` | 462 | chartCountryName, supportsChartMarket |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioCollectionExpansion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioCollectionExpansion.kt` | 39971 | NavBackStackEntry, CollectionExpansionSource, CollectionExpansionNavigation, LocalCollectionExpansionNavigation, LocalCollectionExpansionActive, LocalCollectionExpansionProgress |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioEntrance.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioEntrance.kt` | 2354 | FolioEntrance, GraphicsLayerScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioExpansionBackdrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioExpansionBackdrop.kt` | 14039 | FolioExpansionBackdrop, LocalFolioExpansionBackdrop, rememberExpansionBackdropBlurs, folioExpansionBackdropModifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioExpansionPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioExpansionPanel.kt` | 12436 | FolioExpansionContentMotion, LocalFolioExpansionContentMotion, rememberFolioExpansionMotion, Modifier, folioExpansionOverlayModifier, LayoutCoordinates |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioFolioMenuPolicy.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioFolioMenuPolicy.kt` | 2488 | folioActionOrder, isDestructiveFolioAction, folioActionSection, collectionPlaybackActions |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioFrozenBackdrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioFrozenBackdrop.kt` | 5147 | FolioFrozenBackdrop |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioGeneratedPlaylistHeader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioGeneratedPlaylistHeader.kt` | 1304 | FolioGeneratedPlaylistHeader |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioGrain.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioGrain.kt` | 5589 | grainTile, softGrainTile, folioGrainBrush, Modifier, DrawScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioNavigationIcon.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioNavigationIcon.kt` | 12340 | FolioNavigationIcon, NavigationGlyph, glyphPath, rectangle, GlyphSurface, HomeGlyph |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioOutlineIconButton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioOutlineIconButton.kt` | 1831 | FolioOutlineIconButton |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageHeaderLayout.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageHeaderLayout.kt` | 1329 | FolioPageHeaderLayout |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageLayout.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageLayout.kt` | 38653 | FolioPageLayoutDefaults, LocalPageControlsProgress, LocalFolioPageScrolling, LocalPageTitleTransition, LocalFolioPageTitleVisible, LocalFolioPageOverscrollPull |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageTitle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageTitle.kt` | 1179 | FolioPageTitle, FolioPageTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageTopBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPageTopBar.kt` | 6699 | LocalTopBarLowPerformanceSurfaceColor, FolioPageTopBar, Modifier, FolioPageTopBar |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPlaylistControlPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPlaylistControlPanel.kt` | 1258 | FolioPlaylistControlPanel |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPlaylistPageSections.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPlaylistPageSections.kt` | 2488 | LazyListScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPunchAnimationAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioPunchAnimationAndroid.kt` | 559 | rememberFolioPunchAnimation |
| `app/src/main/kotlin/com/mikasa/music/ui/component/FolioSearchBox.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/FolioSearchBox.kt` | 3879 | FolioSearchBoxHeight, FolioSearchBox, FolioSearchAction, Modifier, folioSearchLabelStyle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/Items.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/Items.kt` | 125849 | rememberAccountFavoriteSongIds, rememberSelectionProgress, VisualizerBarMinHeight, VisualizerBarDefaultHeight, VisualizerBarMaxHeightCap, AudioVisualizerBars |
| `app/src/main/kotlin/com/mikasa/music/ui/component/Library.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/Library.kt` | 15781 | LibraryArtistListItem, LibraryArtistGridItem, LibraryAlbumListItem, LibraryAlbumGridItem, LibraryContinueListeningAlbumItem, SuggestedFollowActions |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryFilterBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryFilterBar.kt` | 8142 | SortMenuChip, SortDirectionButton, LibraryViewTypeButton |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryGridPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryGridPage.kt` | 6790 | LibraryGridColumnRange, LibraryGridPage, LibraryListPage, LibraryNavigationControls, LibraryPageMenuAction, libraryGridMenuActions |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryLoadingSkeleton.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryLoadingSkeleton.kt` | 2572 | LibraryGridLoadingItem, LibraryRowLoadingItem |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryPageTemplate.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LibraryPageTemplate.kt` | 5702 | LibraryPageDefaults, LibrarySectionLabel, LibraryPlaybackActions, LibraryPlaybackAction, LibraryCollapsibleSectionLabel, LibraryFooterCount |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LibrarySearchHeader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LibrarySearchHeader.kt` | 3699 | LibrarySearchHeader, LibrarySearchEmptyPlaceholder |
| `app/src/main/kotlin/com/mikasa/music/ui/component/Lyrics.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/Lyrics.kt` | 3463 | Lyrics |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsCommon.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsCommon.kt` | 4160 | lyricsStaggeredScrollSpec, LyricsListItem, IntervalIndicator |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsComponents.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsComponents.kt` | 35246 | LyricsTranslationHeader, TranslationCard, LyricsActionOverlay, LyricsShareDialog, LyricsColorPickerDialog, LyricsApiSetupDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsImageCard.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsImageCard.kt` | 11077 | rememberAdjustedFontSize, LyricsImageCard |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsLine.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsLine.kt` | 37089 | easeOutCubic, smoothstep, lyricsAccentThreshold, lyricsWordDepth, lyricsLetterWave, lyricsWordGeometry |
| `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsShareStyle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/LyricsShareStyle.kt` | 1504 | LyricsShareStyle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/Menu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/Menu.kt` | 4154 | Material3MenuGroup, FolioMenuGroup, FolioMenuItemRow, MenuActionReadiness, Material3MenuItemData |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MiniPlayerFrostProfile.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MiniPlayerFrostProfile.kt` | 2014 | profile, miniPlayerFrostProfileShader |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MiniPlayerTrackMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MiniPlayerTrackMotion.kt` | 9153 | MiniPlayerTrackMotion, rememberTrackMotion, Modifier, TrackContent |
| `app/src/main/kotlin/com/mikasa/music/ui/component/NavigationTile.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/NavigationTile.kt` | 1934 | NavigationTile |
| `app/src/main/kotlin/com/mikasa/music/ui/component/NavigationTitle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/NavigationTitle.kt` | 15273 | NavigationTitle, FolioCategoryArrow, FolioCollapsibleSection |
| `app/src/main/kotlin/com/mikasa/music/ui/component/NewMenuComponents.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/NewMenuComponents.kt` | 9695 | NewActionButton, NewMenuItem, NewMenuSectionHeader, NewActionGrid, NewAction, NewMenuContent |
| `app/src/main/kotlin/com/mikasa/music/ui/component/NowPlayingStaticHeader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/NowPlayingStaticHeader.kt` | 2024 | NowPlayingStaticHeader |
| `app/src/main/kotlin/com/mikasa/music/ui/component/OriginalLyrics.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/OriginalLyrics.kt` | 109321 | OriginalLyrics, LyricsPreviewTime |
| `app/src/main/kotlin/com/mikasa/music/ui/component/PlaybackSleepTimerDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/PlaybackSleepTimerDialog.kt` | 4030 | PlaybackSleepTimerDialog, SleepTimer |
| `app/src/main/kotlin/com/mikasa/music/ui/component/PlaylistArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/PlaylistArtwork.kt` | 7586 | Modifier, PlaylistArtwork, playlistCoverPatterns |
| `app/src/main/kotlin/com/mikasa/music/ui/component/PlaylistArtworkBadge.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/PlaylistArtworkBadge.kt` | 9363 | OfficialPlaylistIconTint, wordmarkCache, contrastCache, wordmarkBitmap, ChartLightMask, isLightArtworkPixel |
| `app/src/main/kotlin/com/mikasa/music/ui/component/PlaylistImageActions.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/PlaylistImageActions.kt` | 3105 | rememberPlaylistCustomCover, playlistImageActions, playlistImageHeaderActions |
| `app/src/main/kotlin/com/mikasa/music/ui/component/Preference.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/Preference.kt` | 2312 | PreferenceEntry, SwitchPreference |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ProgressiveFrostEffect.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ProgressiveFrostEffect.kt` | 2379 | progressiveFrostEffect |
| `app/src/main/kotlin/com/mikasa/music/ui/component/RandomizeGridItem.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/RandomizeGridItem.kt` | 2092 | RandomizeGridItem |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieBackdrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieBackdrop.kt` | 2092 | rememberReverieMotionTime, ReverieBackdrop |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieComponents.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieComponents.kt` | 9590 | ReverieHomeCard, ReverieMonthSelector, ReverieArchiveDialog, ReverieAvailabilityCard, YearMonth |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieFilm.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieFilm.kt` | 6727 | reverieChapterTitle, ReverieFilmPainter |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieGestures.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieGestures.kt` | 3504 | Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ReveriePrintFigure.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ReveriePrintFigure.kt` | 382 | DrawScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ReveriePrintFinish.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ReveriePrintFinish.kt` | 443 | Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieScenes.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/ReverieScenes.kt` | 26657 | FilmInk, FilmBlue, FilmWine, FilmTitleFont, LocalReveriePalette, LocalReveriePaper |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SearchBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SearchBar.kt` | 10577 | TopSearch, SearchBarInputField, InputFieldHeight, TopAppBarVerticalPadding, TopAppBarHorizontalPadding, SearchBarIconOffsetX |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SelectionIndicator.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SelectionIndicator.kt` | 544 | SelectionIndicator |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SettingsBackTopBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SettingsBackTopBar.kt` | 2561 | gestureNavigationEnabled, FolioPageBackButton, FolioAdaptiveTopBar |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SettingsSleepTimerDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SettingsSleepTimerDialog.kt` | 27695 | decodeDayTimes, encodeDayTimes, WEEKDAY_INDICES, WEEKEND_INDICES, SleepTimerDialog, TimeRangeRow |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SharedHomeShelves.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedHomeShelves.kt` | 3381 | SharedHomeSectionTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SharedTransitionLocals.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SharedTransitionLocals.kt` | 1345 | LocalSharedTransitionScope, LocalAnimatedVisibilityScope, rememberAlbumCoverSharedModifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SongDropdownSelect.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SongDropdownSelect.kt` | 3163 | SongSelectDropdown |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SortHeader.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SortHeader.kt` | 4535 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SpeedDialGridItem.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SpeedDialGridItem.kt` | 4210 | SpeedDialGridItem |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SpotifyLibraryTile.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SpotifyLibraryTile.kt` | 3897 | SpotifyLibraryRow, SpotifyLibraryTile |
| `app/src/main/kotlin/com/mikasa/music/ui/component/SquigglySlider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/SquigglySlider.kt` | 10994 | SquigglySlider |
| `app/src/main/kotlin/com/mikasa/music/ui/component/StableFrostEffect.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/StableFrostEffect.kt` | 3995 | frostPassShader, frostSigma, frostGaussianKernel, stableFrostSamplePadding, stableFrostEffect |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolio.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolio.kt` | 42389 | MikasaFolio, LocalMikasaFolioScrimColor, LocalCompactFolioHeaderActions, LocalFolioControlsCompacted, MikasaFolioCompactControls, MikasaFolioDarkSurface |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioAlbumShelf.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioAlbumShelf.kt` | 2513 | MikasaFolioAlbumShelf |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioBackGesture.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioBackGesture.kt` | 5156 | MikasaFolioBackGestureState, rememberMikasaFolioBackGestureState, MikasaFolioBackGestureHandler, Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioButtons.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioButtons.kt` | 12069 | LocalFolioButtonBackdrop, MikasaFolioFrostedButton, Modifier, MikasaFolioActionReveal, MikasaFolioPrimaryButton, MikasaFolioSecondaryButton |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioChoiceMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioChoiceMenu.kt` | 2342 | FolioChoiceAnchor, MikasaFolioChoiceMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioCollectionControls.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioCollectionControls.kt` | 6430 | MikasaFolioCollectionSearchBox, MikasaFolioCollectionAction, MikasaFolioCollectionControlPanel, MikasaFolioCollectionActionButton, MikasaFolioCollectionPlayButton |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioContextMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioContextMenu.kt` | 7615 | folioContextActions, folioMenuAction, folioLibraryAction, MikasaFolioContextMenu, folioMenuArtwork |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioContextMenuAction.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioContextMenuAction.kt` | 2341 | MikasaFolioContextMenuAction |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioContextMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioContextMotion.kt` | 4871 | MikasaFolioContextMotion |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioControlPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioControlPanel.kt` | 2646 | MikasaFolioControlPanel |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioDialogs.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioDialogs.kt` | 12266 | MikasaFolioEditorDialog, MikasaFolioDialog, ColorScheme, FolioModalBackdrop, MikasaFolioAlertDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioDisplayHeadings.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioDisplayHeadings.kt` | 1626 | String, MikasaFolioDisplayHeadings |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioDragOverlay.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioDragOverlay.kt` | 8716 | MikasaFolioDragOverlayState, LocalFolioDragOverlay, MikasaFolioDragPanel, MikasaFolioDragOverlay, MikasaFolioDragHandle |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioMediaShelf.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioMediaShelf.kt` | 2227 | MikasaFolioMediaShelf |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioMenuItemAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioMenuItemAndroid.kt` | 1116 | MikasaFolioMenuItem |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlayerArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlayerArtwork.kt` | 2719 | youtubeSize, googleSize, appleSize, deezerSize, archiveSize, PerformanceState |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlayerPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlayerPanel.kt` | 4274 | MikasaFolioPlayerPanel |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlaylistComposer.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlaylistComposer.kt` | 17695 | MikasaFolioPlaylistComposer, MikasaFolioDraftSong, MikasaFolioDraftMessage |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlaylistPicker.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPlaylistPicker.kt` | 9310 | MikasaFolioPlaylistPicker |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPressProtocol.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioPressProtocol.kt` | 8132 | LocalMikasaFolioPressIndication, isExplicitTrackBlocked, Modifier, rememberMikasaFolioPressIndication, FolioContextPressNode |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioRankedSongRow.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioRankedSongRow.kt` | 1464 | MikasaFolioRankedSongRow |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioReleaseShelves.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioReleaseShelves.kt` | 9756 | MikasaFolioReleaseShelf, MikasaFolioReleaseAlbumShelf, MikasaFolioReleaseSpotlight |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioSection.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioSection.kt` | 12632 | LocalFolioSectionFastReveal, LocalFolioSectionEffect, BonesHost, HomeShelf, MikasaFolioSection |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioShelves.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioShelves.kt` | 8834 | MikasaFolioShelfTypography, MikasaFolioShelfHeader, MikasaFolioShelfSectionTitle, MikasaFolioInlineSelector |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioToast.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioToast.kt` | 7451 | MikasaFolioToast, Toast, MikasaFolioToastCenter, MikasaFolioToastHost |
| `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioWebView.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/MikasaFolioWebView.kt` | 9343 | MikasaFolioWebState, rememberMikasaFolioWebState, MikasaFolioWebState, MikasaFolioWebView |
| `app/src/main/kotlin/com/mikasa/music/ui/component/TabWelcome.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/TabWelcome.kt` | 4040 | LocalTabWelcome, TabWelcome, rememberTabWelcome, rememberAccountWelcome, Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/component/TimeTransfer.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/TimeTransfer.kt` | 4891 | TimeTransfer, formatMillis |
| `app/src/main/kotlin/com/mikasa/music/ui/component/TopScreenGradientBackground.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/TopScreenGradientBackground.kt` | 1264 | TopScreenGradientBackground |
| `app/src/main/kotlin/com/mikasa/music/ui/component/TrackAssociationPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/TrackAssociationPlaceholder.kt` | 2838 | TrackAssociationPlaceholder |
| `app/src/main/kotlin/com/mikasa/music/ui/component/TrackRowPresentation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/TrackRowPresentation.kt` | 2478 | trackDownloadStatus, cleanTrackTitle, formatTrackArtistCredits, formatAlbumTrackArtistCredits |
| `app/src/main/kotlin/com/mikasa/music/ui/component/TypewriterText.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/TypewriterText.kt` | 7557 | folioTypewriterStepMillis, TypewriterText |
| `app/src/main/kotlin/com/mikasa/music/ui/component/UpdateInterstitial.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/UpdateInterstitial.kt` | 11773 | InterstitialBlack, InterstitialInk, UpdateInterstitialScreen, InterstitialCaption, parseWhatsNewLines, stripInlineMarkdown |
| `app/src/main/kotlin/com/mikasa/music/ui/component/UpdateRoamingDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/UpdateRoamingDialog.kt` | 1539 | UpdateRoamingPrompt, UpdateRoamingDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/component/VolumeSlider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/VolumeSlider.kt` | 6547 | VolumeSliderDefaults, VolumeSlider, DrawScope |
| `app/src/main/kotlin/com/mikasa/music/ui/component/WavySlider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/WavySlider.kt` | 5842 | WavySlider |
| `app/src/main/kotlin/com/mikasa/music/ui/component/WelcomeArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/WelcomeArtwork.kt` | 4247 | WelcomeArtwork |
| `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/ButtonPlaceholderAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/ButtonPlaceholderAndroid.kt` | 565 | ButtonPlaceholder |
| `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/GridItemPlaceholder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/component/shimmer/GridItemPlaceholder.kt` | 1243 | GridItemPlaceHolder |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/AddToPlaylistDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/AddToPlaylistDialog.kt` | 4074 | AddToPlaylistDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/AddToPlaylistDialogOnline.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/AddToPlaylistDialogOnline.kt` | 3729 | AddToPlaylistDialogOnline |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/AlbumMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/AlbumMenu.kt` | 29503 | showAlbumMenuToast, AlbumMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/AlbumOtherVersionsCache.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/AlbumOtherVersionsCache.kt` | 723 | AlbumOtherVersionsCache |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/AlbumScreenMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/AlbumScreenMenu.kt` | 10234 | albumScreenMenuSections, openAlbumOnAmazon |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/ArtistMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/ArtistMenu.kt` | 3244 | ArtistMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/CsvColumnMappingDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/CsvColumnMappingDialog.kt` | 14752 | CsvColumnMappingDialog, ColumnSelector, CsvImportProgressDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/CustomThumbnailMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/CustomThumbnailMenu.kt` | 2383 | CustomThumbnailMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/ImportPlaylistDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/ImportPlaylistDialog.kt` | 2298 | ImportPlaylistDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/LoadingScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/LoadingScreen.kt` | 4024 | LoadingScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/LyricsMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/LyricsMenu.kt` | 17623 | LyricsMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/PlayerMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/PlayerMenu.kt` | 96037 | PlayerMenu, TempoPitchDialog, SpeedDialog, ListenTogetherDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/PlaylistMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/PlaylistMenu.kt` | 30816 | PlaylistMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/PlaylistScreenMenus.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/PlaylistScreenMenus.kt` | 34401 | LocalPlaylistMenu, AutoPlaylistMenu, TopPlaylistMenu, shareExportFile, ExportDialog, CachePlaylistMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/QueueMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/QueueMenu.kt` | 26284 | QueueMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/SelectionSongsMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/SelectionSongsMenu.kt` | 43160 | SelectionSongMenu, SelectionMediaMetadataMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/ShareSongDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/ShareSongDialog.kt` | 3734 | ShareSongDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/SongMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/SongMenu.kt` | 70094 | SongMenu, favoriteMenuItem, StackedArtistAvatars, SwitchTile, ArtistAlbumSwitchRow, ProminentActionRow |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeAlbumMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeAlbumMenu.kt` | 23311 | YouTubeAlbumMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeArtistMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeArtistMenu.kt` | 1569 | YouTubeArtistMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubePlaylistMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubePlaylistMenu.kt` | 42819 | YouTubePlaylistMenu, shareFile |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeSelectionSongMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeSelectionSongMenu.kt` | 17536 | YouTubeSelectionSongMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeSongMenu.kt` | `app/src/main/kotlin/com/mikasa/music/ui/menu/YouTubeSongMenu.kt` | 1682 | YouTubeSongMenu |
| `app/src/main/kotlin/com/mikasa/music/ui/player/Comments.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/Comments.kt` | 23371 | CommentsPanel, CommentRow, CommentComposeBar |
| `app/src/main/kotlin/com/mikasa/music/ui/player/ExplicitBadgeText.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/ExplicitBadgeText.kt` | 3689 | ExplicitBadgeText |
| `app/src/main/kotlin/com/mikasa/music/ui/player/FolioBridgeState.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioBridgeState.kt` | 1372 | FolioBridgeState, Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3DisplayHost.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3DisplayHost.kt` | 8092 | FolioMp3DisplayState, lyricsControlsFade, FolioMp3DisplayHost |
| `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Pages.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Pages.kt` | 61902 | FolioMp3QueueControls, Player, FolioMp3Queue, Modifier, Mp3QueueScrollConnection, Mp3QueueSectionTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Video.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioMp3Video.kt` | 15182 | FolioMp3Video |
| `app/src/main/kotlin/com/mikasa/music/ui/player/FolioPlayerEntrance.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioPlayerEntrance.kt` | 3458 | rememberPlayerOpening, PlayerOpening, rememberPlayerClock, rememberPlayerRows, Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/player/FolioTvLyrics.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/FolioTvLyrics.kt` | 15005 | FolioTvLyrics, TvLyricsWebView |
| `app/src/main/kotlin/com/mikasa/music/ui/player/ListenTogetherPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/ListenTogetherPanel.kt` | 23145 | FolioPlayerPanelHeader, ListenTogetherPanel, PanelCard, PanelAction, PanelSectionTitle, PanelField |
| `app/src/main/kotlin/com/mikasa/music/ui/player/LyricsVocalPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/LyricsVocalPanel.kt` | 4231 | LyricsVocalPanel |
| `app/src/main/kotlin/com/mikasa/music/ui/player/MiniPlayer.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/MiniPlayer.kt` | 30227 | ProgressState, MiniPlayer, NewMiniPlayer, NewMiniPlayerPlayButton, NewMiniPlayerSongInfo, PlayPauseIconButton |
| `app/src/main/kotlin/com/mikasa/music/ui/player/Mp3BackgroundPager.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/Mp3BackgroundPager.kt` | 3105 | Mp3BackgroundPager, Mp3BackgroundPages |
| `app/src/main/kotlin/com/mikasa/music/ui/player/Mp3LyricsStyle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/Mp3LyricsStyle.kt` | 6911 | Mp3LyricsStyleKey, rememberPlayerGradientArtwork, Mp3LyricsGradient, Mp3LyricsBackground, mp3ArtworkBrush |
| `app/src/main/kotlin/com/mikasa/music/ui/player/PlaybackError.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/PlaybackError.kt` | 7428 | PlaybackErrorBanner, buildDebugDump, getErrorCodeName |
| `app/src/main/kotlin/com/mikasa/music/ui/player/PlaybackErrorIndicator.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/PlaybackErrorIndicator.kt` | 2246 | PlaybackErrorIndicator |
| `app/src/main/kotlin/com/mikasa/music/ui/player/Player.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/Player.kt` | 110858 | BottomSheetPlayer, InlineLyricsView, PlayerPill, QueueArtworkStack, InlinePlayerPageFrame |
| `app/src/main/kotlin/com/mikasa/music/ui/player/Queue.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/Queue.kt` | 51013 | filterAutomix, InlineQueuePanel |
| `app/src/main/kotlin/com/mikasa/music/ui/player/Thumbnail.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/Thumbnail.kt` | 24846 | ThumbnailDimensions, MediaItemsData, calculateThumbnailDimensions, getMediaItems, getTextColor, getArtworkBorderColor |
| `app/src/main/kotlin/com/mikasa/music/ui/player/ThumbnailCarousel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/ThumbnailCarousel.kt` | 22670 | CarouselPeekPadding, CarouselPageSpacing, ThumbnailCarousel, CarouselSeekEffectOverlay |
| `app/src/main/kotlin/com/mikasa/music/ui/player/ThumbnailSnapUtils.kt` | `app/src/main/kotlin/com/mikasa/music/ui/player/ThumbnailSnapUtils.kt` | 2411 | ThumbnailSnapLayoutInfoProvider, calculateDistanceToDesiredSnapPosition |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/AccountScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/AccountScreen.kt` | 24927 | AccountScreen, androidx, SePlaylistAccountItem, PodcastAccountItem, PodcastChannelAccountItem |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/AlbumScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/AlbumScreen.kt` | 58121 | AlbumScreen, Song |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/BrowseScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/BrowseScreen.kt` | 7612 | BrowseScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/ButtonNavigationConfirmation.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/ButtonNavigationConfirmation.kt` | 8764 | ButtonNavigationConfirmation, alternativeApps, AlternativeMusicApps |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/CrashActivity.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/CrashActivity.kt` | 13179 | CrashActivity, CrashScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/DeviceExperienceGate.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/DeviceExperienceGate.kt` | 13921 | LocalSystemNavigationMode, DeviceExperienceGate, deviceExperienceBuildIdentity, GestureNavigationFlow, GestureSetupPage, GestureTutorialPage |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/DevicePerformancePage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/DevicePerformancePage.kt` | 3617 | DevicePerformancePage |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/ExploreScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/ExploreScreen.kt` | 8048 | ExploreScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/GenresScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/GenresScreen.kt` | 20722 | GENRE_LABEL_RESOURCES, TOP_15_GENRES, ALL_GENRES, GenresScreen, GenreChip |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/GestureWelcomePeek.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/GestureWelcomePeek.kt` | 2962 | GestureWelcomePeek |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/HeroCarouselSection.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/HeroCarouselSection.kt` | 18073 | HeroCardShape, HeroCardHeight, HeroPageEndInset, FeaturedBackground, HeroCarouselSection, VideoSectionTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/HistoryScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/HistoryScreen.kt` | 26207 | HistoryScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/HomeCharts.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/HomeCharts.kt` | 9698 | HomeCategory, StableHomeShelves, homeChartCards, HomeChartsShelf, HomeArtistMixShelf, HomePlaylistCard |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/HomePageTitle.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/HomePageTitle.kt` | 244 | homePageTitle |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/HomeScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/HomeScreen.kt` | 176650 | LazyItemScope, ForYouShelfSkeleton, HomeSimilarityTitle, HomeScreen, HomeScreenContent, HomeFeedLoadingShelf |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/HomeScrollPerformance.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/HomeScrollPerformance.kt` | 7279 | LaunchCountKey, SlowLaunchCountKey, HomePerformanceNoticeKey, LocalHomeScrollSample, MutablePreferences, HomeScrollSample |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/FolioMonthlyDrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/FolioMonthlyDrop.kt` | 15164 | rememberMonthlyDropTime, rememberCurrentMonthlyDrop, monthlyDropMonthLabel, monthlyDropTitle, FolioMonthlyDropHomeCard, FolioMonthlyDropScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/FolioScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/FolioScreen.kt` | 11174 | FolioFallbackColors, folioColorToHSL, folioHslToColor, folioHueTargetL, folioNormalizeColor, folioCalculateDistance |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/ListenTogetherScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/ListenTogetherScreen.kt` | 58847 | ListenTogetherScreen, NowPlayingHeader, NotConfiguredContent, HeaderSection, ConnectionStatusCard, RoomStatusCard |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/LoginScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/LoginScreen.kt` | 9261 | LoginScreen, YouTubeLoginPanel |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/MoodAndGenresScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/MoodAndGenresScreen.kt` | 3472 | MoodAndGenresScreen, MoodAndGenresButton, MoodAndGenresButtonHeight, MoodAndGenresPlaceholder |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/MusicImportScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/MusicImportScreen.kt` | 5814 | MusicImportScreen, MusicServiceButton |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/NavigationBuilder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/NavigationBuilder.kt` | 24676 | NavGraphBuilder, NavBackStackEntry, PortraitNavigationContent, englishResources |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/NavigationMotionIllustration.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/NavigationMotionIllustration.kt` | 3009 | LocalExperienceVisible, rememberNavigationIllustrationPhase, NavigationMotionIllustration |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/NewReleasesScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/NewReleasesScreen.kt` | 15092 | NewReleasesScreen, NewReleasesContent, ReleaseDiscoveryShelf, ReleaseHeading, releaseSectionTitle, releaseDetails |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingAccountPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingAccountPage.kt` | 9784 | OnboardingAccountPage |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingArtistPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingArtistPage.kt` | 6402 | SelectedArtistsSaver, OnboardingArtistPage |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingLaunchReveal.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingLaunchReveal.kt` | 312 | OnboardingLaunchOverlay |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingScreen.kt` | 6277 | OnboardingScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingWelcomeAudio.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingWelcomeAudio.kt` | 12123 | WelcomeAudioAttributes, Context, rememberOnboardingWelcomeAudio, WelcomePlayback |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingWelcomePage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/OnboardingWelcomePage.kt` | 21065 | PreviewTint, OnboardingWelcomeBackdrop, OnboardingWelcomePage, PreviewRecord, PreviewLyrics, PreviewTrack |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/PlaylistImportComponents.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/PlaylistImportComponents.kt` | 6437 | PlaylistImportCard, PlaylistImportDetail, PlaylistImportCover, PlaylistTrackMosaic |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/ReverieScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/ReverieScreen.kt` | 25478 | ReverieScreen, ReverieSheet, ReveriePlayback, ReverieFolioControls, ReverieTimeline |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/Screens.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/Screens.kt` | 1788 | Screens |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/SpotifyImportScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/SpotifyImportScreen.kt` | 13264 | SpotifyImportScreen, AppleMusicImportScreen, ServicePlaylistImportScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/StatsComponents.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/StatsComponents.kt` | 4823 | TopArtistCard, TopAlbumCard, TopSongCard, SectionHeader, StatsDataBox |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/StatsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/StatsScreen.kt` | 6048 | StatsScreen, OptionStats |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/VideoPlayerScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/VideoPlayerScreen.kt` | 1033 | VideoPlayerScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/YouTubeBrowseScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/YouTubeBrowseScreen.kt` | 11487 | YouTubeBrowseScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistAlbumsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistAlbumsScreen.kt` | 7047 | ArtistAlbumsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistDiscographyScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistDiscographyScreen.kt` | 10421 | DiscographyCategory, AlbumReleaseType, TYPE_ORDER, ArtistDiscographyScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistGameAudioService.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistGameAudioService.kt` | 891 | ArtistGameAudioService |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistGameScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistGameScreen.kt` | 25691 | formatTime, ArtistGameScreen, LoadingContent, NotEnoughSongsContent, ArtistAvatar, ReadyContent |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistHeaderStats.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistHeaderStats.kt` | 4701 | audience, monthlyAudience, ArtistHeaderStats, ArtistStatLine |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistItemsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistItemsScreen.kt` | 24874 | ArtistItemsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistScreen.kt` | 108936 | ArtistScreen, ArtistScreenContent, RecentAlbumPanel, formatExtendedDate, hasLargeAudience, formatSubscriberCount |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistSongsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/artist/ArtistSongsScreen.kt` | 12315 | ArtistSongsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqCurve.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqCurve.kt` | 1339 | EqCurve |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqEditorScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqEditorScreen.kt` | 42044 | CardShape, PillShape, SavedGreen, FlashRed, IconCycle, EqEditorScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqEditorViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqEditorViewModel.kt` | 14232 | EqEditorViewModel |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqualizerResponseCurve.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/EqualizerResponseCurve.kt` | 980 | EqualizerResponseCurve |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/VerticalGainSlider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/equalizer/VerticalGainSlider.kt` | 1758 | VerticalGainSlider |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/library/LibraryPodcastsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/library/LibraryPodcastsScreen.kt` | 37811 | LibraryPodcastsScreen, AutoPlaylistCard, PodcastEpisodePlaylistItem, PodcastEpisodePlaylistMenu, PodcastArtistChannelItem |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/library/LibraryScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/library/LibraryScreen.kt` | 139964 | LibraryCategory, librarySyncing, LibrarySyncInProgress, LibrarySearchAndActions, LibraryScreen, LibraryAlbumsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/ArtistMixScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/ArtistMixScreen.kt` | 8289 | ArtistMixScreen, WelcomePlaylistScreen, OfficialPlaylistContent |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/AutoPlaylistScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/AutoPlaylistScreen.kt` | 49369 | AutoPlaylistScreen, AutoPlaylistHeader, PlaylistType |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/DailyChartScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/DailyChartScreen.kt` | 9088 | chartTitle, chartDate, DailyChartScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/DailyChartsWorldScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/DailyChartsWorldScreen.kt` | 241 | DailyChartsWorldScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/LocalPlaylistScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/LocalPlaylistScreen.kt` | 48965 | LocalPlaylistScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/NewReleaseCharts.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/NewReleaseCharts.kt` | 11164 | isCurrentChart, homeChartMarkets, PreloadHomeCharts, NewReleaseChartsShelf, AllChartsScreen, rememberChartRegion |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/OnlinePlaylistScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/OnlinePlaylistScreen.kt` | 22413 | OnlinePlaylistScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistContent.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistContent.kt` | 17696 | PlaylistContentLayout, GeneratedPlaylistActions, rememberLivePlaylistActions, generatedPlaylistActions, PlaylistBookmarkButton, PlaylistSearch |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistCoverPickerActivity.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistCoverPickerActivity.kt` | 2879 | PlaylistCoverPickerActivity |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistDetail.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistDetail.kt` | 24155 | PlaylistDetailLayout, MikasaCreator, YouTubeMusicCreator, PlaylistDetailHeader, PlaylistControls, LazyItemScope |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistNotice.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/PlaylistNotice.kt` | 4192 | PlaylistNotice, PlaylistEditorialDescription |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/RapDiscoveryScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/RapDiscoveryScreen.kt` | 2574 | RapDiscoveryScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/TopPlaylistScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/playlist/TopPlaylistScreen.kt` | 22038 | TopPlaylistScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/podcast/OnlinePodcastScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/podcast/OnlinePodcastScreen.kt` | 19282 | OnlinePodcastScreen, PodcastHeader |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/recognition/RecognitionHistoryScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/recognition/RecognitionHistoryScreen.kt` | 8093 | RecognitionHistoryScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/recognition/RecognitionScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/recognition/RecognitionScreen.kt` | 34376 | RecognitionScreen, ReadyState, ListeningState, ProcessingState, SuccessState, NoMatchState |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/LocalSearchScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/LocalSearchScreen.kt` | 24764 | LocalSearchScreen, LazyListScope |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/OnlineSearchResult.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/OnlineSearchResult.kt` | 36548 | PlaylistItem, filterSectionTitleRes, YTItem, SearchFilters, SearchSectionTitle, SearchResultsStyle |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/OnlineSearchScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/OnlineSearchScreen.kt` | 56220 | OnlineSearchScreen, DiscoveryWeeklyPending, DiscoveryWeeklyCard, SuggestionItem |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/RapDiscoveryRows.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/RapDiscoveryRows.kt` | 4385 | RapDiscoveryRows, DiscoveryRow |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/RockModuleScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/RockModuleScreen.kt` | 5858 | RockModuleScreen, RockSongItem, RockPlaylistItem |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchArtistBackdrop.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchArtistBackdrop.kt` | 3134 | SearchArtistBackdrop |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchBackPull.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchBackPull.kt` | 2411 | SearchEditorPredictiveBack |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchGenreDataStoreKeys.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchGenreDataStoreKeys.kt` | 398 | SearchGenreDataStoreKeys |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchGenreGrid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchGenreGrid.kt` | 1683 | LazyListScope, SearchGenreGridBlock |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchRecallPanel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchRecallPanel.kt` | 18022 | SearchRecallPanel |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchRowOrder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchRowOrder.kt` | 1146 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchScene.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchScene.kt` | 42729 | SearchScene, SearchSceneArtworkSnapshot, SearchScenePage |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchScreen.kt` | 24618 | SearchScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchTextFieldAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/search/SearchTextFieldAndroid.kt` | 983 | SearchTextField |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedAudioService.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedAudioService.kt` | 5523 | WrappedAudioService |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedData.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedData.kt` | 2942 | WrappedRepository |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedEntryPoint.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedEntryPoint.kt` | 996 | LocalWrappedManager, WrappedEntryPoint, provideWrappedManager |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedManager.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedManager.kt` | 8369 | WrappedManager |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedScreen.kt` | 11752 | WrappedScreen, WrappedScreenContent |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/WrappedViewModel.kt` | 337 | WrappedViewModel |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/AlbumPages.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/AlbumPages.kt` | 2772 | WrappedTotalAlbumsScreen, WrappedTopAlbumScreen, WrappedTop5AlbumsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/ConclusionPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/ConclusionPage.kt` | 1041 | ConclusionPage |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/PlaylistPage.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/PlaylistPage.kt` | 2146 | PlaylistPage |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedIntro.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedIntro.kt` | 1268 | AutoResizingText, WrappedIntro |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedMinutesScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedMinutesScreen.kt` | 584 | WrappedMinutesScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedMinutesTease.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedMinutesTease.kt` | 655 | WrappedMinutesTease |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTop5ArtistsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTop5ArtistsScreen.kt` | 1044 | WrappedTop5ArtistsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTop5SongsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTop5SongsScreen.kt` | 934 | WrappedTop5SongsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTopArtistScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTopArtistScreen.kt` | 1270 | WrappedTopArtistScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTopSongScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTopSongScreen.kt` | 1275 | WrappedTopSongScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTotalArtistsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTotalArtistsScreen.kt` | 530 | WrappedTotalArtistsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTotalSongsScreen.kt` | `app/src/main/kotlin/com/mikasa/music/ui/screens/wrapped/pages/WrappedTotalSongsScreen.kt` | 516 | WrappedTotalSongsScreen |
| `app/src/main/kotlin/com/mikasa/music/ui/theme/PlayerColorExtractor.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/PlayerColorExtractor.kt` | 5212 | PlayerColorExtractor |
| `app/src/main/kotlin/com/mikasa/music/ui/theme/Theme.kt` | `app/src/main/kotlin/com/mikasa/music/ui/theme/Theme.kt` | 3718 | DefaultThemeColor, FolioTheme, ColorScheme, ColorSaver |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/AppBar.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/AppBar.kt` | 2792 | appBarScrollBehavior, AppBarScrollBehavior |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/ArtworkBorder.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ArtworkBorder.kt` | 811 | Modifier, DrawScope |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/FadingEdge.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/FadingEdge.kt` | 2617 | Modifier |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/FolioMotion.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/FolioMotion.kt` | 14382 | FolioTabEntrance, rememberReducedMotion, rememberResumeFadeAlpha, rememberEnterProgress, rememberEnterProgressState, rememberDiscreteProgress |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/LazyGridSnapLayoutInfoProvider.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/LazyGridSnapLayoutInfoProvider.kt` | 1532 | SnapLayoutInfoProvider, calculateDistanceToDesiredSnapPosition |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/NavControllerUtils.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/NavControllerUtils.kt` | 467 | NavController |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/ScrollUtils.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ScrollUtils.kt` | 2336 | LazyListState, LazyGridState, ScrollState |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/ShowMediaInfo.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ShowMediaInfo.kt` | 9598 | ShowMediaInfo |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/ShowOffsetDialog.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ShowOffsetDialog.kt` | 9065 | ShowOffsetDialog |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/ThumbnailPrefetch.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/ThumbnailPrefetch.kt` | 1132 | prefetchThumbnails |
| `app/src/main/kotlin/com/mikasa/music/ui/utils/YouTubeUtils.kt` | `app/src/main/kotlin/com/mikasa/music/ui/utils/YouTubeUtils.kt` | 315 | String |
| `app/src/main/kotlin/com/mikasa/music/utils/ArtistMetadataResolver.kt` | `app/src/main/kotlin/com/mikasa/music/utils/ArtistMetadataResolver.kt` | 8580 | ArtistMetadataResolver |
| `app/src/main/kotlin/com/mikasa/music/utils/AudioFormatSelection.kt` | `app/src/main/kotlin/com/mikasa/music/utils/AudioFormatSelection.kt` | 1771 | AudioFormatSelection |
| `app/src/main/kotlin/com/mikasa/music/utils/CoilBitmapLoader.kt` | `app/src/main/kotlin/com/mikasa/music/utils/CoilBitmapLoader.kt` | 2821 | CoilBitmapLoader |
| `app/src/main/kotlin/com/mikasa/music/utils/ComposeDebugUtils.kt` | `app/src/main/kotlin/com/mikasa/music/utils/ComposeDebugUtils.kt` | 3417 | Modifier, recomposeModifier |
| `app/src/main/kotlin/com/mikasa/music/utils/ComposeToImage.kt` | `app/src/main/kotlin/com/mikasa/music/utils/ComposeToImage.kt` | 25359 | ComposeToImage |
| `app/src/main/kotlin/com/mikasa/music/utils/CrashHandler.kt` | `app/src/main/kotlin/com/mikasa/music/utils/CrashHandler.kt` | 5721 | CrashHandler |
| `app/src/main/kotlin/com/mikasa/music/utils/DataStore.kt` | `app/src/main/kotlin/com/mikasa/music/utils/DataStore.kt` | 5608 | dataStoreLock, dataStores, Context, DataStore |
| `app/src/main/kotlin/com/mikasa/music/utils/DefaultNetworkState.kt` | `app/src/main/kotlin/com/mikasa/music/utils/DefaultNetworkState.kt` | 941 | DefaultNetworkState |
| `app/src/main/kotlin/com/mikasa/music/utils/DiagnosticLog.kt` | `app/src/main/kotlin/com/mikasa/music/utils/DiagnosticLog.kt` | 1374 | DiagnosticLog |
| `app/src/main/kotlin/com/mikasa/music/utils/DiscordRPC.kt` | `app/src/main/kotlin/com/mikasa/music/utils/DiscordRPC.kt` | 4188 | DiscordRPC |
| `app/src/main/kotlin/com/mikasa/music/utils/GenreProvider.kt` | `app/src/main/kotlin/com/mikasa/music/utils/GenreProvider.kt` | 1183 | GenreProvider |
| `app/src/main/kotlin/com/mikasa/music/utils/HomeFeedSnapshotStore.kt` | `app/src/main/kotlin/com/mikasa/music/utils/HomeFeedSnapshotStore.kt` | 1636 | HomeFeedSnapshotStore |
| `app/src/main/kotlin/com/mikasa/music/utils/IconUtils.kt` | `app/src/main/kotlin/com/mikasa/music/utils/IconUtils.kt` | 5433 | IconUtils |
| `app/src/main/kotlin/com/mikasa/music/utils/LocalAudioId.kt` | `app/src/main/kotlin/com/mikasa/music/utils/LocalAudioId.kt` | 783 | Uri, String |
| `app/src/main/kotlin/com/mikasa/music/utils/MiniPlayerSnapshotStore.kt` | `app/src/main/kotlin/com/mikasa/music/utils/MiniPlayerSnapshotStore.kt` | 2773 | MiniPlayerSnapshotStore |
| `app/src/main/kotlin/com/mikasa/music/utils/MonthlyDropPolicy.kt` | `app/src/main/kotlin/com/mikasa/music/utils/MonthlyDropPolicy.kt` | 1699 | MonthlyDropPolicy, MonthlyDropSchedule |
| `app/src/main/kotlin/com/mikasa/music/utils/NetworkConnectivityObserver.kt` | `app/src/main/kotlin/com/mikasa/music/utils/NetworkConnectivityObserver.kt` | 3928 | NetworkConnectivityObserver |
| `app/src/main/kotlin/com/mikasa/music/utils/NetworkUtils.kt` | `app/src/main/kotlin/com/mikasa/music/utils/NetworkUtils.kt` | 936 | isInternetAvailable |
| `app/src/main/kotlin/com/mikasa/music/utils/OfflineArtwork.kt` | `app/src/main/kotlin/com/mikasa/music/utils/OfflineArtwork.kt` | 4060 | OfflineArtwork |
| `app/src/main/kotlin/com/mikasa/music/utils/PerformanceModes.kt` | `app/src/main/kotlin/com/mikasa/music/utils/PerformanceModes.kt` | 4318 | PerformanceOption, Preferences, PerformanceModes |
| `app/src/main/kotlin/com/mikasa/music/utils/PlaylistCoverStore.kt` | `app/src/main/kotlin/com/mikasa/music/utils/PlaylistCoverStore.kt` | 2074 | playlistCoverId, playlistCoverKey |
| `app/src/main/kotlin/com/mikasa/music/utils/PlaylistExporter.kt` | `app/src/main/kotlin/com/mikasa/music/utils/PlaylistExporter.kt` | 7315 | PlaylistExporter, exportYouTubePlaylistAsCSV, exportYouTubePlaylistAsM3U, createExportFile, getFileUri, getExportFileUri |
| `app/src/main/kotlin/com/mikasa/music/utils/RecentPlaybackOrder.kt` | `app/src/main/kotlin/com/mikasa/music/utils/RecentPlaybackOrder.kt` | 1068 | RecentPlaybackOrder |
| `app/src/main/kotlin/com/mikasa/music/utils/ReverieImage.kt` | `app/src/main/kotlin/com/mikasa/music/utils/ReverieImage.kt` | 7584 | reverieArtworkPlaceholder, shareReverieImage, copyReverieImage |
| `app/src/main/kotlin/com/mikasa/music/utils/ScrobbleManager.kt` | `app/src/main/kotlin/com/mikasa/music/utils/ScrobbleManager.kt` | 2806 | ScrobbleManager |
| `app/src/main/kotlin/com/mikasa/music/utils/SearchHistoryUtils.kt` | `app/src/main/kotlin/com/mikasa/music/utils/SearchHistoryUtils.kt` | 577 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/utils/SecurePreferences.kt` | `app/src/main/kotlin/com/mikasa/music/utils/SecurePreferences.kt` | 1596 | SecurePreferences |
| `app/src/main/kotlin/com/mikasa/music/utils/SongLinkResolver.kt` | `app/src/main/kotlin/com/mikasa/music/utils/SongLinkResolver.kt` | 4132 | SharePlatform, SongLinkResolver |
| `app/src/main/kotlin/com/mikasa/music/utils/SuperProperties.kt` | `app/src/main/kotlin/com/mikasa/music/utils/SuperProperties.kt` | 1463 | SuperProperties |
| `app/src/main/kotlin/com/mikasa/music/utils/SyncUtils.kt` | `app/src/main/kotlin/com/mikasa/music/utils/SyncUtils.kt` | 102161 | SyncOperation, SyncStatus, SyncState, SyncUtils |
| `app/src/main/kotlin/com/mikasa/music/utils/SystemNavigation.kt` | `app/src/main/kotlin/com/mikasa/music/utils/SystemNavigation.kt` | 6790 | readSystemNavigationMode, rememberSystemNavigationMode, navigationSettingsIntents, canOpenNavigationSettings, openNavigationSettings |
| `app/src/main/kotlin/com/mikasa/music/utils/UpdateDownloader.kt` | `app/src/main/kotlin/com/mikasa/music/utils/UpdateDownloader.kt` | 9834 | UpdateDownloadState, UpdateDownloader |
| `app/src/main/kotlin/com/mikasa/music/utils/UpdateNetworkPolicy.kt` | `app/src/main/kotlin/com/mikasa/music/utils/UpdateNetworkPolicy.kt` | 2937 | UpdateNetworkPolicy |
| `app/src/main/kotlin/com/mikasa/music/utils/Updater.kt` | `app/src/main/kotlin/com/mikasa/music/utils/Updater.kt` | 12581 | ReleaseInfo, ReleaseAsset, Updater |
| `app/src/main/kotlin/com/mikasa/music/utils/Utils.kt` | `app/src/main/kotlin/com/mikasa/music/utils/Utils.kt` | 568 | reportException, setAppLocale |
| `app/src/main/kotlin/com/mikasa/music/utils/YTPlayerUtils.kt` | `app/src/main/kotlin/com/mikasa/music/utils/YTPlayerUtils.kt` | 38813 | YTPlayerUtils |
| `app/src/main/kotlin/com/mikasa/music/utils/cipher/CipherDeobfuscator.kt` | `app/src/main/kotlin/com/mikasa/music/utils/cipher/CipherDeobfuscator.kt` | 10370 | CipherDeobfuscator |
| `app/src/main/kotlin/com/mikasa/music/utils/cipher/CipherWebView.kt` | `app/src/main/kotlin/com/mikasa/music/utils/cipher/CipherWebView.kt` | 23425 | CipherWebView, CipherException |
| `app/src/main/kotlin/com/mikasa/music/utils/cipher/PlayerJsFetcher.kt` | `app/src/main/kotlin/com/mikasa/music/utils/cipher/PlayerJsFetcher.kt` | 9994 | PlayerJsFetcher |
| `app/src/main/kotlin/com/mikasa/music/utils/potoken/JavaScriptUtil.kt` | `app/src/main/kotlin/com/mikasa/music/utils/potoken/JavaScriptUtil.kt` | 5009 | parseChallengeData, parseIntegrityTokenData, stringToU8, u8ToBase64, descramble, base64ToU8 |
| `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenException.kt` | `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenException.kt` | 351 | PoTokenException, BadWebViewException, buildExceptionForJsError |
| `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenGenerator.kt` | `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenGenerator.kt` | 4013 | PoTokenGenerator |
| `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenResult.kt` | `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenResult.kt` | 142 | PoTokenResult |
| `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenWebView.kt` | `app/src/main/kotlin/com/mikasa/music/utils/potoken/PoTokenWebView.kt` | 13519 | PoTokenWebView |
| `app/src/main/kotlin/com/mikasa/music/utils/sabr/EjsNTransformSolver.kt` | `app/src/main/kotlin/com/mikasa/music/utils/sabr/EjsNTransformSolver.kt` | 10532 | EjsNTransformSolver |
| `app/src/main/kotlin/com/mikasa/music/utils/sabr/SabrException.kt` | `app/src/main/kotlin/com/mikasa/music/utils/sabr/SabrException.kt` | 131 | SabrException |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/SpotifyExportParser.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/SpotifyExportParser.kt` | 4284 | SpotifyExportParser |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/SpotifySongLookup.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/SpotifySongLookup.kt` | 704 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/AccountFavorites.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/AccountFavorites.kt` | 69007 | favoritesKey, isSpotifyPlaylistId, initialLibraryDate, AccountFavorites |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/Hashcash.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/Hashcash.kt` | 2570 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/Login5.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/Login5.kt` | 6626 | Login5ProtocolRefused, Login5Error, StoredCredential, LoginGrant, Login5 |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SessionVault.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SessionVault.kt` | 4036 | SessionVault |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifyAndroid.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifyAndroid.kt` | 552 | SpotifyAndroid |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifyFavoritesApi.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifyFavoritesApi.kt` | 18086 | SpotifyFavoritesApi |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifySession.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifySession.kt` | 9349 | SpotifySession, describeBandwidth, decodeHex |
| `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifyTransport.kt` | `app/src/main/kotlin/com/mikasa/music/utils/spotify/account/SpotifyTransport.kt` | 1741 | SpotifyAuthRequired, SpotifyTransport |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/AccountSettingsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/AccountSettingsViewModel.kt` | 3694 | AccountSettingsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/AccountViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/AccountViewModel.kt` | 5974 | AccountViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/AlbumViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/AlbumViewModel.kt` | 9529 | AlbumViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/AndroidPlaylistCategoryStore.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/AndroidPlaylistCategoryStore.kt` | 1932 | AndroidPlaylistCategoryStore |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistAlbumsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistAlbumsViewModel.kt` | 922 | ArtistAlbumsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistDiscographyViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistDiscographyViewModel.kt` | 8539 | DiscographyCategory, DiscographyBucket, AlbumItem, APPEARS_ON_TITLE_HINTS, ArtistDiscographyViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistGameViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistGameViewModel.kt` | 11442 | RoundResult, ArtistGameArtistInfo, GameUiState, randomSnippetPositionMs, ArtistGameViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistItemsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistItemsViewModel.kt` | 3610 | ArtistItemsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ArtistViewModel.kt` | 26386 | ArtistPageCache, prefetchArtistPage, AlbumReleaseType, RecentAlbumInfo, ArtistViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/AutoPlaylistViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/AutoPlaylistViewModel.kt` | 11185 | AutoPlaylistViewModel, sortCollectionSongs |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/BackupRestoreViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/BackupRestoreViewModel.kt` | 19290 | BackupPreviewInfo, CsvImportState, ConvertedSongLog, BackupRestoreViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/BrowseViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/BrowseViewModel.kt` | 1270 | BrowseViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/CachePlaylistViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/CachePlaylistViewModel.kt` | 3189 | CachePlaylistViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ChartDirectoryViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ChartDirectoryViewModel.kt` | 1899 | ChartDirectoryViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ChartsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ChartsViewModel.kt` | 2301 | ChartsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/CommentsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/CommentsViewModel.kt` | 10733 | CommentsStatus, CommentReplies, CommentsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/DailyChartViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/DailyChartViewModel.kt` | 5582 | ChartPlaybackError, DailyChartViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/DailyChartsHomeViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/DailyChartsHomeViewModel.kt` | 5775 | DailyChartsHomeViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ExploreViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ExploreViewModel.kt` | 3066 | ExploreViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/FollowedReleasesViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/FollowedReleasesViewModel.kt` | 2171 | FollowedReleasesViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/GlobalTop50ViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/GlobalTop50ViewModel.kt` | 4255 | GlobalTop50ViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/HistoryViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/HistoryViewModel.kt` | 4269 | HistoryViewModel, DateAgo |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/HomeViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/HomeViewModel.kt` | 130307 | FOR_YOU_THUMBNAIL_SIZE_SUFFIX, normalizeForYouAlbumTitle, normalizeForYouArtwork, HomeMixTitleMatchers, HomePage, HomeViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/LibraryOverview.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/LibraryOverview.kt` | 1258 | Kotlin UI module |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/LibraryViewModels.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/LibraryViewModels.kt` | 48137 | LibrarySongsViewModel, LibraryArtistsViewModel, deriveContinueListeningCandidates, Album, LibraryAlbumsViewModel, LibraryPlaylistsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ListenTogetherViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ListenTogetherViewModel.kt` | 2062 | ListenTogetherViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/LocalPlaylistViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/LocalPlaylistViewModel.kt` | 6932 | LocalPlaylistViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/LocalSearchViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/LocalSearchViewModel.kt` | 5229 | LocalSearchViewModel, LocalFilter, LocalSearchResult |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/LyricsMenuViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/LyricsMenuViewModel.kt` | 3228 | LyricsMenuViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/LyricsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/LyricsViewModel.kt` | 16297 | LyricsSearchStatus, LyricsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/MonthlyReverieViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/MonthlyReverieViewModel.kt` | 6768 | MonthlyReverieViewModel, ReverieFilmState |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/MoodAndGenresViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/MoodAndGenresViewModel.kt` | 491 | MoodAndGenresViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/NewReleasesViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/NewReleasesViewModel.kt` | 2730 | NewReleasesViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlinePlaylistViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlinePlaylistViewModel.kt` | 12869 | OnlinePlaylistViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlinePodcastViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlinePodcastViewModel.kt` | 5049 | OnlinePodcastViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlineSearchSuggestionViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlineSearchSuggestionViewModel.kt` | 11233 | OnlineSearchSuggestionViewModel, SearchSuggestionViewState |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlineSearchViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/OnlineSearchViewModel.kt` | 37864 | OnlineSearchViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/PlaylistCreationViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/PlaylistCreationViewModel.kt` | 11065 | PlaylistDraftState, PlaylistDraftError, PlaylistDraftSection, PlaylistCreationViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/PlaylistTrackResolver.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/PlaylistTrackResolver.kt` | 3046 | PlaylistTrackResolver |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/PlaylistsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/PlaylistsViewModel.kt` | 3394 | PlaylistAddState, PlaylistsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/RockModuleViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/RockModuleViewModel.kt` | 3042 | RockModuleState, RockModuleViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/SharedContentViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/SharedContentViewModel.kt` | 681 | SharedContentViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/SpotifyImportViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/SpotifyImportViewModel.kt` | 19215 | SpotifyImportViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/StatsViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/StatsViewModel.kt` | 6519 | StatsViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/ThemeViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/ThemeViewModel.kt` | 1137 | ThemeViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/TopPlaylistViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/TopPlaylistViewModel.kt` | 1963 | TopPlaylistViewModel |
| `app/src/main/kotlin/com/mikasa/music/viewmodels/YouTubeBrowseViewModel.kt` | `app/src/main/kotlin/com/mikasa/music/viewmodels/YouTubeBrowseViewModel.kt` | 7242 | YouTubeBrowseViewModel |

## 5. Widget Layer (7 Layouts, Drawables, Colors, XML Configs, Receivers & Service)

| Category | Reference Path | Target Path | Ref Bytes |
|---|---|---|---|

| Kotlin | `app/src/main/kotlin/com/mikasa/music/widget/MikasaWidgetManager.kt` | `app/src/main/kotlin/com/mikasa/music/widget/MikasaWidgetManager.kt` | 16354 |
| Kotlin | `app/src/main/kotlin/com/mikasa/music/widget/MusicRecognizerWidgetReceiver.kt` | `app/src/main/kotlin/com/mikasa/music/widget/MusicRecognizerWidgetReceiver.kt` | 14405 |
| Kotlin | `app/src/main/kotlin/com/mikasa/music/widget/MusicRecognizerWidgetService.kt` | `app/src/main/kotlin/com/mikasa/music/widget/MusicRecognizerWidgetService.kt` | 13697 |
| Kotlin | `app/src/main/kotlin/com/mikasa/music/widget/MusicWidgetReceiver.kt` | `app/src/main/kotlin/com/mikasa/music/widget/MusicWidgetReceiver.kt` | 2842 |
| Kotlin | `app/src/main/kotlin/com/mikasa/music/widget/TurntableWidgetReceiver.kt` | `app/src/main/kotlin/com/mikasa/music/widget/TurntableWidgetReceiver.kt` | 2353 |
| Drawable | `app/src/main/res/drawable/ic_widget_mic.xml` | `app/src/main/res/drawable/ic_widget_mic.xml` | 830 |
| Drawable | `app/src/main/res/drawable/ic_widget_pause.xml` | `app/src/main/res/drawable/ic_widget_pause.xml` | 299 |
| Drawable | `app/src/main/res/drawable/ic_widget_pause_low.xml` | `app/src/main/res/drawable/ic_widget_pause_low.xml` | 326 |
| Drawable | `app/src/main/res/drawable/ic_widget_pause_secondary.xml` | `app/src/main/res/drawable/ic_widget_pause_secondary.xml` | 326 |
| Drawable | `app/src/main/res/drawable/ic_widget_play.xml` | `app/src/main/res/drawable/ic_widget_play.xml` | 282 |
| Drawable | `app/src/main/res/drawable/ic_widget_play_low.xml` | `app/src/main/res/drawable/ic_widget_play_low.xml` | 309 |
| Drawable | `app/src/main/res/drawable/ic_widget_play_secondary.xml` | `app/src/main/res/drawable/ic_widget_play_secondary.xml` | 309 |
| Drawable | `app/src/main/res/drawable/ic_widget_skip_next.xml` | `app/src/main/res/drawable/ic_widget_skip_next.xml` | 323 |
| Drawable | `app/src/main/res/drawable/ic_widget_skip_previous.xml` | `app/src/main/res/drawable/ic_widget_skip_previous.xml` | 321 |
| Drawable | `app/src/main/res/drawable/ic_widget_star_nav.xml` | `app/src/main/res/drawable/ic_widget_star_nav.xml` | 384 |
| Drawable | `app/src/main/res/drawable/ic_widget_star_outline_nav.xml` | `app/src/main/res/drawable/ic_widget_star_outline_nav.xml` | 488 |
| Drawable | `app/src/main/res/drawable/widget_background.xml` | `app/src/main/res/drawable/widget_background.xml` | 387 |
| Drawable | `app/src/main/res/drawable/widget_like_button_bg.xml` | `app/src/main/res/drawable/widget_like_button_bg.xml` | 259 |
| Drawable | `app/src/main/res/drawable/widget_mic_button_bg.xml` | `app/src/main/res/drawable/widget_mic_button_bg.xml` | 326 |
| Drawable | `app/src/main/res/drawable/widget_mic_button_bg_active.xml` | `app/src/main/res/drawable/widget_mic_button_bg_active.xml` | 330 |
| Drawable | `app/src/main/res/drawable/widget_mic_pulse_1.xml` | `app/src/main/res/drawable/widget_mic_pulse_1.xml` | 428 |
| Drawable | `app/src/main/res/drawable/widget_mic_pulse_2.xml` | `app/src/main/res/drawable/widget_mic_pulse_2.xml` | 420 |
| Drawable | `app/src/main/res/drawable/widget_mic_pulse_3.xml` | `app/src/main/res/drawable/widget_mic_pulse_3.xml` | 424 |
| Drawable | `app/src/main/res/drawable/widget_mic_pulse_4.xml` | `app/src/main/res/drawable/widget_mic_pulse_4.xml` | 437 |
| Drawable | `app/src/main/res/drawable/widget_mic_pulse_idle.xml` | `app/src/main/res/drawable/widget_mic_pulse_idle.xml` | 315 |
| Drawable | `app/src/main/res/drawable/widget_play_button_circular.xml` | `app/src/main/res/drawable/widget_play_button_circular.xml` | 302 |
| Drawable | `app/src/main/res/drawable/widget_play_pill_bg.xml` | `app/src/main/res/drawable/widget_play_pill_bg.xml` | 221 |
| Drawable | `app/src/main/res/drawable/widget_player_default_art.xml` | `app/src/main/res/drawable/widget_player_default_art.xml` | 367 |
| Drawable | `app/src/main/res/drawable/widget_progress_clip.xml` | `app/src/main/res/drawable/widget_progress_clip.xml` | 229 |
| Drawable | `app/src/main/res/drawable/widget_progress_fill.xml` | `app/src/main/res/drawable/widget_progress_fill.xml` | 220 |
| Drawable | `app/src/main/res/drawable/widget_progress_track.xml` | `app/src/main/res/drawable/widget_progress_track.xml` | 220 |
| Drawable | `app/src/main/res/drawable/widget_turntable_default_art.xml` | `app/src/main/res/drawable/widget_turntable_default_art.xml` | 656 |
| Drawable | `app/src/main/res/drawable/widget_turntable_nav_bg.xml` | `app/src/main/res/drawable/widget_turntable_nav_bg.xml` | 246 |
| Drawable | `app/src/main/res/drawable/widget_turntable_play_bg.xml` | `app/src/main/res/drawable/widget_turntable_play_bg.xml` | 301 |
| Drawable | `app/src/main/res/drawable-night/widget_background.xml` | `app/src/main/res/drawable-night/widget_background.xml` | 398 |
| Drawable | `app/src/main/res/drawable-night/widget_play_pill_bg.xml` | `app/src/main/res/drawable-night/widget_play_pill_bg.xml` | 221 |
| Drawable | `app/src/main/res/drawable-night/widget_progress_fill.xml` | `app/src/main/res/drawable-night/widget_progress_fill.xml` | 220 |
| Drawable | `app/src/main/res/drawable-night/widget_progress_track.xml` | `app/src/main/res/drawable-night/widget_progress_track.xml` | 220 |
| Drawable | `app/src/main/res/drawable-night/widget_turntable_nav_bg.xml` | `app/src/main/res/drawable-night/widget_turntable_nav_bg.xml` | 246 |
| Drawable | `app/src/main/res/drawable-night/widget_turntable_play_bg.xml` | `app/src/main/res/drawable-night/widget_turntable_play_bg.xml` | 277 |
| Drawable | `app/src/main/res/drawable-night-v31/widget_background.xml` | `app/src/main/res/drawable-night-v31/widget_background.xml` | 371 |
| Drawable | `app/src/main/res/drawable-night-v31/widget_play_pill_bg.xml` | `app/src/main/res/drawable-night-v31/widget_play_pill_bg.xml` | 327 |
| Drawable | `app/src/main/res/drawable-night-v31/widget_progress_fill.xml` | `app/src/main/res/drawable-night-v31/widget_progress_fill.xml` | 246 |
| Drawable | `app/src/main/res/drawable-night-v31/widget_progress_track.xml` | `app/src/main/res/drawable-night-v31/widget_progress_track.xml` | 246 |
| Drawable | `app/src/main/res/drawable-night-v31/widget_turntable_nav_bg.xml` | `app/src/main/res/drawable-night-v31/widget_turntable_nav_bg.xml` | 247 |
| Drawable | `app/src/main/res/drawable-night-v31/widget_turntable_play_bg.xml` | `app/src/main/res/drawable-night-v31/widget_turntable_play_bg.xml` | 303 |
| Drawable | `app/src/main/res/drawable-v31/ic_widget_mic.xml` | `app/src/main/res/drawable-v31/ic_widget_mic.xml` | 864 |
| Drawable | `app/src/main/res/drawable-v31/widget_background.xml` | `app/src/main/res/drawable-v31/widget_background.xml` | 365 |
| Drawable | `app/src/main/res/drawable-v31/widget_mic_button_bg.xml` | `app/src/main/res/drawable-v31/widget_mic_button_bg.xml` | 355 |
| Drawable | `app/src/main/res/drawable-v31/widget_mic_button_bg_active.xml` | `app/src/main/res/drawable-v31/widget_mic_button_bg_active.xml` | 358 |
| Drawable | `app/src/main/res/drawable-v31/widget_mic_pulse_1.xml` | `app/src/main/res/drawable-v31/widget_mic_pulse_1.xml` | 418 |
| Drawable | `app/src/main/res/drawable-v31/widget_mic_pulse_2.xml` | `app/src/main/res/drawable-v31/widget_mic_pulse_2.xml` | 418 |
| Drawable | `app/src/main/res/drawable-v31/widget_mic_pulse_3.xml` | `app/src/main/res/drawable-v31/widget_mic_pulse_3.xml` | 416 |
| Drawable | `app/src/main/res/drawable-v31/widget_mic_pulse_4.xml` | `app/src/main/res/drawable-v31/widget_mic_pulse_4.xml` | 414 |
| Drawable | `app/src/main/res/drawable-v31/widget_play_pill_bg.xml` | `app/src/main/res/drawable-v31/widget_play_pill_bg.xml` | 327 |
| Drawable | `app/src/main/res/drawable-v31/widget_progress_fill.xml` | `app/src/main/res/drawable-v31/widget_progress_fill.xml` | 246 |
| Drawable | `app/src/main/res/drawable-v31/widget_progress_track.xml` | `app/src/main/res/drawable-v31/widget_progress_track.xml` | 246 |
| Drawable | `app/src/main/res/drawable-v31/widget_turntable_nav_bg.xml` | `app/src/main/res/drawable-v31/widget_turntable_nav_bg.xml` | 247 |
| Drawable | `app/src/main/res/drawable-v31/widget_turntable_play_bg.xml` | `app/src/main/res/drawable-v31/widget_turntable_play_bg.xml` | 303 |
| Layout | `app/src/main/res/layout/widget_compact_square.xml` | `app/src/main/res/layout/widget_compact_square.xml` | 1710 |
| Layout | `app/src/main/res/layout/widget_compact_wide.xml` | `app/src/main/res/layout/widget_compact_wide.xml` | 3393 |
| Layout | `app/src/main/res/layout/widget_music_player.xml` | `app/src/main/res/layout/widget_music_player.xml` | 4840 |
| Layout | `app/src/main/res/layout/widget_recognizer_compact.xml` | `app/src/main/res/layout/widget_recognizer_compact.xml` | 3417 |
| Layout | `app/src/main/res/layout/widget_recognizer_tiny.xml` | `app/src/main/res/layout/widget_recognizer_tiny.xml` | 1418 |
| Layout | `app/src/main/res/layout/widget_recognizer_wide.xml` | `app/src/main/res/layout/widget_recognizer_wide.xml` | 3499 |
| Layout | `app/src/main/res/layout/widget_turntable.xml` | `app/src/main/res/layout/widget_turntable.xml` | 2917 |
| Color | `app/src/main/res/values/widget_colors.xml` | `app/src/main/res/values/widget_colors.xml` | 1200 |
| Color | `app/src/main/res/values-night/widget_colors.xml` | `app/src/main/res/values-night/widget_colors.xml` | 1225 |
| Color | `app/src/main/res/values-night-v31/widget_colors.xml` | `app/src/main/res/values-night-v31/widget_colors.xml` | 835 |
| Color | `app/src/main/res/values-v31/widget_colors.xml` | `app/src/main/res/values-v31/widget_colors.xml` | 825 |
| ProviderXML | `app/src/main/res/xml/music_widget_info.xml` | `app/src/main/res/xml/music_widget_info.xml` | 541 |
| ProviderXML | `app/src/main/res/xml/recognizer_widget_info.xml` | `app/src/main/res/xml/recognizer_widget_info.xml` | 550 |
| ProviderXML | `app/src/main/res/xml/turntable_widget_info.xml` | `app/src/main/res/xml/turntable_widget_info.xml` | 461 |
| ProviderXML | `app/src/main/res/xml-v31/music_widget_info.xml` | `app/src/main/res/xml-v31/music_widget_info.xml` | 653 |
| ProviderXML | `app/src/main/res/xml-v31/recognizer_widget_info.xml` | `app/src/main/res/xml-v31/recognizer_widget_info.xml` | 662 |
| ProviderXML | `app/src/main/res/xml-v31/turntable_widget_info.xml` | `app/src/main/res/xml-v31/turntable_widget_info.xml` | 573 |

## 6. App Resources (`res/drawable`, `res/values`, `res/raw`, `res/xml`, `res/animator`)


### `res/drawable` (261 files)

- `app/src/main/res/drawable/account.xml` (963 B)
- `app/src/main/res/drawable/add.xml` (399 B)
- `app/src/main/res/drawable/add_bold.xml` (381 B)
- `app/src/main/res/drawable/add_circle.xml` (662 B)
- `app/src/main/res/drawable/album.xml` (917 B)
- `app/src/main/res/drawable/alphabet_cyrillic.xml` (670 B)
- `app/src/main/res/drawable/app_logo.xml` (2108 B)
- `app/src/main/res/drawable/arrow_back.xml` (552 B)
- `app/src/main/res/drawable/arrow_circle_down.xml` (666 B)
- `app/src/main/res/drawable/arrow_downward.xml` (375 B)
- `app/src/main/res/drawable/arrow_forward.xml` (407 B)
- `app/src/main/res/drawable/arrow_top_left.xml` (375 B)
- `app/src/main/res/drawable/arrow_upward.xml` (375 B)
- `app/src/main/res/drawable/artist.xml` (796 B)
- `app/src/main/res/drawable/backup.xml` (702 B)
- `app/src/main/res/drawable/baseline_event_repeat_24.xml` (620 B)
- `app/src/main/res/drawable/bedtime.xml` (628 B)
- `app/src/main/res/drawable/bluetooth.xml` (495 B)
- `app/src/main/res/drawable/bookmark_filled.xml` (382 B)
- `app/src/main/res/drawable/bookmark_outlined.xml` (410 B)
- `app/src/main/res/drawable/bug_report.xml` (1216 B)
- `app/src/main/res/drawable/buymeacoffee.xml` (6880 B)
- `app/src/main/res/drawable/cached.xml` (714 B)
- `app/src/main/res/drawable/cast.xml` (1140 B)
- `app/src/main/res/drawable/cast_connected.xml` (1046 B)
- `app/src/main/res/drawable/chart_flag_sd.xml` (1237 B)
- `app/src/main/res/drawable/check.xml` (336 B)
- `app/src/main/res/drawable/clear_all.xml` (417 B)
- `app/src/main/res/drawable/close.xml` (387 B)
- `app/src/main/res/drawable/cloud.xml` (1038 B)
- `app/src/main/res/drawable/comment.xml` (475 B)
- `app/src/main/res/drawable/content_copy.xml` (957 B)
- `app/src/main/res/drawable/contrast.xml` (418 B)
- `app/src/main/res/drawable/crop.xml` (378 B)
- `app/src/main/res/drawable/crown.xml` (1030 B)
- `app/src/main/res/drawable/delete.xml` (496 B)
- `app/src/main/res/drawable/delete_history.xml` (876 B)
- `app/src/main/res/drawable/discord.xml` (1354 B)
- `app/src/main/res/drawable/discover_tune.xml` (634 B)
- `app/src/main/res/drawable/dock_to_top.xml` (383 B)
- `app/src/main/res/drawable/done.xml` (351 B)
- `app/src/main/res/drawable/download.xml` (584 B)
- `app/src/main/res/drawable/downloaded_track.xml` (377 B)
- `app/src/main/res/drawable/drag_handle.xml` (376 B)
- `app/src/main/res/drawable/earbuds.xml` (842 B)
- `app/src/main/res/drawable/edit.xml` (608 B)
- `app/src/main/res/drawable/equalizer.xml` (417 B)
- `app/src/main/res/drawable/error.xml` (792 B)
- `app/src/main/res/drawable/expand_less.xml` (351 B)
- `app/src/main/res/drawable/expand_more.xml` (351 B)
- `app/src/main/res/drawable/explicit.xml` (467 B)
- `app/src/main/res/drawable/explore_outlined.xml` (1034 B)
- `app/src/main/res/drawable/eye.xml` (700 B)
- `app/src/main/res/drawable/fast_forward.xml` (466 B)
- `app/src/main/res/drawable/favorite.xml` (373 B)
- `app/src/main/res/drawable/favorite_border.xml` (477 B)
- `app/src/main/res/drawable/fire.xml` (501 B)
- `app/src/main/res/drawable/fullscreen.xml` (418 B)
- `app/src/main/res/drawable/game_controller.xml` (904 B)
- `app/src/main/res/drawable/github.xml` (995 B)
- `app/src/main/res/drawable/gradient.xml` (628 B)
- `app/src/main/res/drawable/graphic_eq.xml` (497 B)
- `app/src/main/res/drawable/grid_view.xml` (786 B)
- `app/src/main/res/drawable/grid_view_3.xml` (482 B)
- `app/src/main/res/drawable/group.xml` (1583 B)
- `app/src/main/res/drawable/group_add.xml` (1639 B)
- `app/src/main/res/drawable/group_filled.xml` (729 B)
- `app/src/main/res/drawable/group_outlined.xml` (970 B)
- `app/src/main/res/drawable/hard_drive.xml` (401 B)
- `app/src/main/res/drawable/headphones.xml` (459 B)
- `app/src/main/res/drawable/hide_image.xml` (523 B)
- `app/src/main/res/drawable/history.xml` (623 B)
- `app/src/main/res/drawable/home_filled.xml` (332 B)
- `app/src/main/res/drawable/home_outlined.xml` (556 B)
- `app/src/main/res/drawable/ic_alternative_archive.xml` (1172 B)
- `app/src/main/res/drawable/ic_alternative_mikasa.xml` (35079 B)
- `app/src/main/res/drawable/ic_alternative_UpstreamLyrics.xml` (1925 B)
- `app/src/main/res/drawable/ic_android_auto.xml` (978 B)
- `app/src/main/res/drawable/ic_dynamic_icon.xml` (476 B)
- `app/src/main/res/drawable/ic_heart.xml` (463 B)
- `app/src/main/res/drawable/ic_heart_outline.xml` (643 B)
- `app/src/main/res/drawable/ic_folio_arrow_up_right.xml` (468 B)
- `app/src/main/res/drawable/ic_folio_brush.xml` (547 B)
- `app/src/main/res/drawable/ic_folio_fast_forward_filled.xml` (341 B)
- `app/src/main/res/drawable/ic_folio_fullscreen_exit.xml` (360 B)
- `app/src/main/res/drawable/ic_folio_minimal_radio.xml` (643 B)
- `app/src/main/res/drawable/ic_folio_news_filled.xml` (593 B)
- `app/src/main/res/drawable/ic_folio_news_outlined.xml` (707 B)
- `app/src/main/res/drawable/ic_folio_pause.xml` (355 B)
- `app/src/main/res/drawable/ic_folio_pause_rounded.xml` (495 B)
- `app/src/main/res/drawable/ic_folio_play.xml` (313 B)
- `app/src/main/res/drawable/ic_folio_play_pause.xml` (377 B)
- `app/src/main/res/drawable/ic_folio_play_rounded.xml` (385 B)
- `app/src/main/res/drawable/ic_folio_quote.xml` (401 B)
- `app/src/main/res/drawable/ic_folio_skip_next.xml` (347 B)
- `app/src/main/res/drawable/ic_folio_skip_previous.xml` (347 B)
- `app/src/main/res/drawable/ic_launcher_background_v31.xml` (114 B)
- `app/src/main/res/drawable/ic_launcher_blue_background.xml` (264 B)
- `app/src/main/res/drawable/ic_launcher_coral_background.xml` (264 B)
- `app/src/main/res/drawable/ic_launcher_foreground_black.xml` (7153 B)
- `app/src/main/res/drawable/ic_launcher_fuchsia_background.xml` (699 B)
- `app/src/main/res/drawable/ic_launcher_graphite_background.xml` (153 B)
- `app/src/main/res/drawable/ic_launcher_lilac_background.xml` (264 B)
- `app/src/main/res/drawable/ic_launcher_orange_background.xml` (264 B)
- `app/src/main/res/drawable/ic_launcher_pulse_foreground.xml` (2110 B)
- `app/src/main/res/drawable/ic_launcher_pulse_foreground_black.xml` (2110 B)
- `app/src/main/res/drawable/ic_launcher_sage_background.xml` (699 B)
- `app/src/main/res/drawable/ic_launcher_silver_background.xml` (699 B)
- `app/src/main/res/drawable/ic_launcher_star_foreground.xml` (278 B)
- `app/src/main/res/drawable/ic_launcher_static_foreground.png` (18059 B)
- `app/src/main/res/drawable/ic_logo.xml` (2108 B)
- `app/src/main/res/drawable/ic_push_pin.xml` (378 B)
- `app/src/main/res/drawable/ic_splash_logo_dark.xml` (2108 B)
- `app/src/main/res/drawable/ic_splash_logo_dark_base.xml` (2108 B)
- `app/src/main/res/drawable/ic_splash_logo_light.xml` (2108 B)
- `app/src/main/res/drawable/ic_splash_logo_light_base.xml` (2108 B)
- `app/src/main/res/drawable/ic_mikasa_mark.xml` (2107 B)
- `app/src/main/res/drawable/ic_mikasa_mark_black.xml` (2109 B)
- `app/src/main/res/drawable/ic_mikasa_verified.xml` (813 B)
- `app/src/main/res/drawable/info.xml` (729 B)
- `app/src/main/res/drawable/insert_photo.xml` (445 B)
- `app/src/main/res/drawable/instagram.xml` (2238 B)
- `app/src/main/res/drawable/integration.xml` (831 B)
- `app/src/main/res/drawable/folio_wordmark.xml` (9792 B)
- `app/src/main/res/drawable/key.xml` (565 B)
- `app/src/main/res/drawable/language.xml` (1610 B)
- `app/src/main/res/drawable/language_japanese_latin.xml` (1764 B)
- `app/src/main/res/drawable/language_korean_latin.xml` (1247 B)
- `app/src/main/res/drawable/library_add.xml` (753 B)
- `app/src/main/res/drawable/library_add_check.xml` (665 B)
- `app/src/main/res/drawable/library_filter_lines.xml` (319 B)
- `app/src/main/res/drawable/library_mascot.xml` (28228 B)
- `app/src/main/res/drawable/library_music.xml` (676 B)
- `app/src/main/res/drawable/library_music_filled.xml` (669 B)
- `app/src/main/res/drawable/library_music_outlined.xml` (676 B)
- `app/src/main/res/drawable/linear_scale.xml` (653 B)
- `app/src/main/res/drawable/link.xml` (590 B)
- `app/src/main/res/drawable/list.xml` (908 B)
- `app/src/main/res/drawable/location_on.xml` (628 B)
- `app/src/main/res/drawable/lock.xml` (1158 B)
- `app/src/main/res/drawable/lock_open.xml` (1133 B)
- `app/src/main/res/drawable/login.xml` (606 B)
- `app/src/main/res/drawable/logout.xml` (461 B)
- `app/src/main/res/drawable/lyrics.xml` (1435 B)
- `app/src/main/res/drawable/lyrics_share_wordmark.xml` (183 B)
- `app/src/main/res/drawable/manage_search.xml` (758 B)
- `app/src/main/res/drawable/mic.xml` (493 B)
- `app/src/main/res/drawable/mini_player_pause_bold.xml` (499 B)
- `app/src/main/res/drawable/more_horiz.xml` (753 B)
- `app/src/main/res/drawable/more_time.xml` (939 B)
- `app/src/main/res/drawable/more_vert.xml` (753 B)
- `app/src/main/res/drawable/mp3_import_icon.xml` (2056 B)
- `app/src/main/res/drawable/music_note.xml` (475 B)
- `app/src/main/res/drawable/nav_bar.xml` (490 B)
- `app/src/main/res/drawable/navigate_next.xml` (507 B)
- `app/src/main/res/drawable/notification.xml` (568 B)
- `app/src/main/res/drawable/offline.xml` (683 B)
- `app/src/main/res/drawable/open_in_new.xml` (577 B)
- `app/src/main/res/drawable/palette.xml` (1069 B)
- `app/src/main/res/drawable/pause.xml` (499 B)
- `app/src/main/res/drawable/person.xml` (621 B)
- `app/src/main/res/drawable/play.xml` (367 B)
- `app/src/main/res/drawable/playlist_add.xml` (522 B)
- `app/src/main/res/drawable/playlist_play.xml` (810 B)
- `app/src/main/res/drawable/queue_music.xml` (629 B)
- `app/src/main/res/drawable/radio.xml` (858 B)
- `app/src/main/res/drawable/radio_button_checked.xml` (1036 B)
- `app/src/main/res/drawable/radio_button_unchecked.xml` (843 B)
- `app/src/main/res/drawable/refresh.xml` (645 B)
- `app/src/main/res/drawable/remove.xml` (335 B)
- `app/src/main/res/drawable/repeat.xml` (487 B)
- `app/src/main/res/drawable/repeat_on.xml` (656 B)
- `app/src/main/res/drawable/repeat_one.xml` (544 B)
- `app/src/main/res/drawable/repeat_one_on.xml` (713 B)
- `app/src/main/res/drawable/replay.xml` (709 B)
- `app/src/main/res/drawable/restore.xml` (680 B)
- `app/src/main/res/drawable/screenshot.xml` (1028 B)
- `app/src/main/res/drawable/search.xml` (534 B)
- `app/src/main/res/drawable/search_genre_batteria.xml` (29320 B)
- `app/src/main/res/drawable/search_genre_berretto.xml` (22208 B)
- `app/src/main/res/drawable/search_genre_chitarra.xml` (21760 B)
- `app/src/main/res/drawable/search_genre_disco_ball.xml` (23757 B)
- `app/src/main/res/drawable/search_genre_maracas.xml` (27304 B)
- `app/src/main/res/drawable/search_genre_sassofono.xml` (28350 B)
- `app/src/main/res/drawable/search_off.xml` (954 B)
- `app/src/main/res/drawable/security.xml` (529 B)
- `app/src/main/res/drawable/select_all.xml` (792 B)
- `app/src/main/res/drawable/settings.xml` (2031 B)
- `app/src/main/res/drawable/share.xml` (699 B)
- `app/src/main/res/drawable/shortcut_library.xml` (580 B)
- `app/src/main/res/drawable/shortcut_search.xml` (669 B)
- `app/src/main/res/drawable/shuffle.xml` (497 B)
- `app/src/main/res/drawable/shuffle_on.xml` (666 B)
- `app/src/main/res/drawable/similar.xml` (376 B)
- `app/src/main/res/drawable/skip_next.xml` (464 B)
- `app/src/main/res/drawable/skip_previous.xml` (464 B)
- `app/src/main/res/drawable/sliders.xml` (538 B)
- `app/src/main/res/drawable/slow_motion_video.xml` (841 B)
- `app/src/main/res/drawable/small_icon.xml` (1907 B)
- `app/src/main/res/drawable/speaker.xml` (539 B)
- `app/src/main/res/drawable/speed.xml` (1063 B)
- `app/src/main/res/drawable/spotify_logo.xml` (939 B)
- `app/src/main/res/drawable/star.xml` (410 B)
- `app/src/main/res/drawable/stats.xml` (708 B)
- `app/src/main/res/drawable/storage.xml` (540 B)
- `app/src/main/res/drawable/subscribe.xml` (746 B)
- `app/src/main/res/drawable/subscribed.xml` (734 B)
- `app/src/main/res/drawable/swipe.xml` (836 B)
- `app/src/main/res/drawable/sync.xml` (736 B)
- `app/src/main/res/drawable/tab.xml` (797 B)
- `app/src/main/res/drawable/telegram.xml` (745 B)
- `app/src/main/res/drawable/time_auto.xml` (1057 B)
- `app/src/main/res/drawable/timer.xml` (594 B)
- `app/src/main/res/drawable/timer_arrow_down.xml` (968 B)
- `app/src/main/res/drawable/token.xml` (682 B)
- `app/src/main/res/drawable/track_download.xml` (1063 B)
- `app/src/main/res/drawable/track_downloaded.xml` (748 B)
- `app/src/main/res/drawable/translate.xml` (618 B)
- `app/src/main/res/drawable/trending_up.xml` (439 B)
- `app/src/main/res/drawable/tune.xml` (636 B)
- `app/src/main/res/drawable/update.xml` (766 B)
- `app/src/main/res/drawable/upload.xml` (366 B)
- `app/src/main/res/drawable/volume_down.xml` (474 B)
- `app/src/main/res/drawable/volume_mute.xml` (414 B)
- `app/src/main/res/drawable/volume_off.xml` (728 B)
- `app/src/main/res/drawable/volume_off_pause.xml` (1177 B)
- `app/src/main/res/drawable/volume_up.xml` (598 B)
- `app/src/main/res/drawable/warning.xml` (559 B)
- `app/src/main/res/drawable/wifi_proxy.xml` (909 B)
- `app/src/main/res/drawable/wrapped_playlistv1.png` (87944 B)
- `app/src/main/res/drawable/wrapped_playlistv2.png` (215995 B)
- `app/src/main/res/drawable/youtube_music_logo.xml` (614 B)

### `res/values` (25 files)

- `app/src/main/res/values/account_sign_out_strings.xml` (150 B)
- `app/src/main/res/values/account_sync.xml` (1379 B)
- `app/src/main/res/values/album_deluxe_strings.xml` (120 B)
- `app/src/main/res/values/album_support_strings.xml` (440 B)
- `app/src/main/res/values/app_name.xml` (132 B)
- `app/src/main/res/values/colors.xml` (285 B)
- `app/src/main/res/values/discovery_strings.xml` (10304 B)
- `app/src/main/res/values/english_extracted_strings.xml` (1374 B)
- `app/src/main/res/values/hero_strings.xml` (203 B)
- `app/src/main/res/values/ic_launcher_background.xml` (207 B)
- `app/src/main/res/values/folio_strings.xml` (90829 B)
- `app/src/main/res/values/launcher_icon_strings.xml` (799 B)
- `app/src/main/res/values/localization_strings.xml` (11742 B)
- `app/src/main/res/values/mikasa_strings.xml` (45584 B)
- `app/src/main/res/values/minimal_player_strings.xml` (863 B)
- `app/src/main/res/values/navigation_choice_strings.xml` (963 B)
- `app/src/main/res/values/offline_strings.xml` (79 B)
- `app/src/main/res/values/onboarding_accounts.xml` (1654 B)
- `app/src/main/res/values/performance_modes.xml` (1946 B)
- `app/src/main/res/values/player_performance_strings.xml` (261 B)
- `app/src/main/res/values/storage_overview.xml` (2169 B)
- `app/src/main/res/values/strings.xml` (28633 B)
- `app/src/main/res/values/styles.xml` (3038 B)
- `app/src/main/res/values/values.xml` (119 B)

### `res/raw` (2 files)

- `app/src/main/res/raw/onboarding_blinding_lights.wav` (1536078 B)
- `app/src/main/res/raw/onboarding_blinding_lights_lyrics.lrc` (362 B)

### `res/xml` (10 files)

- `app/src/main/res/xml/automotive_app_desc.xml` (97 B)
- `app/src/main/res/xml/backup_rules.xml` (426 B)
- `app/src/main/res/xml/data_extraction_rules.xml` (960 B)
- `app/src/main/res/xml/locales_config.xml` (821 B)
- `app/src/main/res/xml/network_security_config.xml` (791 B)
- `app/src/main/res/xml/provider_paths.xml` (373 B)
- `app/src/main/res/xml/shortcuts.xml` (942 B)

### `res/animator` (1 files)

- `app/src/main/res/animator/splash_eye_blink.xml` (13524 B)

### `res/font` (6 files)

- `app/src/main/res/font/anton.ttf` (170812 B)
- `app/src/main/res/font/bbh_bartle.xml` (416 B)
- `app/src/main/res/font/bbh_bartle_regular.ttf` (17880 B)
- `app/src/main/res/font/dm_sans_variable.ttf` (240164 B)
- `app/src/main/res/font/inter_variable.ttf` (305912 B)
- `app/src/main/res/font/satoshi_variable.ttf` (127420 B)
