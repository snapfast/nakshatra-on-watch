package com.nakshatra.watch.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nakshatra.watch.astronomy.NakshatraCalculator
import com.nakshatra.watch.widget.NakshatraWidgetProvider
import java.util.concurrent.TimeUnit

/**
 * Periodic WorkManager background worker that checks Moon position every 30 minutes,
 * triggers notifications on Nakshatra and Pada transitions, and keeps exact alarms synced.
 */
class NakshatraCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = NakshatraPreferences.getInstance(applicationContext)
        if (!prefs.isServiceEnabled) {
            return Result.success()
        }

        val now = System.currentTimeMillis()
        val info = NakshatraCalculator.calculateCurrentInfo(now, prefs.getHoraLocation())

        NakshatraTransitionEvaluator.evaluateAndNotify(applicationContext, info)
        NakshatraAlarmReceiver.scheduleNextAlarms(applicationContext, info)
        NakshatraMonitorService.updateNotificationIfRunning(applicationContext, info)
        NakshatraWidgetProvider.updateAllWidgets(applicationContext, info)

        prefs.lastCheckTimestamp = now
        return Result.success()
    }

    companion object {
        const val WORK_TAG = "nakshatra_check_work"

        fun enqueuePeriodicWork(context: Context) {
            val constraints = Constraints.Builder().build()

            val periodicRequest = PeriodicWorkRequestBuilder<NakshatraCheckWorker>(
                30, TimeUnit.MINUTES,
                5, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .addTag(WORK_TAG)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_TAG,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        }

        fun cancelPeriodicWork(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_TAG)
        }
    }
}
