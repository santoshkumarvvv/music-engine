package com.metrolist.innertube.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.metrolist.innertube.ui.menu.LocalMenuState
import com.metrolist.innertube.ui.menu.MenuState

/**
 * StarSound IrideFolioDisplayHeadings scope wrapper providing LocalMenuState.
 */
@Composable
fun IrideFolioDisplayHeadings(
    menuState: MenuState = LocalMenuState.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalMenuState provides menuState) {
        content()
    }
}
