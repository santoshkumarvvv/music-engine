package com.mikasa.engine.widget

import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

/**
 * Mikasa MusicRecognizerWidgetReceiver ported to Mikasa.
 */
class MusicRecognizerWidgetReceiver : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        MikasaWidgetManager.handleAction(intent.action)
    }
}
