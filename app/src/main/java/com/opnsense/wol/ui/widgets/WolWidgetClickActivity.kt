package com.opnsense.wol.ui.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.opnsense.wol.R
import com.opnsense.wol.data.remote.OpnsenseClientFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Transparent activity launched when a widget is tapped.
 * Reads stored widget config, makes the WOL API call, shows a toast,
 * updates the widget UI, then finishes immediately.
 */
class WolWidgetClickActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_APP_WIDGET_ID = "appWidgetId"

        fun createIntent(context: Context, appWidgetId: Int): PendingIntent {
            val intent = Intent(context, WolWidgetClickActivity::class.java).apply {
                putExtra(EXTRA_APP_WIDGET_ID, appWidgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId = intent?.getIntExtra(EXTRA_APP_WIDGET_ID, -1) ?: -1
        if (appWidgetId == -1) {
            finish()
            return
        }

        val config = WidgetDataStore.loadConfig(this, appWidgetId)
        if (config == null) {
            Toast.makeText(this, "Widget configuration not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Make the API call on a background thread
        CoroutineScope(Dispatchers.Main).launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val api = OpnsenseClientFactory.create(
                        baseUrl = config.firewallUrl,
                        apiKey = config.apiKey,
                        apiSecret = config.apiSecret,
                        allowUntrusted = config.allowUntrusted
                    )
                    val response = api.wakeHost(mapOf("uuid" to config.hostUuid))
                    if (response.status == "error") {
                        "Error: ${response.error_msg ?: "Unknown"}"
                    } else {
                        "Sent WOL to ${config.hostName}"
                    }
                } catch (e: Exception) {
                    "Failed: ${e.message ?: "Unknown error"}"
                }
            }

            Toast.makeText(this@WolWidgetClickActivity, result, Toast.LENGTH_SHORT).show()
            updateWidget(this@WolWidgetClickActivity, appWidgetId, config)
            finish()
        }
    }

    private fun updateWidget(context: Context, appWidgetId: Int, config: WidgetDataStore.WidgetConfig) {
        val views = RemoteViews(context.packageName, R.layout.wol_widget)
        views.setTextViewText(R.id.widget_host_name, config.hostName)
        views.setTextViewText(R.id.widget_interface, config.hostInterface)

        val appWidgetManager = AppWidgetManager.getInstance(context)
        appWidgetManager?.updateAppWidget(appWidgetId, views)
    }
}