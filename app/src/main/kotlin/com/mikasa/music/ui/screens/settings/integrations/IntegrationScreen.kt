package com.mikasa.music.ui.screens.settings.integrations

import com.mikasa.music.navigation.AppRoutes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.R
import com.mikasa.music.ui.component.IntegrationCard
import com.mikasa.music.ui.component.IntegrationCardItem
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.ui.component.IridePageBackButton
import com.mikasa.music.ui.component.IridePageFrame

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntegrationScreen(navController: NavController) {
    val settingsScrollState = rememberScrollState()

    IridePageFrame(
        title = stringResource(R.string.integrations),
        scrollState = settingsScrollState,
        navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                Modifier.windowInsetsPadding(
                        LocalPlayerAwareWindowInsets.current.only(
                            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                        )
                    )
                    .padding(horizontal = 16.dp)
            ) {
                IntegrationCard(
                    title = stringResource(R.string.general),
                    items =
                        listOf(
                            IntegrationCardItem(
                                icon = painterResource(R.drawable.discord),
                                title = { Text(stringResource(R.string.discord_integration)) },
                                onClick = {
                                    navController.navigate(AppRoutes.SettingsDiscord)
                                },
                            ),
                            IntegrationCardItem(
                                icon = painterResource(R.drawable.music_note),
                                title = { Text(stringResource(R.string.lastfm_integration)) },
                                onClick = {
                                    navController.navigate(AppRoutes.SettingsLastFm)
                                },
                            ),
                        ),
                )
            }
        }
    }
}
