package com.metrolist.innertube.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.InAppUpdateState
import com.metrolist.innertube.UpdateChecker
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeItemSoft
import java.util.Locale

/**
 * In-app Mikasa update popup card aligned strictly with v1.0.44's MikasaTheme + Folio design tokens:
 * - Zero composition overhead when Hidden so it never overrides or hides any v1.0.44 UI element
 * - Dark glass surface (MikasaColors.SurfaceGlass), FolioShape(18.dp), crimson accent border
 * - Top: version number + APK size in megabytes
 * - Middle: slim progress bar filling smoothly as the APK streams inside the app (or permission guidance)
 * - Bottom: one button ("Install", "Allow Installs" deep-linking to unknown-sources toggle, or "Retry")
 */
@Composable
fun InAppUpdatePopup(
    modifier: Modifier = Modifier,
) {
    val state by UpdateChecker.updateState.collectAsState()
    val currentState = state
    if (currentState is InAppUpdateState.Hidden) return

    val context = LocalContext.current
    val info = when (currentState) {
        is InAppUpdateState.Downloading -> currentState.info
        is InAppUpdateState.ReadyToInstall -> currentState.info
        is InAppUpdateState.PermissionRequired -> currentState.info
        is InAppUpdateState.Installing -> currentState.info
        is InAppUpdateState.Error -> currentState.info
        InAppUpdateState.Hidden -> return
    }

    val targetProgress = when (currentState) {
        is InAppUpdateState.Downloading -> currentState.progress.coerceIn(0f, 1f)
        is InAppUpdateState.ReadyToInstall -> 1f
        is InAppUpdateState.PermissionRequired -> 1f
        is InAppUpdateState.Installing -> 1f
        is InAppUpdateState.Error -> 0f
        InAppUpdateState.Hidden -> 0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 160),
        label = "update_download_progress",
    )

    val accentColor = MikasaColors.RedPrimary
    val cardShape = FolioShape(18.dp)
    val glassBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xF219181E),
                MikasaColors.SurfaceGlass,
                Color(0xF50B0A0D),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.64f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (currentState !is InAppUpdateState.Installing) {
                        UpdateChecker.dismissPopup()
                    }
                },
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            shape = cardShape,
            color = Color.Transparent,
            border = BorderStroke(1.2.dp, MikasaColors.RedSubtleBorder.copy(alpha = 0.85f)),
            shadowElevation = 20.dp,
        ) {
            Column(
                modifier = Modifier
                    .background(glassBrush, cardShape)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                // Top: version number + size in megabytes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentState is InAppUpdateState.PermissionRequired) {
                                "ALLOW INSTALLS"
                            } else {
                                "MIKASA UPDATE"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MikasaColors.RedBright,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "v${info.latestVersion}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MikasaColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    val sizeText = when {
                        currentState is InAppUpdateState.Downloading && currentState.totalBytes > 0L ->
                            formatMegabytes(currentState.totalBytes)
                        info.sizeMegabytesLabel.isNotEmpty() -> info.sizeMegabytesLabel
                        else -> "APK"
                    }
                    Surface(
                        shape = FolioShape(10.dp),
                        color = MikasaColors.SurfaceElevated,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.strokeItemSoft),
                    ) {
                        Text(
                            text = sizeText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MikasaColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Middle: slim progress bar filling as the APK streams inside the app
                val trackColor = Color.White.copy(alpha = 0.14f)
                val barColor = if (currentState is InAppUpdateState.Error) {
                    MikasaColors.ErrorRed
                } else {
                    accentColor
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(trackColor),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(barColor),
                    )
                }

                Spacer(Modifier.height(10.dp))

                val statusLine = when (currentState) {
                    is InAppUpdateState.Downloading -> {
                        val pct = (currentState.progress * 100f).toInt().coerceIn(0, 100)
                        if (currentState.totalBytes > 0L) {
                            "Downloading ${formatMegabytes(currentState.downloadedBytes)} / ${formatMegabytes(currentState.totalBytes)} ($pct%)"
                        } else {
                            "Downloading update ($pct%)"
                        }
                    }
                    is InAppUpdateState.ReadyToInstall -> "Ready to install"
                    is InAppUpdateState.PermissionRequired ->
                        "Enable 'Allow from this source' for Mikasa. Installation resumes automatically when you return."
                    is InAppUpdateState.Installing -> "Opening installer…"
                    is InAppUpdateState.Error -> currentState.message
                    InAppUpdateState.Hidden -> ""
                }
                Text(
                    text = statusLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                    ),
                    color = if (currentState is InAppUpdateState.Error) {
                        MikasaColors.ErrorRed
                    } else {
                        MikasaColors.TextSecondary
                    },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(18.dp))

                // Bottom: one button ("Install", "Allow Installs", or "Retry")
                val isError = currentState is InAppUpdateState.Error
                val isReady = currentState is InAppUpdateState.ReadyToInstall
                val isPermNeeded = currentState is InAppUpdateState.PermissionRequired
                val buttonEnabled = isReady || isPermNeeded || isError
                val buttonLabel = when (currentState) {
                    is InAppUpdateState.PermissionRequired -> "Allow Installs"
                    is InAppUpdateState.Error -> "Retry"
                    is InAppUpdateState.Installing -> "Installing…"
                    else -> "Install"
                }
                Button(
                    onClick = {
                        when (currentState) {
                            is InAppUpdateState.ReadyToInstall -> UpdateChecker.installDownloadedApk(context)
                            is InAppUpdateState.PermissionRequired -> UpdateChecker.openUnknownSourcesToggle(context)
                            is InAppUpdateState.Error -> UpdateChecker.retryDownload(context)
                            else -> Unit
                        }
                    },
                    enabled = buttonEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = FolioShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White,
                        disabledContainerColor = accentColor.copy(alpha = 0.28f),
                        disabledContentColor = Color.White.copy(alpha = 0.55f),
                    ),
                ) {
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                    )
                }
            }
        }
    }
}

private fun formatMegabytes(bytes: Long): String =
    String.format(Locale.US, "%.1f MB", bytes.toDouble() / (1024.0 * 1024.0))
