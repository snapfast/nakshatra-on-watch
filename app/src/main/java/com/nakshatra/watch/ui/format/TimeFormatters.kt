package com.nakshatra.watch.ui.format

import android.content.Context
import android.text.format.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * UI-layer time formatting that respects the device's 12h / 24h clock preference.
 */
object TimeFormatters {

    fun formatClock(context: Context, epochMillis: Long): String {
        val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMillis))
    }

    fun formatDayAndClock(context: Context, epochMillis: Long): String {
        val nowCal = Calendar.getInstance()
        val targetCal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val clock = formatClock(context, epochMillis)

        val sameYear = nowCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR)
        val dayDiff = targetCal.get(Calendar.DAY_OF_YEAR) - nowCal.get(Calendar.DAY_OF_YEAR)

        return when {
            sameYear && dayDiff == 0 -> "Today $clock"
            sameYear && dayDiff == 1 -> "Tom $clock"
            sameYear && dayDiff == -1 -> "Yest $clock"
            else -> {
                val pattern = if (DateFormat.is24HourFormat(context)) "EEE, MMM d · HH:mm" else "EEE, MMM d · h:mm a"
                SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMillis))
            }
        }
    }
}
