package com.nakshatra.watch.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nakshatra.watch.astronomy.NakshatraCalculator
import com.nakshatra.watch.data.NakshatraInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground Service that continuously tracks Moon Nakshatra & Pada metrics and updates
 * the persistent watch notification every 30 minutes.
 */
class NakshatraMonitorService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)
    private var monitoringJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForegroundService()
                return START_NOT_STICKY
            }
            ACTION_REFRESH -> {
                refreshStatus()
            }
            else -> {
                startMonitoring()
            }
        }
        return START_STICKY
    }

    private fun startMonitoring() {
        val prefs = NakshatraPreferences.getInstance(this)
        val initialInfo = NakshatraCalculator.calculateCurrentInfo(
            location = prefs.getHoraLocation()
        )
        val notification = NakshatraNotificationHelper.buildForegroundNotification(this, initialInfo)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            }
            startForeground(NakshatraNotificationHelper.NOTIFICATION_ID_FOREGROUND, notification, fgsType)
        } else {
            startForeground(NakshatraNotificationHelper.NOTIFICATION_ID_FOREGROUND, notification)
        }

        NakshatraAlarmReceiver.scheduleNextAlarms(this, initialInfo)

        monitoringJob?.cancel()
        monitoringJob = serviceScope.launch {
            while (isActive) {
                delay(30 * 60 * 1000L)
                refreshStatus()
            }
        }
    }

    private fun refreshStatus() {
        val prefs = NakshatraPreferences.getInstance(this)
        val info = NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
        NakshatraTransitionEvaluator.evaluateAndNotify(this, info)
        updateNotificationIfRunning(this, info)
        NakshatraAlarmReceiver.scheduleNextAlarms(this, info)
    }

    private fun stopForegroundService() {
        monitoringJob?.cancel()
        serviceJob.cancel()
        isServiceRunning = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        isServiceRunning = false
        monitoringJob?.cancel()
        serviceJob.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.nakshatra.watch.service.ACTION_START"
        const val ACTION_STOP = "com.nakshatra.watch.service.ACTION_STOP"
        const val ACTION_REFRESH = "com.nakshatra.watch.service.ACTION_REFRESH"

        @Volatile
        var isServiceRunning: Boolean = false
            private set

        fun start(context: Context) {
            val intent = Intent(context, NakshatraMonitorService::class.java).apply {
                action = ACTION_START
            }
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (_: Exception) {
                // On Android 12+ background start restrictions, WorkManager + AlarmManager continue running
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, NakshatraMonitorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        fun updateNotificationIfRunning(context: Context, info: NakshatraInfo) {
            if (isServiceRunning) {
                val notification = NakshatraNotificationHelper.buildForegroundNotification(context, info)
                try {
                    NotificationManagerCompat.from(context)
                        .notify(NakshatraNotificationHelper.NOTIFICATION_ID_FOREGROUND, notification)
                } catch (_: SecurityException) {
                    // Ignored
                }
            }
        }
    }
}
