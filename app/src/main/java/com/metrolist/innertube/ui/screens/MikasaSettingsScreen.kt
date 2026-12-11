package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.MikasaColors

/**
 * Metrolist-inspired grouped Settings screen for Mikasa (Obsidian & Gold).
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
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        item(key = "settings_header") {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MikasaColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }

        // Mikasa Brand Banner Card
        item(key = "settings_brand") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF28200A), MikasaColors.SurfaceCard)
                            )
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MikasaColors.GoldPrimary,
                        contentColor = MikasaColors.Obsidian,
                        modifier = Modifier.size(54.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "Mikasa",
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Mikasa",
                            style = MaterialTheme.typography.titleLarge,
                            color = MikasaColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "v$versionName • com.mikasa.music",
                            style = MaterialTheme.typography.bodySmall,
                            color = MikasaColors.GoldChampagne,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Jetpack Compose • Material 3 Obsidian & Gold",
                            style = MaterialTheme.typography.labelSmall,
                            color = MikasaColors.TextSecondary,
                        )
                    }
                }
            }
        }

        // Playback & Engine Group
        item(key = "settings_engine") {
            SettingsGroupCard(title = "Audio & Streaming Engine") {
                SettingsRowItem(
                    icon = Icons.Rounded.GraphicEq,
                    title = "InnerTubeX v0.14.0 + QuackJS",
                    subtitle = "SABR streaming (allowSabr=true) + live Faraday player config",
                )
                HorizontalDivider(color = MikasaColors.BorderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "3-Second Dual-Player Crossfade",
                    subtitle = "Smooth automatic volume ramp between consecutive tracks",
                )
                HorizontalDivider(color = MikasaColors.BorderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.Headphones,
                    title = "Background MediaSession Service",
                    subtitle = "Foreground mediaPlayback service + Network WakeLock active",
                )
            }
        }

        // Library & Data Group
        item(key = "settings_data") {
            SettingsGroupCard(title = "Library & Storage") {
                SettingsRowItem(
                    icon = Icons.Rounded.Info,
                    title = "Saved Library",
                    subtitle = "$starredTracksCount starred tracks • $starredArtistsCount starred artists",
                    onClick = onRefreshFeed,
                    showChevron = true,
                )
                HorizontalDivider(color = MikasaColors.BorderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.DeleteSweep,
                    title = "Clear Search History",
                    subtitle = if (searchHistoryCount == 0) "No recent searches saved" else "$searchHistoryCount saved queries",
                    onClick = onClearSearchHistory,
                    showChevron = true,
                )
            }
        }

        // Updates Group
        item(key = "settings_updates") {
            SettingsGroupCard(title = "Updates") {
                SettingsRowItem(
                    icon = Icons.Rounded.SystemUpdate,
                    title = "Check for Mikasa Updates",
                    subtitle = "Installed version v$versionName • GitHub Releases",
                    onClick = onCheckForUpdate,
                    showChevron = true,
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MikasaColors.GoldPrimary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MikasaColors.SurfaceCard,
            border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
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
            shape = RoundedCornerShape(12.dp),
            color = MikasaColors.SurfaceActiveGold,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MikasaColors.GoldPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MikasaColors.TextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MikasaColors.TextSecondary,
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MikasaColors.TextMuted,
            )
        }
    }
}
