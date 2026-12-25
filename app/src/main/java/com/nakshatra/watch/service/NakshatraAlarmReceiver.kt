package com.nakshatra.watch.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.nakshatra.watch.astronomy.NakshatraCalculator
import com.nakshatra.watch.data.NakshatraInfo
import kotlin.math.abs

/**
 * BroadcastReceiver triggered by AlarmManager on exact Nakshatra, Pada,
 * Hora, and 1-hour warning boundaries.
 */
class NakshatraAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = NakshatraPreferences.getInstance(context)
        if (!prefs.isServiceEnabled) return

        val now = System.currentTimeMillis()
        val info = NakshatraCalculator.calculateCurrentInfo(now, prefs.getHoraLocation())

        NakshatraTransitionEvaluator.evaluateAndNotify(context, info)
        NakshatraMonitorService.updateNotificationIfRunning(context, info)
        scheduleNextAlarms(context, info)
        prefs.lastCheckTimestamp = now
    }

    companion object {
        const val ACTION_EXACT_TRANSITION = "com.nakshatra.watch.ACTION_EXACT_TRANSITION"
        const val ACTION_UPCOMING_TRANSITION = "com.nakshatra.watch.ACTION_UPCOMING_TRANSITION"
        const val ACTION_PADA_TRANSITION = "com.nakshatra.watch.ACTION_PADA_TRANSITION"
        const val ACTION_HORA_TRANSITION = "com.nakshatra.watch.ACTION_HORA_TRANSITION"

        private const val REQUEST_CODE_EXACT = 2001
        private const val REQUEST_CODE_UPCOMING = 2002
        private const val REQUEST_CODE_PADA = 2003
        private const val REQUEST_CODE_HORA = 2004

        private const val BOUNDARY_BUFFER_MS = 3_000L

        fun scheduleNextAlarms(context: Context, info: NakshatraInfo) {
            val prefs = NakshatraPreferences.getInstance(context)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            if (!prefs.isServiceEnabled) {
                cancelAllAlarms(context, alarmManager)
                return
            }

            val now = System.currentTimeMillis()
            val exactTime = info.nextTransitionEpochMillis + BOUNDARY_BUFFER_MS
            val upcomingTime = info.nextTransitionEpochMillis - 3_600_000L
            val padaTime = info.nextPadaEpochMillis + BOUNDARY_BUFFER_MS
            val horaTime = info.hora.currentHora.endEpochMillis + BOUNDARY_BUFFER_MS

            val exactPending = createPendingIntent(context, ACTION_EXACT_TRANSITION, REQUEST_CODE_EXACT)
            val upcomingPending = createPendingIntent(context, ACTION_UPCOMING_TRANSITION, REQUEST_CODE_UPCOMING)
            val padaPending = createPendingIntent(context, ACTION_PADA_TRANSITION, REQUEST_CODE_PADA)
            val horaPending = createPendingIntent(context, ACTION_HORA_TRANSITION, REQUEST_CODE_HORA)

            if (prefs.isNakshatraAlertEnabled) {
                if (exactTime > now) setAlarm(alarmManager, exactTime, exactPending)
                if (upcomingTime > now) setAlarm(alarmManager, upcomingTime, upcomingPending)
            } else {
                alarmManager.cancel(exactPending)
                alarmManager.cancel(upcomingPending)
            }

            val isSeparatePada = abs(info.nextTransitionEpochMillis - info.nextPadaEpochMillis) > 60_000L
            if (prefs.isPadaAlertEnabled && isSeparatePada && padaTime > now) {
                setAlarm(alarmManager, padaTime, padaPending)
            } else {
                alarmManager.cancel(padaPending)
            }

            if (prefs.isHoraAlertEnabled && horaTime > now) {
                setAlarm(alarmManager, horaTime, horaPending)
            } else {
                alarmManager.cancel(horaPending)
            }
        }

        private fun cancelAllAlarms(context: Context, alarmManager: AlarmManager) {
            alarmManager.cancel(createPendingIntent(context, ACTION_EXACT_TRANSITION, REQUEST_CODE_EXACT))
            alarmManager.cancel(createPendingIntent(context, ACTION_UPCOMING_TRANSITION, REQUEST_CODE_UPCOMING))
            alarmManager.cancel(createPendingIntent(context, ACTION_PADA_TRANSITION, REQUEST_CODE_PADA))
            alarmManager.cancel(createPendingIntent(context, ACTION_HORA_TRANSITION, REQUEST_CODE_HORA))
        }

        private fun createPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, NakshatraAlarmReceiver::class.java).apply {
                this.action = action
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            return PendingIntent.getBroadcast(context, requestCode, intent, flags)
        }

        private fun setAlarm(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } catch (_: SecurityException) {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }
}
