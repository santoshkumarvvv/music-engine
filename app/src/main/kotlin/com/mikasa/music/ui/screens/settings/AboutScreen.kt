package com.mikasa.music.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mikasa.music.BuildConfig
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.R
import com.mikasa.music.constants.AdvancedModeKey
import com.mikasa.music.ui.component.Material3SettingsGroup
import com.mikasa.music.ui.component.Material3SettingsItem
import com.mikasa.music.ui.component.IridePageBackButton
import com.mikasa.music.ui.component.IridePageFrame
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.utils.DiagnosticLog
import com.mikasa.music.utils.rememberPreference

private const val MIKASA_REPOSITORY = "https://github.com/santoshkumarvvv/music-engine"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()
    val (advancedMode, _) = rememberPreference(AdvancedModeKey, false)

    IridePageFrame(
        title = stringResource(R.string.about),
        scrollState = scrollState,
        navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(
                Modifier.windowInsetsPadding(
                    LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top)
                )
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(72.dp),
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.version_format, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Material3SettingsGroup(
                title = "GitHub",
                items = listOf(
                    Material3SettingsItem(
                        icon = painterResource(R.drawable.github),
                        title = { Text("GitHub") },
                        description = { Text("santoshkumarvvv/music-engine") },
                        onClick = { uriHandler.openUri(MIKASA_REPOSITORY) },
                    )
                ),
            )

            if (advancedMode) {
                Material3SettingsGroup(
                    title = stringResource(R.string.advanced_mode),
                    items = listOf(
                        Material3SettingsItem(
                            icon = painterResource(R.drawable.info),
                            title = { Text("Copy diagnostic log") },
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Mikasa log", DiagnosticLog.snapshot()))
                                Toast.makeText(context, R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show()
                            },
                        )
                    ),
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
