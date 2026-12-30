package com.mikasa.music.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import com.mikasa.music.R
import com.mikasa.music.constants.ButtonNavigationAcceptedKey
import com.mikasa.music.ui.component.MikasaFolio
import com.mikasa.music.ui.component.MikasaFolioDialog
import com.mikasa.music.ui.component.IrideOutlineIconButton
import com.mikasa.music.ui.component.iridePageTitleTextStyle
import com.mikasa.music.ui.theme.textPrimary
import com.mikasa.music.ui.theme.textSecondary
import com.mikasa.music.ui.utils.rememberReducedMotion
import com.mikasa.music.utils.dataStore
import kotlinx.coroutines.launch

@Composable
internal fun ButtonNavigationConfirmation(onDismiss: () -> Unit, onContinue: suspend () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    val reducedMotion = rememberReducedMotion()
    val reveal = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) reveal.snapTo(1f)
        else reveal.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }
    MikasaFolioDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        backGestureEnabled = !saving,
        modifier = Modifier.graphicsLayer {
            alpha = reveal.value
            scaleX = 0.96f + reveal.value * 0.04f
            scaleY = scaleX
        },
    ) {
        Column(Modifier.padding(MikasaFolio.DialogContentPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.navigation_choice_title),
                    style = iridePageTitleTextStyle().copy(fontSize = 30.sp, lineHeight = 34.sp),
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IrideOutlineIconButton(
                    onClick = onDismiss,
                    icon = R.drawable.close,
                    contentDescription = stringResource(R.string.navigation_choice_close),
                    enabled = !saving,
                )
            }
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.navigation_choice_heart), color = MaterialTheme.colorScheme.textPrimary)
                Text(stringResource(R.string.navigation_choice_motion), color = MaterialTheme.colorScheme.textSecondary)
                Text(stringResource(R.string.navigation_choice_support), color = MaterialTheme.colorScheme.textSecondary)
                if (saveFailed) {
                    Text(stringResource(R.string.navigation_choice_save_failed), color = MaterialTheme.colorScheme.textSecondary)
                }
            }
            Spacer(Modifier.height(MikasaFolio.DialogActionsTopSpacing))
            ExperienceButton(
                stringResource(R.string.navigation_choice_confirm),
                enabled = !saving,
                onClick = {
                    if (!saving) {
                        saving = true
                        scope.launch {
                            try {
                                context.dataStore.edit { it[ButtonNavigationAcceptedKey] = true }
                                onContinue()
                            } catch (_: java.io.IOException) {
                                saveFailed = true
                            } finally {
                                saving = false
                            }
                        }
                    }
                },
            )
        }
    }
}
