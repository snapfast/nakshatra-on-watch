package com.nakshatra.watch.service

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages persisted state for Nakshatra and Pada monitoring, transition alert toggles,
 * and last-observed astronomical indices.
 */
class NakshatraPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_FILE_NAME, Context.MODE_PRIVATE)

    var isServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_SERVICE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SERVICE_ENABLED, value).apply()

    var isNakshatraAlertEnabled: Boolean
        get() = prefs.getBoolean(KEY_NAKSHATRA_ALERT_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_NAKSHATRA_ALERT_ENABLED, value).apply()

    var isPadaAlertEnabled: Boolean
        get() = prefs.getBoolean(KEY_PADA_ALERT_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_PADA_ALERT_ENABLED, value).apply()

    var lastKnownNakshatraIndex: Int
        get() = prefs.getInt(KEY_LAST_NAKSHATRA_INDEX, -1)
        set(value) = prefs.edit().putInt(KEY_LAST_NAKSHATRA_INDEX, value).apply()

    var lastKnownPada: Int
        get() = prefs.getInt(KEY_LAST_PADA, -1)
        set(value) = prefs.edit().putInt(KEY_LAST_PADA, value).apply()

    var lastAlertedUpcomingIndex: Int
        get() = prefs.getInt(KEY_LAST_ALERTED_UPCOMING_INDEX, -1)
        set(value) = prefs.edit().putInt(KEY_LAST_ALERTED_UPCOMING_INDEX, value).apply()

    var lastCheckTimestamp: Long
        get() = prefs.getLong(KEY_LAST_CHECK_TIMESTAMP, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CHECK_TIMESTAMP, value).apply()

    companion object {
        private const val PREF_FILE_NAME = "nakshatra_watch_prefs"
        private const val KEY_SERVICE_ENABLED = "key_service_enabled"
        private const val KEY_NAKSHATRA_ALERT_ENABLED = "key_nakshatra_alert_enabled"
        private const val KEY_PADA_ALERT_ENABLED = "key_pada_alert_enabled"
        private const val KEY_LAST_NAKSHATRA_INDEX = "key_last_nakshatra_index"
        private const val KEY_LAST_PADA = "key_last_pada"
        private const val KEY_LAST_ALERTED_UPCOMING_INDEX = "key_last_alerted_upcoming_index"
        private const val KEY_LAST_CHECK_TIMESTAMP = "key_last_check_timestamp"

        @Volatile
        private var instance: NakshatraPreferences? = null

        fun getInstance(context: Context): NakshatraPreferences {
            return instance ?: synchronized(this) {
                instance ?: NakshatraPreferences(context).also { instance = it }
            }
        }
    }
}
