package com.nakshatra.watch

import android.app.Application
import com.nakshatra.watch.astronomy.NakshatraCalculator
import com.nakshatra.watch.service.NakshatraAlarmReceiver
import com.nakshatra.watch.service.NakshatraCheckWorker
import com.nakshatra.watch.service.NakshatraNotificationHelper
import com.nakshatra.watch.service.NakshatraPreferences

/**
 * Application class initializing notification channels, periodic WorkManager tasks,
 * and exact transition alarms upon process creation.
 */
class NakshatraApp : Application() {

    override fun onCreate() {
        super.onCreate()

        NakshatraNotificationHelper.createNotificationChannels(this)

        val prefs = NakshatraPreferences.getInstance(this)
        val initialInfo = NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())

        if (prefs.lastKnownNakshatraIndex < 0) {
            prefs.lastKnownNakshatraIndex = initialInfo.currentNakshatra.index
        }
        if (prefs.lastKnownPada !in 1..4) {
            prefs.lastKnownPada = initialInfo.currentPada
        }
        if (prefs.lastKnownHoraKey == null) {
            prefs.lastKnownHoraKey = "${initialInfo.hora.sunriseEpochMillis}_${initialInfo.hora.currentHora.indexInDay}"
        }

        if (prefs.isServiceEnabled) {
            NakshatraCheckWorker.enqueuePeriodicWork(this)
            NakshatraAlarmReceiver.scheduleNextAlarms(this, initialInfo)
        }
    }
}
