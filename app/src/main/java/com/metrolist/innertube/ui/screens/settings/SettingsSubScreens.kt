package com.metrolist.innertube.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

data class SettingsOptionEntry(
    val title: String,
    val subtitle: String,
    val initialChecked: Boolean? = null,
)

/**
 * Shared StarSound Folio Settings detail scaffold powering all 19 StarSound settings screens:
 * InterfaceSettings, PlayerSettings, ContentSettings, StorageSettings, PrivacySettings,
 * AboutScreen, MyAccountScreen, AiSettings, AiIntegrationControls, AlarmSettings,
 * AndroidAutoSettings, BackupAndRestore, DiscordLoginScreen, LastFMSettings,
 * ListenTogetherSettings, UpdaterSettings, RomanizationSettings, NotesScreen, RockModuleScreen.
 */
@Composable
fun StarSoundSettingsSubScreen(
    title: String,
    entries: List<SettingsOptionEntry>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        item(key = "settings_sub_bar_$title") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MikasaColors.SurfaceCard)
                        .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
            }
        }
        item(key = "settings_sub_card_$title") {
            Surface(
                shape = FolioShape(20.dp),
                color = MikasaColors.SurfaceCard,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                modifier = Modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    entries.forEachIndexed { idx, entry ->
                        var checked by remember(entry.title) { mutableStateOf(entry.initialChecked == true) }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.textPrimary,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = entry.subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                    ),
                                    color = MaterialTheme.colorScheme.textSecondary,
                                )
                            }
                            if (entry.initialChecked != null) {
                                Switch(
                                    checked = checked,
                                    onCheckedChange = { checked = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = MikasaColors.RedPrimary,
                                    ),
                                )
                            }
                        }
                        if (idx != entries.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.strokeItemSoft,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InterfaceSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Interface",
    listOf(
        SettingsOptionEntry("Pure Black AMOLED Canvas", "Uses #000000 background across Folio screens", true),
        SettingsOptionEntry("Crimson Red Accents", "Mikasa #E50914 primary accent language", true),
        SettingsOptionEntry("Continuous Squircle Corners", "FolioShape smoothing = 0.6f", true),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun PlayerSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Player",
    listOf(
        SettingsOptionEntry("3-Second Dual-Player Crossfade", "Smooth automatic ramp via MusicPlayerController", true),
        SettingsOptionEntry("SABR Streaming", "InnerTubeX SABR + QuackJS cipher extraction", true),
        SettingsOptionEntry("Circular Click Wheel", "StarSound IrideMp3Player tactile wheel", true),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun ContentSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Content",
    listOf(
        SettingsOptionEntry("Hide Explicit Tracks", "Filter explicit songs from home feed", false),
        SettingsOptionEntry("Hide Video Songs", "Audio-first music feed filtering", true),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun StorageSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Storage",
    listOf(
        SettingsOptionEntry("Room SQLite Cache", "22-table mikasa_starsound.db active"),
        SettingsOptionEntry("Coil 3 Disk Image Cache", "Artwork cached automatically on disk"),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun PrivacySettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Privacy",
    listOf(
        SettingsOptionEntry("Pause Listen History", "Stop recording Room play events", false),
        SettingsOptionEntry("Pause Search History", "Do not save recent queries", false),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun AboutScreen(versionName: String, bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "About Mikasa",
    listOf(
        SettingsOptionEntry("Version", "Mikasa v$versionName (com.mikasa.music)"),
        SettingsOptionEntry("Design System", "StarSound Folio · Satoshi + Anton + Monospace"),
        SettingsOptionEntry("Audio Engine", "InnerTubeX v0.14.0 + Media3 ExoPlayer"),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun MyAccountScreen(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "My Account",
    listOf(
        SettingsOptionEntry("Local Profile", "Unauthenticated guest session · Starred library stored locally"),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun AiSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "AI Integration",
    listOf(
        SettingsOptionEntry("Lyrics Translation", "Enable AI line-by-line translation overlay", false),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun AiIntegrationControls(bottomContentPadding: Dp, onBack: () -> Unit) = AiSettings(bottomContentPadding, onBack)

@Composable
fun AlarmSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Sleep & Alarm",
    listOf(
        SettingsOptionEntry("Sleep Timer Ready", "Gracefully pauses MusicPlayerController at expiry", true),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun AndroidAutoSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Android Auto",
    listOf(
        SettingsOptionEntry("MediaSession Car Controls", "Foreground Media3 session active", true),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun BackupAndRestore(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Backup & Restore",
    listOf(
        SettingsOptionEntry("Room Database Backup", "mikasa_starsound.db & starred preferences"),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun DiscordLoginScreen(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Discord RPC",
    listOf(
        SettingsOptionEntry("Kizzy Rich Presence", "Show currently playing track on Discord", false),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun LastFMSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Last.fm",
    listOf(
        SettingsOptionEntry("Scrobbling", "Send track plays to Last.fm", false),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun ListenTogetherSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Listen Together",
    listOf(
        SettingsOptionEntry("Synced Rooms", "Join or host synchronized listening rooms", false),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun UpdaterSettings(versionName: String, bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Updater",
    listOf(
        SettingsOptionEntry("Installed Version", "v$versionName"),
        SettingsOptionEntry("Auto Check on Launch", "Checks GitHub Releases via UpdateChecker", true),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun RomanizationSettings(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Romanization",
    listOf(
        SettingsOptionEntry("Romanize Non-Latin Lyrics", "Display transliterated text below synced lines", false),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun NotesScreen(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Notes",
    listOf(
        SettingsOptionEntry("Track & Album Notes", "Personal listening notes stored in Room"),
    ),
    bottomContentPadding,
    onBack,
)

@Composable
fun RockModuleScreen(bottomContentPadding: Dp, onBack: () -> Unit) = StarSoundSettingsSubScreen(
    "Rock Module",
    listOf(
        SettingsOptionEntry("Experimental Folio Transitions", "3D tilt-in depth entrance & squircle motion", true),
    ),
    bottomContentPadding,
    onBack,
)
