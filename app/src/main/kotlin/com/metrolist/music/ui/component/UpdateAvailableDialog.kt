package com.metrolist.music.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import com.metrolist.innertube.R
import com.metrolist.music.utils.AppUpdateRelease
import com.metrolist.music.utils.AppUpdateUiState
import java.util.Locale

@Composable
fun UpdateAvailableDialog(
    state: AppUpdateUiState,
    onDownloadNow: (AppUpdateRelease) -> Unit,
    onInstallNow: () -> Unit,
    onRemindLater: () -> Unit,
    onDismissError: () -> Unit,
) {
    if (state is AppUpdateUiState.Hidden) return

    Dialog(
        onDismissRequest = {
            if (state is AppUpdateUiState.Error) onDismissError()
            else onRemindLater()
        },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = state !is AppUpdateUiState.Downloading && state !is AppUpdateUiState.Verifying,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(min = 280.dp, max = 360.dp)
                .fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Text(
                        text = when (state) {
                            is AppUpdateUiState.Available -> stringResource(R.string.update_dialog_title_available)
                            is AppUpdateUiState.Downloading -> stringResource(R.string.update_dialog_title_downloading)
                            is AppUpdateUiState.Verifying -> stringResource(R.string.update_dialog_title_verifying)
                            is AppUpdateUiState.ReadyToInstall -> stringResource(R.string.update_dialog_title_ready)
                            is AppUpdateUiState.Error -> stringResource(R.string.update_dialog_title_error)
                            is AppUpdateUiState.Hidden -> ""
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )

                    val release = when (state) {
                        is AppUpdateUiState.Available -> state.release
                        is AppUpdateUiState.Downloading -> state.release
                        is AppUpdateUiState.Verifying -> state.release
                        is AppUpdateUiState.ReadyToInstall -> state.release
                        is AppUpdateUiState.Error -> state.release
                        is AppUpdateUiState.Hidden -> null
                    }

                    if (release != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        val sizeLabel = if (release.expectedBytes > 0L) {
                            String.format(Locale.US, " · %.1f MB", release.expectedBytes / (1024.0 * 1024.0))
                        } else {
                            ""
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "v${release.versionName}$sizeLabel",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (state) {
                        is AppUpdateUiState.Available -> {
                            val fallbackNotes = stringResource(R.string.update_dialog_empty_notes)
                            val notes = remember(state.release.releaseNotes, fallbackNotes) {
                                val formatted = formatReleaseNotesMarkdown(state.release.releaseNotes)
                                if (formatted.text.isEmpty()) AnnotatedString(fallbackNotes) else formatted
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                Text(
                                    text = notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp,
                                )
                            }
                        }

                        is AppUpdateUiState.Downloading -> {
                            val downloadedMb = state.downloadedBytes / (1024.0 * 1024.0)
                            val totalMb = state.totalBytes / (1024.0 * 1024.0)
                            LinearProgressIndicator(
                                progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (state.totalBytes > 0L) {
                                        String.format(Locale.US, "%.1f / %.1f MB", downloadedMb, totalMb)
                                    } else {
                                        String.format(Locale.US, "%.1f MB", downloadedMb)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (state.attempt > 0) {
                                        "${state.progressPercent}% (Retry ${state.attempt})"
                                    } else {
                                        "${state.progressPercent}%"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        is AppUpdateUiState.Verifying -> {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Verifying SHA-256 checksum and app signature...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }

                        is AppUpdateUiState.ReadyToInstall -> {
                            Text(
                                text = if (state.needsPermission) {
                                    stringResource(R.string.update_dialog_ready_needs_permission)
                                } else {
                                    stringResource(R.string.update_dialog_ready_install)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }

                        is AppUpdateUiState.Error -> {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                            )
                        }

                        is AppUpdateUiState.Hidden -> Unit
                    }
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                )

                when (state) {
                    is AppUpdateUiState.Available -> {
                        IosAlertButton(
                            label = stringResource(R.string.update_dialog_btn_download),
                            isPrimary = true,
                            onClick = { onDownloadNow(state.release) },
                        )
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        )
                        IosAlertButton(
                            label = stringResource(R.string.update_dialog_btn_remind),
                            isPrimary = false,
                            onClick = onRemindLater,
                        )
                    }

                    is AppUpdateUiState.Downloading,
                    is AppUpdateUiState.Verifying -> {
                        IosAlertButton(
                            label = stringResource(R.string.update_dialog_btn_remind),
                            isPrimary = false,
                            onClick = onRemindLater,
                        )
                    }

                    is AppUpdateUiState.ReadyToInstall -> {
                        IosAlertButton(
                            label = stringResource(if (state.needsPermission) R.string.update_dialog_btn_allow_install else R.string.update_dialog_btn_install),
                            isPrimary = true,
                            onClick = onInstallNow,
                        )
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        )
                        IosAlertButton(
                            label = stringResource(R.string.update_dialog_btn_remind),
                            isPrimary = false,
                            onClick = onRemindLater,
                        )
                    }

                    is AppUpdateUiState.Error -> {
                        val rel = state.release
                        if (state.canRetry && rel != null) {
                            IosAlertButton(
                                label = stringResource(R.string.update_dialog_btn_download),
                                isPrimary = true,
                                onClick = { onDownloadNow(rel) },
                            )
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            )
                        }
                        IosAlertButton(
                            label = stringResource(R.string.update_dialog_btn_remind),
                            isPrimary = false,
                            onClick = if (rel != null) onRemindLater else onDismissError,
                        )
                    }

                    is AppUpdateUiState.Hidden -> Unit
                }
            }
        }
    }
}

@Composable
private fun IosAlertButton(
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 16.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun formatReleaseNotesMarkdown(raw: String): AnnotatedString {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) {
        return AnnotatedString("")
    }
    return buildAnnotatedString {
        val lines = trimmed.lines()
        lines.forEachIndexed { idx, line ->
            val clean = line.trimStart()
            when {
                clean.startsWith("### ") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append(clean.removePrefix("### ").trim())
                    }
                }
                clean.startsWith("## ") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(clean.removePrefix("## ").trim())
                    }
                }
                clean.startsWith("# ") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(clean.removePrefix("# ").trim())
                    }
                }
                clean.startsWith("- ") || clean.startsWith("* ") -> {
                    append("• ")
                    appendInlineBold(clean.substring(2).trim())
                }
                else -> appendInlineBold(line)
            }
            if (idx < lines.lastIndex) append('\n')
        }
    }
}

private fun AnnotatedString.Builder.appendInlineBold(text: String) {
    var cursor = 0
    val regex = Regex("\\*\\*(.+?)\\*\\*")
    for (match in regex.findAll(text)) {
        if (match.range.first > cursor) {
            append(text.substring(cursor, match.range.first))
        }
        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
            append(match.groupValues[1])
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        append(text.substring(cursor))
    }
}
