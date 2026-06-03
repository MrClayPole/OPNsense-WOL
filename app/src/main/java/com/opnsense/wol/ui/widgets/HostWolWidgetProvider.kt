package com.opnsense.wol.ui.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.opnsense.wol.R

/**
 * AppWidgetProvider for single-host WOL widgets.
 * Displays the host name and wires up a tap PendingIntent to WolWidgetClickActivity.
 */
class HostWolWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            WidgetDataStore.deleteConfig(context, id)
        }
    }

    companion object {
        /**
         * Refresh a single widget. Public so WidgetConfigureActivity can call
         * this immediately after the user picks a host, without waiting for
         * the framework to trigger onUpdate.
         */
        fun updateWidget(context: Context, appWidgetId: Int) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val config = WidgetDataStore.loadConfig(context, appWidgetId)
            val views = RemoteViews(context.packageName, R.layout.wol_widget)

            if (config != null) {
                views.setTextViewText(R.id.widget_host_name, config.hostName)

                // Tap -> transparent activity that sends the WOL packet
                val pendingIntent = WolWidgetClickActivity.createIntent(context, appWidgetId)
                views.setOnClickPendingIntent(R.id.wol_widget_root, pendingIntent)
            } else {
                views.setTextViewText(R.id.widget_host_name, "Not configured")
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}