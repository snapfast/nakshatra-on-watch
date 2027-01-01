package com.nakshatra.watch.service

import android.content.Context
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.NakshatraInfo

/**
 * Pure decision result produced by [NakshatraTransitionEvaluator.evaluate].
 */
data class TransitionDecision(
    val shouldNotifyNakshatra: Boolean,
    val shouldNotifyPada: Boolean,
    val shouldNotifyHora: Boolean,
    val nextStoredNakshatraIndex: Int,
    val nextStoredPada: Int,
    val nextStoredHoraKey: String
)

/**
 * Shared transition evaluation helper used by WorkManager, Foreground Service,
 * and AlarmManager receivers to consistently detect Nakshatra, Pada, and Hora changes.
 */
object NakshatraTransitionEvaluator {

    /**
     * Pure, unit-testable state transition evaluator with zero Android dependencies.
     */
    fun evaluate(
        previousNakshatraIndex: Int,
        previousPada: Int,
        previousHoraKey: String?,
        currentNakshatraIndex: Int,
        currentPada: Int,
        currentHoraKey: String,
        isNakshatraAlertEnabled: Boolean,
        isPadaAlertEnabled: Boolean,
        isHoraAlertEnabled: Boolean
    ): TransitionDecision {
        var notifyNakshatra = false
        var notifyPada = false

        when {
            previousNakshatraIndex < 0 -> {
                // First observation seeds state without firing spurious alerts
            }
            previousNakshatraIndex != currentNakshatraIndex -> {
                notifyNakshatra = isNakshatraAlertEnabled
            }
            previousPada !in 1..4 -> {
                // Seed missing Pada without firing spurious alert
            }
            previousPada != currentPada -> {
                notifyPada = isPadaAlertEnabled
            }
        }

        val notifyHora = previousHoraKey != null &&
            previousHoraKey != currentHoraKey &&
            isHoraAlertEnabled

        return TransitionDecision(
            shouldNotifyNakshatra = notifyNakshatra,
            shouldNotifyPada = notifyPada,
            shouldNotifyHora = notifyHora,
            nextStoredNakshatraIndex = currentNakshatraIndex,
            nextStoredPada = currentPada,
            nextStoredHoraKey = currentHoraKey
        )
    }

    fun evaluateAndNotify(context: Context, info: NakshatraInfo) {
        val prefs = NakshatraPreferences.getInstance(context)
        if (!prefs.isServiceEnabled) return

        val previousIndex = prefs.lastKnownNakshatraIndex
        val previousPada = prefs.lastKnownPada
        val currentHoraKey = "${info.hora.sunriseEpochMillis}_${info.hora.currentHora.indexInDay}"

        val decision = evaluate(
            previousNakshatraIndex = previousIndex,
            previousPada = previousPada,
            previousHoraKey = prefs.lastKnownHoraKey,
            currentNakshatraIndex = info.currentNakshatra.index,
            currentPada = info.currentPada,
            currentHoraKey = currentHoraKey,
            isNakshatraAlertEnabled = prefs.isNakshatraAlertEnabled,
            isPadaAlertEnabled = prefs.isPadaAlertEnabled,
            isHoraAlertEnabled = prefs.isHoraAlertEnabled
        )

        if (decision.shouldNotifyNakshatra) {
            NakshatraNotificationHelper.sendTransitionNotification(
                context = context,
                oldNakshatra = Nakshatra.getByIndex(previousIndex),
                newNakshatra = info.currentNakshatra,
                newPada = info.currentPada
            )
        } else if (decision.shouldNotifyPada) {
            NakshatraNotificationHelper.sendPadaChangeNotification(
                context = context,
                oldPada = previousPada,
                info = info
            )
        }

        if (decision.shouldNotifyHora) {
            NakshatraNotificationHelper.sendHoraChangeNotification(context, info)
        }

        prefs.lastKnownNakshatraIndex = decision.nextStoredNakshatraIndex
        prefs.lastKnownPada = decision.nextStoredPada
        prefs.lastKnownHoraKey = decision.nextStoredHoraKey
    }
}
