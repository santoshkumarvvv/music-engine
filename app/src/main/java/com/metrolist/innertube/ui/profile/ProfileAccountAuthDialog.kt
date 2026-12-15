package com.metrolist.innertube.ui.profile

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metrolist.innertube.innertube.YouTube
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ProfileAccountAuthDialog(
    provider: ProfileAccountProvider,
    repository: ProfilePanelRepository,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var isFinalizing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sign in to connect ${provider.displayName}") }

    val targetUrl = remember(provider) {
        when (provider) {
            ProfileAccountProvider.GOOGLE ->
                "https://accounts.google.com/ServiceLogin?continue=https%3A%2F%2Fmusic.youtube.com"
            ProfileAccountProvider.APPLE_MUSIC ->
                "https://music.apple.com/login"
            ProfileAccountProvider.SPOTIFY ->
                "https://accounts.spotify.com/login"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 28.dp),
            shape = FolioShape(18.dp),
            color = MikasaColors.PureBlack,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MikasaColors.SurfaceCard)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONNECT ${provider.displayName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MikasaColors.RedBright,
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.textSecondary,
                            maxLines = 1,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.textPrimary,
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.setSupportZoom(true)
                                val cookieManager = CookieManager.getInstance()
                                cookieManager.setAcceptCookie(true)
                                cookieManager.setAcceptThirdPartyCookies(this, true)
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean = false

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        if (provider == ProfileAccountProvider.GOOGLE &&
                                            url != null &&
                                            url.startsWith("https://music.youtube.com") &&
                                            !isFinalizing
                                        ) {
                                            val cookie = CookieManager.getInstance()
                                                .getCookie("https://music.youtube.com")
                                                .orEmpty()
                                            if (cookie.contains("SAPISID")) {
                                                isFinalizing = true
                                                statusText = "Saving Google session..."
                                                scope.launch {
                                                    YouTube.cookie = cookie
                                                    val info = YouTube.accountInfo().getOrNull()
                                                    repository.saveGoogleSession(
                                                        cookie = cookie,
                                                        name = info?.name.orEmpty(),
                                                        email = info?.email.orEmpty(),
                                                        handle = info?.channelHandle.orEmpty(),
                                                        photoUrl = info?.thumbnailUrl.orEmpty(),
                                                    )
                                                    onDismiss()
                                                }
                                            }
                                        }
                                    }
                                }
                                loadUrl(targetUrl)
                            }
                        },
                    )

                    if (isFinalizing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                color = MikasaColors.RedPrimary,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                }

                if (provider != ProfileAccountProvider.GOOGLE) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MikasaColors.SurfaceCard)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Button(
                            onClick = {
                                if (!isFinalizing) {
                                    isFinalizing = true
                                    scope.launch {
                                        when (provider) {
                                            ProfileAccountProvider.APPLE_MUSIC ->
                                                repository.setAppleMusicConnected(true)
                                            ProfileAccountProvider.SPOTIFY ->
                                                repository.setSpotifyConnected(true)
                                            ProfileAccountProvider.GOOGLE -> Unit
                                        }
                                        onDismiss()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = FolioShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MikasaColors.RedPrimary,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = "Confirm ${provider.displayName} Connected",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}
