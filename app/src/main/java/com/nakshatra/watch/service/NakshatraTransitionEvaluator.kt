package com.nakshatra.watch.service

import android.content.Context
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.NakshatraInfo

/**
 * Shared transition evaluation helper used by WorkManager, Foreground Service,
 * and AlarmManager receivers to consistently detect Nakshatra, Pada, and Hora changes.
 */
object NakshatraTransitionEvaluator {

    fun evaluateAndNotify(context: Context, info: NakshatraInfo) {
        val prefs = NakshatraPreferences.getInstance(context)
        if (!prefs.isServiceEnabled) return

        val previousIndex = prefs.lastKnownNakshatraIndex
        val previousPada = prefs.lastKnownPada
        val currentIndex = info.currentNakshatra.index
        val currentPada = info.currentPada

        when {
            previousIndex < 0 -> {
                prefs.lastKnownNakshatraIndex = currentIndex
                prefs.lastKnownPada = currentPada
            }
            previousIndex != currentIndex -> {
                val oldNakshatra = Nakshatra.getByIndex(previousIndex)
                if (prefs.isNakshatraAlertEnabled) {
                    NakshatraNotificationHelper.sendTransitionNotification(
                        context = context,
                        oldNakshatra = oldNakshatra,
                        newNakshatra = info.currentNakshatra,
                        newPada = currentPada
                    )
                }
                prefs.lastKnownNakshatraIndex = currentIndex
                prefs.lastKnownPada = currentPada
                prefs.lastAlertedUpcomingIndex = -1
            }
            previousPada !in 1..4 -> {
                prefs.lastKnownPada = currentPada
            }
            previousPada != currentPada -> {
                if (prefs.isPadaAlertEnabled) {
                    NakshatraNotificationHelper.sendPadaChangeNotification(
                        context = context,
                        oldPada = previousPada,
                        info = info
                    )
                }
                prefs.lastKnownPada = currentPada
            }
        }

        // 1-hour pre-transition alert before Nakshatra changes
        if (prefs.isNakshatraAlertEnabled &&
            info.isUpcomingTransition &&
            prefs.lastAlertedUpcomingIndex != info.nextNakshatra.index
        ) {
            NakshatraNotificationHelper.sendUpcomingAlertNotification(
                context = context,
                currentNakshatra = info.currentNakshatra,
                nextNakshatra = info.nextNakshatra,
                approxTime = info.nextTransitionTimeFormatted
            )
            prefs.lastAlertedUpcomingIndex = info.nextNakshatra.index
        }

        // Planetary Hora shift evaluation
        val currentHoraKey = "${info.hora.sunriseEpochMillis}_${info.hora.currentHora.indexInDay}"
        val previousHoraKey = prefs.lastKnownHoraKey
        if (previousHoraKey == null) {
            prefs.lastKnownHoraKey = currentHoraKey
        } else if (previousHoraKey != currentHoraKey) {
            if (prefs.isHoraAlertEnabled) {
                NakshatraNotificationHelper.sendHoraChangeNotification(context, info)
            }
            prefs.lastKnownHoraKey = currentHoraKey
        }
    }
}
