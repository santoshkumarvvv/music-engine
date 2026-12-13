package com.metrolist.innertube.widget

import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

/**
 * StarSound TurntableWidgetReceiver ported to Mikasa.
 */
class TurntableWidgetReceiver : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        MetrolistWidgetManager.handleAction(intent.action)
    }
}
