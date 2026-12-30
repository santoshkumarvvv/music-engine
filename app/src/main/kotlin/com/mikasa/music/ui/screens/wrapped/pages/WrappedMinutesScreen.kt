package com.mikasa.music.ui.screens.wrapped.pages

import androidx.compose.runtime.Composable
import com.mikasa.music.ui.component.SHOW_FOLIO_TOP_END_EXTRAS
import com.mikasa.music.ui.screens.wrapped.MessagePair

@Composable
fun WrappedMinutesScreen(messagePair: MessagePair?, totalMinutes: Long, isVisible: Boolean) {
    SharedWrappedMinutesScreen(
        tease = messagePair?.tease.orEmpty(),
        reveal = messagePair?.reveal.orEmpty(),
        totalMinutes = totalMinutes,
        isVisible = isVisible,
        showTopEndExtras = SHOW_FOLIO_TOP_END_EXTRAS,
    )
}
