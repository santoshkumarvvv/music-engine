package com.metrolist.innertube.ui.component

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeItemSoft

object FirstLaunchTrustPrefs {
    private const val PREFS_NAME = "mikasa_first_launch_trust"
    private const val KEY_ACKNOWLEDGED = "open_source_trust_acknowledged"
    const val REPO_URL = "https://github.com/santoshkumarvvv/music-engine"

    fun shouldShow(context: Context): Boolean =
        !context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ACKNOWLEDGED, false)

    fun markAcknowledged(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ACKNOWLEDGED, true)
            .apply()
    }
}

/**
 * First-launch open-source trust card (Play Protect mitigation):
 * One concise card matching v1.0.44's MikasaTheme + Folio dark glass tokens stating
 * Mikasa is safe and open source with a direct link to the GitHub repository.
 */
@Composable
fun FirstLaunchTrustCard(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val cardShape = FolioShape(18.dp)
    val glassBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xF519181E),
                MikasaColors.SurfaceGlass,
                Color(0xFA0B0A0D),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            shape = cardShape,
            color = Color.Transparent,
            border = BorderStroke(1.2.dp, MikasaColors.RedSubtleBorder.copy(alpha = 0.85f)),
            shadowElevation = 24.dp,
        ) {
            Column(
                modifier = Modifier
                    .background(glassBrush, cardShape)
                    .padding(horizontal = 22.dp, vertical = 22.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MikasaColors.RedBright,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "OPEN SOURCE & SAFE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MikasaColors.RedBright,
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Welcome to Mikasa",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MikasaColors.TextPrimary,
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Mikasa is 100% open source and signed directly from its public repository. No trackers, no background spying, and no permissions beyond music playback and storage.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MikasaColors.TextSecondary,
                )

                Spacer(Modifier.height(14.dp))

                Surface(
                    onClick = { uriHandler.openUri(FirstLaunchTrustPrefs.REPO_URL) },
                    shape = FolioShape(10.dp),
                    color = MikasaColors.SurfaceElevated,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.strokeItemSoft),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "github.com/santoshkumarvvv/music-engine",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MikasaColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = FolioShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MikasaColors.RedPrimary,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = "Continue",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                    )
                }
            }
        }
    }
}
