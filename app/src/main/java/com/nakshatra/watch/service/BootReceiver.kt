package com.nakshatra.watch.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nakshatra.watch.astronomy.NakshatraCalculator

/**
 * Automatically restores background monitoring, periodic checks, and transition
 * alarms after the device reboots or the app updates.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val prefs = NakshatraPreferences.getInstance(context)
            if (prefs.isServiceEnabled) {
                // Ensure WorkManager periodic checks are active
                NakshatraCheckWorker.enqueuePeriodicWork(context)

                // Reschedule exact transition alarms
                val info = NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
                NakshatraAlarmReceiver.scheduleNextAlarms(context, info)

                // Restart foreground service for persistent tracking
                NakshatraMonitorService.start(context)
            }
        }
    }
}
