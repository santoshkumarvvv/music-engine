package com.metrolist.music.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.R
import com.metrolist.music.utils.InAppUpdateUiState

@Composable
fun InAppUpdateBanner(
    state: InAppUpdateUiState,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = state !is InAppUpdateUiState.Hidden,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (state) {
                                is InAppUpdateUiState.Downloading -> stringResource(R.string.update_title)
                                is InAppUpdateUiState.ReadyToInstall -> stringResource(R.string.update_state_ready_to_install)
                                is InAppUpdateUiState.Available -> stringResource(R.string.update_title)
                                is InAppUpdateUiState.Hidden -> ""
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val subtitle = when (state) {
                            is InAppUpdateUiState.Available -> state.versionLabel
                            is InAppUpdateUiState.Downloading ->
                                state.progressPercent?.let {
                                    stringResource(R.string.update_state_downloading_percent, it)
                                } ?: stringResource(R.string.update_install)
                            is InAppUpdateUiState.ReadyToInstall ->
                                if (state.isPlayCore) "Completing update in background" else "Update staged in background"
                            is InAppUpdateUiState.Hidden -> ""
                        }
                        if (subtitle.isNotEmpty()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (state is InAppUpdateUiState.Available || state is InAppUpdateUiState.ReadyToInstall) {
                        TextButton(onClick = onDismiss) {
                            Text(text = stringResource(R.string.update_later))
                        }
                        Button(onClick = onUpdateClick) {
                            Text(
                                text = when (state) {
                                    is InAppUpdateUiState.ReadyToInstall -> stringResource(R.string.update_action_install)
                                    else -> "Update"
                                },
                            )
                        }
                    }
                }

                if (state is InAppUpdateUiState.Downloading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val pct = state.progressPercent
                    if (pct != null) {
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
