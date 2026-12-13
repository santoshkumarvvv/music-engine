package com.metrolist.innertube.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound IrideFolioDialog — unified squircle dark editorial dialog surface.
 */
@Composable
fun IrideFolioDialog(
    title: String,
    message: String,
    confirmLabel: String = "OK",
    dismissLabel: String? = "Cancel",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = FolioShape(20.dp),
            color = MikasaColors.Obsidian,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 13.sp,
                    ),
                    color = MaterialTheme.colorScheme.textSecondary,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (dismissLabel != null) {
                        IrideFolioSecondaryButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(dismissLabel, fontFamily = folioTypewriterFontFamily())
                        }
                    }
                    IrideFolioPrimaryButton(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(confirmLabel, fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
