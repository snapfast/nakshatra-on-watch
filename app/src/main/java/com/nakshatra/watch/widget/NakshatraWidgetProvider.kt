package com.nakshatra.watch.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.nakshatra.watch.MainActivity
import com.nakshatra.watch.R
import com.nakshatra.watch.astronomy.NakshatraCalculator
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.service.NakshatraPreferences

/**
 * Lightweight zero-dependency home-screen widget displaying the current Nakshatra,
 * active Pada syllable, time until transition, and current Planetary Hora.
 */
class NakshatraWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = NakshatraPreferences.getInstance(context)
        val info = NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, buildViews(context, info))
        }
    }

    companion object {
        fun updateAllWidgets(context: Context, info: NakshatraInfo? = null) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, NakshatraWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val snapshot = info ?: NakshatraCalculator.calculateCurrentInfo(
                location = NakshatraPreferences.getInstance(context).getHoraLocation()
            )
            val views = buildViews(context, snapshot)
            for (id in ids) {
                manager.updateAppWidget(id, views)
            }
        }

        private fun buildViews(context: Context, info: NakshatraInfo): RemoteViews {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, flags)

            val subtitle = "Next ${info.nextNakshatra.nameEn} in ${info.timeUntilTransitionFormatted} · ${info.hora.currentHora.planet.englishName} Hora"
            return RemoteViews(context.packageName, R.layout.widget_nakshatra).apply {
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                setTextViewText(R.id.widget_nakshatra, info.currentNakshatra.nameEn)
                setTextViewText(R.id.widget_subtitle, subtitle)
                setTextViewText(R.id.widget_pada, "PADA ${info.currentPada}")
                setTextViewText(R.id.widget_syllable, info.currentPadaSyllable.substringBefore(" "))
            }
        }
    }
}
