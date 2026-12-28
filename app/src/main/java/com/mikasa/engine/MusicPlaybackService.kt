package com.mikasa.engine

import com.mikasa.music.R

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.media.app.NotificationCompat.MediaStyle
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import coil.imageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground Media Playback Service + Media3 MediaSession.
 * Keeps audio playing smoothly when the screen turns off or Mikasa is backgrounded,
 * and exposes lock-screen / notification playback controls.
 */
@OptIn(UnstableApi::class)
class MusicPlaybackService : Service() {

    companion object {
        private const val TAG = "MusicPlaybackService"
        private const val CHANNEL_ID = "mikasa_media_playback"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_SYNC = "com.mikasa.music.action.SYNC"
        const val ACTION_PLAY_PAUSE = "com.mikasa.music.action.PLAY_PAUSE"
        const val ACTION_NEXT = "com.mikasa.music.action.NEXT"
        const val ACTION_PREVIOUS = "com.mikasa.music.action.PREVIOUS"
        const val ACTION_STOP = "com.mikasa.music.action.STOP"

        @Volatile
        private var instance: MusicPlaybackService? = null

        fun syncPlayback(context: Context) {
            val appCtx = context.applicationContext
            val running = instance
            if (running != null) {
                running.refreshSessionAndNotification()
                return
            }
            val intent = Intent(appCtx, MusicPlaybackService::class.java).apply {
                action = ACTION_SYNC
            }
            try {
                ContextCompat.startForegroundService(appCtx, intent)
            } catch (e: Exception) {
                Log.w(TAG, "Unable to start foreground service directly: ${e.message}")
            }
        }

        fun updateActivePlayer(player: Player) {
            instance?.bindMediaSession(player)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var stateCollectJob: Job? = null
    private var artworkJob: Job? = null
    private var mediaSession: MediaSession? = null
    private var boundPlayer: Player? = null
    private var cachedArtworkUrl: String? = null
    private var cachedArtworkBitmap: Bitmap? = null
    private var isInForeground: Boolean = false

    override fun onCreate() {
        super.onCreate()
        instance = this
        MusicPlayerController.initialize(applicationContext)
        createNotificationChannel()
        MusicPlayerController.getActivePlayer()?.let { bindMediaSession(it) }
        observePlayerState()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> MusicPlayerController.togglePlayPause()
            ACTION_NEXT -> MusicPlayerController.playNextInQueue(autoAdvance = false)
            ACTION_PREVIOUS -> MusicPlayerController.playPreviousInQueue()
            ACTION_STOP -> {
                MusicPlayerController.pausePlayback()
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
        }

        MusicPlayerController.getActivePlayer()?.let { bindMediaSession(it) }
        val state = MusicPlayerController.playerState.value
        postNotification(state, forceForeground = true)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        instance = null
        stateCollectJob?.cancel()
        artworkJob?.cancel()
        serviceScope.cancel()
        releaseMediaSession()
        super.onDestroy()
    }

    private fun observePlayerState() {
        stateCollectJob?.cancel()
        stateCollectJob = serviceScope.launch {
            MusicPlayerController.playerState.collect { state ->
                val thumbUrl = state.currentTrack?.thumbnail
                if (!thumbUrl.isNullOrBlank() && thumbUrl != cachedArtworkUrl) {
                    cachedArtworkUrl = thumbUrl
                    loadArtworkAsync(thumbUrl)
                }
                if (state.currentTrack != null) {
                    postNotification(state, forceForeground = state.isPlaying || state.isBuffering || !isInForeground)
                }
            }
        }
    }

    private fun refreshSessionAndNotification() {
        serviceScope.launch {
            MusicPlayerController.getActivePlayer()?.let { bindMediaSession(it) }
            val state = MusicPlayerController.playerState.value
            if (state.currentTrack != null) {
                postNotification(state, forceForeground = state.isPlaying || state.isBuffering || !isInForeground)
            }
        }
    }

    private fun bindMediaSession(player: Player) {
        if (boundPlayer === player && mediaSession != null) return
        val existingSession = mediaSession
        if (existingSession != null) {
            try {
                existingSession.setPlayer(player)
                boundPlayer = player
                return
            } catch (e: Exception) {
                Log.w(TAG, "In-place MediaSession.setPlayer failed, recreating session: ${e.message}")
            }
        }
        releaseMediaSession()
        boundPlayer = player
        try {
            val openAppIntent = PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            mediaSession = MediaSession.Builder(this, player)
                .setId("mikasa_media_session")
                .setSessionActivity(openAppIntent)
                .build()
        } catch (e: Exception) {
            Log.e("ERROR", "Failed to initialize MediaSession: ${e.message}", e)
        }
    }

    private fun releaseMediaSession() {
        try {
            mediaSession?.release()
        } catch (_: Exception) {
        }
        mediaSession = null
        boundPlayer = null
    }

    private fun loadArtworkAsync(url: String) {
        artworkJob?.cancel()
        artworkJob = serviceScope.launch(Dispatchers.IO) {
            val req = ImageRequest.Builder(applicationContext)
                .data(url)
                .size(256, 256)
                .allowHardware(false)
                .build()
            val drawable = runCatching { applicationContext.imageLoader.execute(req).drawable }.getOrNull()
            val bmp = (drawable as? BitmapDrawable)?.bitmap
            if (bmp != null) {
                cachedArtworkBitmap = bmp
                launch(Dispatchers.Main.immediate) {
                    val state = MusicPlayerController.playerState.value
                    if (state.currentTrack?.thumbnail == url) {
                        postNotification(state, forceForeground = false)
                    }
                }
            }
        }
    }

    private fun postNotification(state: PlayerUiState, forceForeground: Boolean) {
        val notification = buildNotification(state)
        if (forceForeground || !isInForeground) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ServiceCompat.startForeground(
                        this,
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                isInForeground = true
                return
            } catch (e: Exception) {
                Log.e("ERROR", "startForeground failed: ${e.message}", e)
            }
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm?.notify(NOTIFICATION_ID, notification)
    }

    private fun stopForegroundCompat() {
        if (isInForeground) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            isInForeground = false
        }
    }

    private fun buildNotification(state: PlayerUiState): Notification {
        val track = state.currentTrack
        val title = track?.title ?: getString(R.string.app_name)
        val artist = track?.artist ?: "Ready to play"

        val contentIntent = PendingIntent.getActivity(
            this,
            100,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val prevIntent = serviceActionIntent(ACTION_PREVIOUS, 101)
        val playPauseIntent = serviceActionIntent(ACTION_PLAY_PAUSE, 102)
        val nextIntent = serviceActionIntent(ACTION_NEXT, 103)

        val playPauseIcon = if (state.isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val playPauseLabel = if (state.isPlaying) "Pause" else "Play"

        val mediaStyle = MediaStyle().setShowActionsInCompactView(0, 1, 2)

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_music_note_gold)
            .setContentTitle(title)
            .setContentText(artist)
            .setSubText(getString(R.string.app_name))
            .setContentIntent(contentIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(state.isPlaying || state.isBuffering)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_media_previous, "Previous", prevIntent)
            .addAction(playPauseIcon, playPauseLabel, playPauseIntent)
            .addAction(android.R.drawable.ic_media_next, "Next", nextIntent)
            .setStyle(mediaStyle)

        cachedArtworkBitmap?.let { builder.setLargeIcon(it) }
        return builder.build()
    }

    private fun serviceActionIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, MusicPlaybackService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Mikasa Playback",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Background audio playback controls for Mikasa"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }
}
