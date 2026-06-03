package com.opnsense.wol.ui.widgets

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Stores per-widget configuration in SharedPreferences.
 * Each widget (identified by appWidgetId) stores its firewall auth + target host.
 */
object WidgetDataStore {

    private const val PREFS_NAME = "wol_widget_prefs"
    private const val KEY_PREFIX = "widget_"

    private val gson = Gson()

    data class WidgetConfig(
        val firewallUrl: String,
        val apiKey: String,
        val apiSecret: String,
        val allowUntrusted: Boolean,
        val hostUuid: String,
        val hostName: String,
        val hostInterface: String,
        val firewallName: String
    )

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveConfig(context: Context, appWidgetId: Int, config: WidgetConfig) {
        prefs(context).edit()
            .putString("$KEY_PREFIX$appWidgetId", gson.toJson(config))
            .apply()
    }

    fun loadConfig(context: Context, appWidgetId: Int): WidgetConfig? {
        val json = prefs(context).getString("$KEY_PREFIX$appWidgetId", null) ?: return null
        return try {
            gson.fromJson(json, WidgetConfig::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun deleteConfig(context: Context, appWidgetId: Int) {
        prefs(context).edit()
            .remove("$KEY_PREFIX$appWidgetId")
            .apply()
    }

    fun getAllWidgetIds(context: Context): List<Int> {
        val all = prefs(context).all
        return all.keys
            .filter { it.startsWith(KEY_PREFIX) }
            .mapNotNull { it.removePrefix(KEY_PREFIX).toIntOrNull() }
    }
}