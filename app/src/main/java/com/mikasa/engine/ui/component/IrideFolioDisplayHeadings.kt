package com.mikasa.engine.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.mikasa.engine.ui.menu.LocalMenuState
import com.mikasa.engine.ui.menu.MenuState

/**
 * Mikasa IrideFolioDisplayHeadings scope wrapper providing LocalMenuState.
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
