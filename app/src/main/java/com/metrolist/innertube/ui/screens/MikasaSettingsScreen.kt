package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IridePageLayout
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary

/**
 * StarSound-faithful Settings / Account Screen (matching StarSound account.webp)
 * adapted to Mikasa Pure Black + Crimson Red:
 * - Editorial IridePageLayout ("Settings")
 * - Circular Mikasa brand identity header
 * - Grouped FolioShape(20dp) obsidian cards with rounded-square icon tiles & monospace subtitles
 */
@Composable
fun MikasaSettingsScreen(
    versionName: String,
    starredTracksCount: Int,
    starredArtistsCount: Int,
    searchHistoryCount: Int,
    bottomContentPadding: Dp,
    onCheckForUpdate: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onRefreshFeed: () -> Unit,
    onOpenHistory: () -> Unit = {},
    onOpenMoodAndGenres: () -> Unit = {},
    onOpenLocalPlaylist: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onOpenRecognition: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenWrapped: () -> Unit = {},
    onOpenDailyCharts: () -> Unit = {},
    onOpenSettingsSub: (String) -> Unit = {},
) {
    val listState = rememberLazyListState()

    IridePageLayout(
        title = "Settings",
        state = listState,
        bottomPadding = bottomContentPadding + 28.dp,
    ) {
        // Brand Profile Header (matching StarSound account.webp avatar + name)
        item(key = "settings_brand") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(MikasaColors.RedBright, MikasaColors.RedPrimary, Color(0xFF420409))
                            )
                        )
                        .border(1.dp, MikasaColors.RedSubtleBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Mikasa",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Mikasa",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                    )
                    Text(
                        text = "v$versionName • com.mikasa.music",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                        ),
                        color = MikasaColors.RedSoft,
                    )
                    Text(
                        text = "StarSound Folio • Pure Black & Crimson",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                        ),
                        color = MaterialTheme.colorScheme.textSecondary,
                    )
                }
            }
        }

        // Playback & Engine Group
        item(key = "settings_engine") {
            SettingsGroupCard {
                SettingsRowItem(
                    icon = Icons.Rounded.GraphicEq,
                    iconBg = Color(0xFF3A161B),
                    iconTint = MikasaColors.RedBright,
                    title = "Equalizer & Audio",
                    subtitle = "5-band Parametric Curve · InnerTubeX SABR",
                    onClick = onOpenEqualizer,
                    showChevron = true,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.strokeItemSoft,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SettingsRowItem(
                    icon = Icons.Rounded.AutoAwesome,
                    iconBg = Color(0xFF2B1C2E),
                    iconTint = Color(0xFFD6A8FF),
                    title = "Music Recognition",
                    subtitle = "Identify tracks & jump straight to playback",
                    onClick = onOpenRecognition,
                    showChevron = true,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.strokeItemSoft,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SettingsRowItem(
                    icon = Icons.Rounded.Headphones,
                    iconBg = Color(0xFF1A2D28),
                    iconTint = Color(0xFF7BE0C3),
                    title = "Statistics & Wrapped",
                    subtitle = "Listening insights, top songs & Reverie recap",
                    onClick = onOpenStats,
                    showChevron = true,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.strokeItemSoft,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SettingsRowItem(
                    icon = Icons.Rounded.MusicNote,
                    iconBg = Color(0xFF2A181B),
                    iconTint = MikasaColors.RedSoft,
                    title = "World Daily Charts",
                    subtitle = "Global, India, US, UK, Japan & more",
                    onClick = onOpenDailyCharts,
                    showChevron = true,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.strokeItemSoft,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SettingsRowItem(
                    icon = Icons.Rounded.Info,
                    iconBg = Color(0xFF1B2430),
                    iconTint = Color(0xFF9AC5FF),
                    title = "Interface, Player & Privacy",
                    subtitle = "Theme, playback, backup, Discord & Last.fm",
                    onClick = { onOpenSettingsSub("interface") },
                    showChevron = true,
                )
            }
        }

        // Library & Data Group
        item(key = "settings_data") {
            SettingsGroupCard {
                SettingsRowItem(
                    icon = Icons.Rounded.Info,
                    iconBg = Color(0xFF202B3A),
                    iconTint = Color(0xFF9AC5FF),
                    title = "Saved Library & Starred",
                    subtitle = "$starredTracksCount starred tracks · $starredArtistsCount artists",
                    onClick = onOpenLocalPlaylist,
                    showChevron = true,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.strokeItemSoft,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SettingsRowItem(
                    icon = Icons.Rounded.GraphicEq,
                    iconBg = Color(0xFF2E1520),
                    iconTint = MikasaColors.RedSoft,
                    title = "Moods & Genres",
                    subtitle = "Explore curated StarSound mood categories",
                    onClick = onOpenMoodAndGenres,
                    showChevron = true,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.strokeItemSoft,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SettingsRowItem(
                    icon = Icons.Rounded.AutoAwesome,
                    iconBg = Color(0xFF1F2433),
                    iconTint = Color(0xFFAEC6FF),
                    title = "Listening History",
                    subtitle = "Room SQLite cached & played tracks",
                    onClick = onOpenHistory,
                    showChevron = true,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.strokeItemSoft,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SettingsRowItem(
                    icon = Icons.Rounded.DeleteSweep,
                    iconBg = Color(0xFF352418),
                    iconTint = Color(0xFFFFB87A),
                    title = "Search History",
                    subtitle = if (searchHistoryCount == 0) "No recent searches saved"
                    else "$searchHistoryCount saved queries · Tap to clear",
                    onClick = onClearSearchHistory,
                    showChevron = true,
                )
            }
        }

        // Updates Group
        item(key = "settings_updates") {
            SettingsGroupCard {
                SettingsRowItem(
                    icon = Icons.Rounded.SystemUpdate,
                    iconBg = Color(0xFF3A1217),
                    iconTint = MikasaColors.RedBright,
                    title = "Check for Updates",
                    subtitle = "Installed v$versionName · GitHub Releases",
                    onClick = onCheckForUpdate,
                    showChevron = true,
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    content: @Composable () -> Unit,
) {
    Surface(
        shape = FolioShape(20.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = false,
) {
    val rowModifier = if (onClick != null) {
        Modifier.fillMaxWidth().clickable(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }
    Row(
        modifier = rowModifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = FolioShape(12.dp),
            color = iconBg,
            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.10f)),
            modifier = Modifier.size(42.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 12.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.textTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
