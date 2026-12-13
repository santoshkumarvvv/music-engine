package com.metrolist.innertube.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.metrolist.innertube.MusicPlayerController

/**
 * StarSound MetrolistWidgetManager ported to dispatch playback actions & refresh home-screen widgets
 * wired directly to Mikasa's MusicPlayerController.
 */
object MetrolistWidgetManager {
    const val ACTION_PLAY_PAUSE = "com.mikasa.music.widget.ACTION_PLAY_PAUSE"
    const val ACTION_NEXT = "com.mikasa.music.widget.ACTION_NEXT"
    const val ACTION_PREVIOUS = "com.mikasa.music.widget.ACTION_PREVIOUS"
    const val ACTION_TOGGLE_STAR = "com.mikasa.music.widget.ACTION_TOGGLE_STAR"

    fun handleAction(action: String?) {
        when (action) {
            ACTION_PLAY_PAUSE -> MusicPlayerController.togglePlayPause()
            ACTION_NEXT -> MusicPlayerController.playNextInQueue(autoAdvance = false)
            ACTION_PREVIOUS -> MusicPlayerController.playPreviousInQueue()
            ACTION_TOGGLE_STAR -> {
                MusicPlayerController.playerState.value.currentTrack?.let {
                    MusicPlayerController.toggleStarTrack(it)
                }
            }
        }
    }

    fun requestWidgetUpdate(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        listOf(
            MusicWidgetReceiver::class.java,
            TurntableWidgetReceiver::class.java,
            MusicRecognizerWidgetReceiver::class.java,
        ).forEach { cls ->
            val ids = manager.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
