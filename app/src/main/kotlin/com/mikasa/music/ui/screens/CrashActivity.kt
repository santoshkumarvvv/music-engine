package com.mikasa.music.ui.screens

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PersistableBundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.mikasa.music.MainActivity
import com.mikasa.music.R
import com.mikasa.music.ui.component.MikasaFolio
import com.mikasa.music.ui.theme.IBMPlexMonoFontFamily
import com.mikasa.music.ui.theme.IrideTheme
import com.mikasa.music.ui.theme.strokeHairline
import com.mikasa.music.utils.CrashHandler
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CrashActivity : ComponentActivity() {
    private val recoveryPreferences by lazy { getSharedPreferences("crash_recovery", MODE_PRIVATE) }
    private var crashLog: String? = null
    private var reportCopied by mutableStateOf(false)
    private var autoRestart by mutableStateOf(false)
    private var copyAttempted = false
    private var restartJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { enableEdgeToEdge() }
        crashLog = runCatching {
            intent?.getStringExtra(CrashHandler.EXTRA_CRASH_LOG)?.takeIf { it.isNotBlank() }
        }.getOrNull()
        autoRestart =
            crashLog != null &&
                recordCrashAndShouldAutoRestart(
                    runCatching { intent?.getStringExtra(CrashHandler.EXTRA_CRASH_SIGNATURE) }.getOrNull(),
                    runCatching { intent?.getStringExtra(CrashHandler.EXTRA_CRASH_ID) }.getOrNull(),
                )
        val summary = crashLog?.let(::extractCrashSummary)
        setContent {
            IrideTheme {
                CrashScreen(
                    autoRestart = autoRestart,
                    reportAvailable = crashLog != null,
                    reportCopied = reportCopied,
                    crashSummary = summary,
                    onCopy = { reportCopied = copyCrashLog() },
                    onRestart = { restart() },
                    onShare = { crashLog?.let(::shareCrashLog) },
                    onOpenSettings = { openAppSettings() },
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            restartJob?.cancel()
            return
        }
        if (!copyAttempted) {
            copyAttempted = true
            reportCopied = copyCrashLog()
        }
        if (autoRestart && restartJob?.isActive != true) {
            restartJob = lifecycleScope.launch {
                delay(RestartDelayMillis)
                if (hasWindowFocus() && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    restart()
                }
            }
        }
    }

    private fun recordCrashAndShouldAutoRestart(signature: String?, crashId: String?): Boolean {
        if (signature.isNullOrBlank() || crashId.isNullOrBlank()) return false
        return runCatching {
            val prefs = recoveryPreferences
            val now = System.currentTimeMillis()
            val previousSignature = prefs.getString(LastCrashSignature, null)
            val previousCrashId = prefs.getString(LastCrashId, null)
            val previousCount = prefs.getInt(SameCrashCount, 0)
            val previousCrashAt = prefs.getLong(LastCrashTimestampMs, 0L)
            val crashCount =
                if (previousCrashId == crashId && previousSignature == signature) {
                    previousCount
                } else if (previousSignature == signature) {
                    (previousCount + 1).coerceAtMost(3)
                } else {
                    1
                }
            val cooldownElapsed = previousCrashAt == 0L || (now - previousCrashAt) >= RestartCooldownMillis
            val recorded =
                prefs.edit()
                    .putString(LastCrashSignature, signature)
                    .putString(LastCrashId, crashId)
                    .putInt(SameCrashCount, crashCount)
                    .putLong(LastCrashTimestampMs, now)
                    .commit()
            // Only auto-restart once after at least 30 seconds since the previous crash.
            recorded && cooldownElapsed && crashCount == 1
        }.getOrDefault(false)
    }

    private fun extractCrashSummary(log: String): String? {
        val lines = log.lineSequence().map { it.trim() }.toList()
        val stackStart = lines.indexOfFirst { it == "Stacktrace:" }
        val traceLines = if (stackStart >= 0) lines.drop(stackStart + 1) else lines
        val exceptionLine = traceLines.firstOrNull {
            it.isNotEmpty() && !it.startsWith("=") && !it.startsWith("at ")
        }
        val firstAppFrame = traceLines.firstOrNull {
            it.startsWith("at com.mikasa.") || it.startsWith("at com.iride.")
        }
        return listOfNotNull(exceptionLine, firstAppFrame)
            .joinToString("\n")
            .takeIf { it.isNotBlank() }
    }

    private fun openAppSettings() {
        runCatching {
            val settingsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(settingsIntent)
        }
    }

    private fun restart() {
        if (isFinishing || isDestroyed) return
        try {
            startActivity(Intent.makeRestartActivityTask(ComponentName(this, MainActivity::class.java)))
            finish()
        } catch (_: RuntimeException) {
            autoRestart = false
        }
    }

    private fun copyCrashLog(): Boolean {
        val report = crashLog ?: return false
        return try {
            val clipboard = getSystemService(ClipboardManager::class.java) ?: return false
            val clip = ClipData.newPlainText(getString(R.string.crash_report_subject), report)
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
            clipboard.setPrimaryClip(clip)
            true
        } catch (_: RuntimeException) {
            false
        }
    }

    private fun shareCrashLog(crashLog: String) {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "mikasa_crash_$timestamp.txt"
            val reportDirectory = File(cacheDir, "crashes").apply { mkdirs() }
            val crashFile = File(reportDirectory, fileName)
            crashFile.writeText(crashLog)
            val uri =
                FileProvider.getUriForFile(
                    this,
                    "${packageName}.fileprovider",
                    crashFile,
                )
            val shareIntent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, getString(R.string.crash_report_subject))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.crash_share_title)))
        } catch (e: Exception) {
            runCatching {
                val shareIntent =
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, crashLog)
                        putExtra(Intent.EXTRA_SUBJECT, getString(R.string.crash_report_subject))
                    }
                startActivity(Intent.createChooser(shareIntent, getString(R.string.crash_share_title)))
            }
        }
    }

    private companion object {
        const val LastCrashSignature = "last_crash_signature"
        const val LastCrashId = "last_crash_id"
        const val SameCrashCount = "same_crash_count"
        const val LastCrashTimestampMs = "last_crash_timestamp_ms"
        const val RestartCooldownMillis = 30_000L
        const val RestartDelayMillis = 1_600L
    }
}

