package com.mikasa.music.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mikasa.music.ui.screens.englishResources
import androidx.compose.ui.unit.dp
import com.mikasa.music.R

data class UpdateRoamingPrompt(
    val versionName: String,
    val downloadSize: String,
)

@Composable
fun UpdateRoamingDialog(
    prompt: UpdateRoamingPrompt,
    onDownloadNow: () -> Unit,
    onWaitForWifi: () -> Unit,
) {
    val english = englishResources()
    MikasaFolioAlertDialog(
        onDismissRequest = onWaitForWifi,
        title = { Text(english.getString(R.string.update_roaming_title)) },
        text = {
            Column {
                Text(english.getString(R.string.update_roaming_message, prompt.versionName, prompt.downloadSize))
                Spacer(Modifier.height(8.dp))
                Text(english.getString(R.string.update_roaming_question))
            }
        },
        confirmButton = {
            MikasaFolioPrimaryButton(onClick = onDownloadNow) {
                Text(english.getString(R.string.update_roaming_download_now))
            }
        },
        dismissButton = {
            MikasaFolioSecondaryButton(onClick = onWaitForWifi) {
                Text(english.getString(R.string.update_roaming_wait_wifi))
            }
        },
    )
}
