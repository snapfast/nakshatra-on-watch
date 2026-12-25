package com.nakshatra.watch.service

import android.content.Context
import android.content.SharedPreferences
import com.nakshatra.watch.astronomy.HoraCalculator
import com.nakshatra.watch.data.HoraLocation

/**
 * Manages persisted state for Nakshatra, Pada, and Hora monitoring,
 * notification toggles, and user-selected Hora location.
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

    var isHoraAlertEnabled: Boolean
        get() = prefs.getBoolean(KEY_HORA_ALERT_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_HORA_ALERT_ENABLED, value).apply()

    var lastKnownNakshatraIndex: Int
        get() = prefs.getInt(KEY_LAST_NAKSHATRA_INDEX, -1)
        set(value) = prefs.edit().putInt(KEY_LAST_NAKSHATRA_INDEX, value).apply()

    var lastKnownPada: Int
        get() = prefs.getInt(KEY_LAST_PADA, -1)
        set(value) = prefs.edit().putInt(KEY_LAST_PADA, value).apply()

    var lastKnownHoraKey: String?
        get() = prefs.getString(KEY_LAST_HORA_KEY, null)
        set(value) = prefs.edit().putString(KEY_LAST_HORA_KEY, value).apply()

    var lastAlertedUpcomingIndex: Int
        get() = prefs.getInt(KEY_LAST_ALERTED_UPCOMING_INDEX, -1)
        set(value) = prefs.edit().putInt(KEY_LAST_ALERTED_UPCOMING_INDEX, value).apply()

    var lastCheckTimestamp: Long
        get() = prefs.getLong(KEY_LAST_CHECK_TIMESTAMP, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CHECK_TIMESTAMP, value).apply()

    fun getHoraLocation(): HoraLocation {
        val hasCustom = prefs.getBoolean(KEY_HORA_HAS_CUSTOM_LOCATION, false)
        if (!hasCustom) return HoraCalculator.defaultLocationForTimeZone()
        val name = prefs.getString(KEY_HORA_LOC_NAME, null)
            ?: return HoraCalculator.defaultLocationForTimeZone()
        val lat = java.lang.Double.longBitsToDouble(prefs.getLong(KEY_HORA_LOC_LAT, 0L))
        val lon = java.lang.Double.longBitsToDouble(prefs.getLong(KEY_HORA_LOC_LON, 0L))
        return HoraLocation(name = name, latitude = lat, longitude = lon)
    }

    fun setHoraLocation(location: HoraLocation) {
        prefs.edit()
            .putBoolean(KEY_HORA_HAS_CUSTOM_LOCATION, true)
            .putString(KEY_HORA_LOC_NAME, location.name)
            .putLong(KEY_HORA_LOC_LAT, java.lang.Double.doubleToRawLongBits(location.latitude))
            .putLong(KEY_HORA_LOC_LON, java.lang.Double.doubleToRawLongBits(location.longitude))
            .apply()
    }

    fun clearCustomHoraLocation() {
        prefs.edit().putBoolean(KEY_HORA_HAS_CUSTOM_LOCATION, false).apply()
    }

    companion object {
        private const val PREF_FILE_NAME = "nakshatra_watch_prefs"
        private const val KEY_SERVICE_ENABLED = "key_service_enabled"
        private const val KEY_NAKSHATRA_ALERT_ENABLED = "key_nakshatra_alert_enabled"
        private const val KEY_PADA_ALERT_ENABLED = "key_pada_alert_enabled"
        private const val KEY_HORA_ALERT_ENABLED = "key_hora_alert_enabled"
        private const val KEY_LAST_NAKSHATRA_INDEX = "key_last_nakshatra_index"
        private const val KEY_LAST_PADA = "key_last_pada"
        private const val KEY_LAST_HORA_KEY = "key_last_hora_key"
        private const val KEY_LAST_ALERTED_UPCOMING_INDEX = "key_last_alerted_upcoming_index"
        private const val KEY_LAST_CHECK_TIMESTAMP = "key_last_check_timestamp"
        private const val KEY_HORA_HAS_CUSTOM_LOCATION = "key_hora_has_custom_location"
        private const val KEY_HORA_LOC_NAME = "key_hora_loc_name"
        private const val KEY_HORA_LOC_LAT = "key_hora_loc_lat"
        private const val KEY_HORA_LOC_LON = "key_hora_loc_lon"

        @Volatile
        private var instance: NakshatraPreferences? = null

        fun getInstance(context: Context): NakshatraPreferences {
            return instance ?: synchronized(this) {
                instance ?: NakshatraPreferences(context).also { instance = it }
            }
        }
    }
}
