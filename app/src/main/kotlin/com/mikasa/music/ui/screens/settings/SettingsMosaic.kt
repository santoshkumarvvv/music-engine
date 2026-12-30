/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.ui.screens.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.imageLoader
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.R
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.ui.component.IrideFolio
import com.mikasa.music.ui.component.irideSurfaceGrain
import com.mikasa.music.ui.theme.FolioShape
import com.mikasa.music.ui.theme.SatoshiFontFamily
import com.mikasa.music.ui.theme.fillSubtle
import com.mikasa.music.ui.theme.textPrimary
import com.mikasa.music.ui.theme.textSecondary
import com.mikasa.music.ui.utils.formatFileSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val TileGap = 12.dp

@Composable
internal fun Modifier.settingsCardSurface(): Modifier {
    val shape = remember { FolioShape(18.dp) }
    return clip(shape)
        .background(MaterialTheme.colorScheme.fillSubtle)
        .irideSurfaceGrain(IrideFolio.BackgroundGrainOpacity)
}

private enum class SettingsTileCategory(
    val route: String,
    @StringRes val title: Int,
    @DrawableRes val symbol: Int,
    val accent: Color,
) {
    Playback(AppRoutes.SETTINGS_PLAYER, R.string.playback, R.drawable.play, Color(0xFF388AFF)),
    Interface(AppRoutes.SETTINGS_INTERFACE, R.string.interface_settings, R.drawable.palette, Color(0xFFFFAB20)),
    Content(AppRoutes.SETTINGS_CONTENT, R.string.content, R.drawable.library_music, Color(0xFF15D58A)),
    Storage(AppRoutes.SETTINGS_STORAGE, R.string.storage_heading, R.drawable.hard_drive, Color(0xFFAB67FF)),
}

internal fun String?.isSettingsTileRoute(): Boolean =
    SettingsTileCategory.entries.any { it.route == this }

@Composable
internal fun SettingsMosaic(
    reducedMotion: Boolean,
    navigate: (String) -> Unit,
) {
    @Composable
    fun Tile(category: SettingsTileCategory, modifier: Modifier = Modifier) {
        SettingsTile(category, modifier, reducedMotion) { navigate(category.route) }
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val singleColumn = maxWidth < 280.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        Column(verticalArrangement = Arrangement.spacedBy(TileGap)) {
            if (singleColumn) {
                SettingsTileCategory.entries.forEach { Tile(it) }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(TileGap),
                ) {
                    Tile(
                        SettingsTileCategory.Playback,
                        Modifier
                            .weight(1.05f)
                            .fillMaxHeight(),
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(TileGap),
                    ) {
                        Tile(SettingsTileCategory.Interface, Modifier.weight(1f))
                        Tile(SettingsTileCategory.Content, Modifier.weight(1f))
                    }
                }
                Tile(SettingsTileCategory.Storage)
            }
        }
    }
}

@Composable
private fun SettingsTile(
    category: SettingsTileCategory,
    modifier: Modifier,
    reducedMotion: Boolean,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val isPlayer = category == SettingsTileCategory.Playback
    val heading = tileSharedBounds(category.route, reducedMotion, title = true)
    val symbolScale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.92f else 1f,
        animationSpec = tween(durationMillis = if (pressed) 100 else 220),
        label = "settingsSymbolPress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(
                min = when (category) {
                    SettingsTileCategory.Playback -> 172.dp
                    SettingsTileCategory.Storage -> 124.dp
                    SettingsTileCategory.Interface, SettingsTileCategory.Content -> 94.dp
                },
            )
            .then(tileSharedBounds(category.route, reducedMotion))
            .clickable(
                interactionSource = interactions,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick,
            )
            .settingsCardSurface(),
    ) {
        val symbolMotion = Modifier.graphicsLayer {
            scaleX = symbolScale
            scaleY = symbolScale
        }
        if (category == SettingsTileCategory.Storage) {
            StorageContent(heading, symbolMotion)
            return@Box
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(symbolMotion),
        ) {
            Icon(
                painter = painterResource(category.symbol),
                contentDescription = null,
                tint = category.accent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .wrapContentSize(Alignment.TopEnd, unbounded = true)
                    .offset(
                        x = if (isPlayer) 55.dp else 9.dp,
                        y = if (isPlayer) (-58).dp else (-12).dp,
                    )
                    .size(if (isPlayer) 236.dp else 80.dp)
                    .graphicsLayer {
                        rotationZ = if (category == SettingsTileCategory.Interface) 12f else -12f
                    },
            )
        }
        Text(
            text = stringResource(category.title),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    start = 16.dp,
                    end = 12.dp,
                    top = if (isPlayer) 132.dp else 56.dp,
                    bottom = 15.dp,
                )
                .then(heading),
            style = settingsTitleStyle(),
            color = MaterialTheme.colorScheme.textPrimary,
        )
    }
}

