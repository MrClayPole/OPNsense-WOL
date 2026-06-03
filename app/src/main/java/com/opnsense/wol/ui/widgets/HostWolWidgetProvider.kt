package com.opnsense.wol.ui.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.opnsense.wol.R

/**
 * AppWidgetProvider for single-host WOL widgets.
 * Displays the host name and interface, and wires up a tap
 * PendingIntent to WolWidgetClickActivity.
 */
class HostWolWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            WidgetDataStore.deleteConfig(context, id)
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val config = WidgetDataStore.loadConfig(context, appWidgetId)
        val views = RemoteViews(context.packageName, R.layout.wol_widget)

        if (config != null) {
            views.setTextViewText(R.id.widget_host_name, config.hostName)
            views.setTextViewText(R.id.widget_interface, config.hostInterface)
            views.setTextViewText(R.id.widget_tap_hint, "Tap to Wake on LAN")

            // Wire up the tap PendingIntent
            val pendingIntent = WolWidgetClickActivity.createIntent(context, appWidgetId)
            views.setOnClickPendingIntent(R.id.wol_widget_root, pendingIntent)
        } else {
            views.setTextViewText(R.id.widget_host_name, "Not configured")
            views.setTextViewText(R.id.widget_interface, "")
            views.setTextViewText(R.id.widget_tap_hint, "Tap to configure")
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}