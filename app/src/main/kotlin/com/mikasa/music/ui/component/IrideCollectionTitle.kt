package com.mikasa.music.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.mikasa.music.ui.theme.IrideDesignTokens
import com.mikasa.music.ui.theme.IBMPlexMonoFontFamily

@Composable
fun IrideCollectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = TextStyle(
            fontFamily = IBMPlexMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = IrideDesignTokens.CollectionTitleFontSize,
            letterSpacing = IrideDesignTokens.CollectionTitleLetterSpacing,
        ),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = IrideDesignTokens.CollectionTitleMaxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}
