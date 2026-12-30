package com.mikasa.music.ui.screens.wrapped.pages

import androidx.compose.runtime.Composable
import com.mikasa.music.ui.screens.wrapped.MessagePair
import com.mikasa.music.ui.theme.bbh_bartle

@Composable
fun WrappedMinutesTease(
    messagePair: MessagePair?,
    onNavigateForward: () -> Unit,
    isDataReady: Boolean,
) {
    SharedWrappedMinutesTease(
        message = messagePair?.tease ?: "",
        isVisible = messagePair != null && isDataReady,
        fontFamily = bbh_bartle,
        onNavigateForward = onNavigateForward,
    )
}