@Composable
private fun CrashScreen(
    autoRestart: Boolean,
    reportAvailable: Boolean,
    reportCopied: Boolean,
    crashSummary: String?,
    onCopy: () -> Unit,
    onRestart: () -> Unit,
    onShare: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(MikasaFolio.DialogOuterPadding),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 416.dp).fillMaxWidth(),
            shape = MikasaFolio.DialogShape,
            color = colors.surfaceContainerHigh,
            border = BorderStroke(MikasaFolio.DialogBorderWidth, colors.strokeHairline),
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(MikasaFolio.DialogContentPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MikasaFolio.DialogSectionSpacing),
            ) {
                Icon(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(width = 96.dp, height = 24.dp),
                )
                Text(
                    text = stringResource(if (autoRestart) R.string.crash_restarting else R.string.crash_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = IBMPlexMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (autoRestart) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.onSurface,
                        trackColor = colors.outlineVariant,
                    )
                }
                if (reportCopied || !reportAvailable) {
                    Text(
                        text = stringResource(
                            if (reportCopied) R.string.crash_report_copied else R.string.crash_no_log,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                if (!autoRestart) {
                    Text(
                        text = stringResource(R.string.crash_reset_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (!crashSummary.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MikasaFolio.ButtonShape,
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(MikasaFolio.DialogBorderWidth, colors.strokeHairline),
                        ) {
                            Text(
                                text = crashSummary,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = IBMPlexMonoFontFamily,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MikasaFolio.DialogActionSpacing),
                    ) {
                        Button(
                            onClick = onRestart,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MikasaFolio.ButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.inverseSurface,
                                contentColor = colors.inverseOnSurface,
                            ),
                        ) {
                            Text(stringResource(R.string.restart), fontFamily = IBMPlexMonoFontFamily)
                        }
                        OutlinedButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MikasaFolio.ButtonShape,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                        ) {
                            Text(stringResource(R.string.crash_open_settings), fontFamily = IBMPlexMonoFontFamily)
                        }
                        if (reportAvailable) {
                            OutlinedButton(
                                onClick = onShare,
                                modifier = Modifier.fillMaxWidth(),
                                shape = MikasaFolio.ButtonShape,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                            ) {
                                Text(stringResource(R.string.crash_share_title), fontFamily = IBMPlexMonoFontFamily)
                            }
                            TextButton(onClick = onCopy) {
                                Text(
                                    text = stringResource(R.string.copy),
                                    fontFamily = IBMPlexMonoFontFamily,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