@Composable
internal fun settingsTitleStyle() = MaterialTheme.typography.titleMedium.copy(
    fontFamily = SatoshiFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 21.sp,
    letterSpacing = (-0.55).sp,
)

@Composable
private fun BoxScope.StorageContent(heading: Modifier, symbolMotion: Modifier) {
    val service = LocalPlayerConnection.current?.service
    val context = LocalContext.current
    // Snapshot playerCache, downloadCache and Coil diskCache off the main thread.
    val used by produceState<Long?>(initialValue = null, service, context) {
        value = withContext(Dispatchers.IO) {
            val imageBytes = runCatching { context.imageLoader.diskCache?.size ?: 0L }.getOrDefault(0L)
            val playerBytes = if (service != null) {
                runCatching { service.playerCache.cacheSpace }.getOrDefault(0L)
            } else {
                0L
            }
            val downloadBytes = if (service != null) {
                runCatching { service.downloadCache.cacheSpace }.getOrDefault(0L)
            } else {
                0L
            }
            if (service == null && imageBytes == 0L) null else imageBytes + playerBytes + downloadBytes
        }
    }
    val amount = used?.let(::formatFileSize)
    val colors = MaterialTheme.colorScheme
    val unit = amount?.filter { it.isLetter() }.orEmpty()
    if (unit.isNotEmpty()) {
        val density = LocalDensity.current
        val measurer = rememberTextMeasurer()
        val watermarkStyle = settingsTitleStyle().copy(
            fontSize = with(density) { 100.dp.toSp() },
            lineHeight = 1.04.em,
            letterSpacing = (-0.07).em,
        )
        val measuredWidth = remember(unit, watermarkStyle) {
            measurer.measure(unit, watermarkStyle, softWrap = false).size.width
        }
        BoxWithConstraints(
            modifier = Modifier
                .matchParentSize()
                .then(symbolMotion)
                .clearAndSetSemantics {},
        ) {
            val scale = constraints.maxWidth * 0.56f / measuredWidth.coerceAtLeast(1)
            val typeSize = minOf(136.dp, maxWidth * 0.4f, 100.dp * scale)
            Text(
                text = unit,
                style = watermarkStyle.copy(fontSize = with(density) { typeSize.toSp() }),
                color = colors.fillSubtle,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                    .offset(x = typeSize * 0.155f, y = typeSize * 0.30f),
            )
        }
    }
    Column(
        modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(horizontal = 19.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                painter = painterResource(SettingsTileCategory.Storage.symbol),
                contentDescription = null,
                tint = SettingsTileCategory.Storage.accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(SettingsTileCategory.Storage.title),
                modifier = heading,
                style = settingsTitleStyle().copy(fontSize = 16.sp, letterSpacing = (-0.3).sp),
                color = colors.textSecondary,
            )
        }
        val usageDescription = amount?.let { stringResource(R.string.storage_space_used, it) }
        Text(
            text = amount ?: "—",
            modifier = Modifier.clearAndSetSemantics {
                if (usageDescription != null) contentDescription = usageDescription
            },
            style = settingsTitleStyle().copy(
                fontSize = 44.sp,
                lineHeight = 49.sp,
                letterSpacing = (-1.6).sp,
            ),
            color = colors.textPrimary,
        )
    }
}
