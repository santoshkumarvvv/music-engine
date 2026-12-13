package com.metrolist.innertube.widget

import android.app.Service
import android.content.Intent
import android.os.IBinder

/**
 * StarSound MusicRecognizerWidgetService ported for widget action routing.
 */
class MusicRecognizerWidgetService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        MetrolistWidgetManager.handleAction(intent?.action)
        stopSelf(startId)
        return START_NOT_STICKY
    }
}
