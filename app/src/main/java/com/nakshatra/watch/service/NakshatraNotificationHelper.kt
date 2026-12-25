package com.nakshatra.watch.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.nakshatra.watch.MainActivity
import com.nakshatra.watch.R
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.NakshatraInfo

/**
 * Manages separate Android Notification Channels with distinct custom audio chimes
 * for Nakshatra changes vs. Pada changes, plus silent ongoing monitoring.
 */
object NakshatraNotificationHelper {

    const val CHANNEL_MONITORING_ID = "nakshatra_channel_monitoring"
    const val CHANNEL_NAKSHATRA_CHANGE_ID = "nakshatra_channel_nakshatra_change"
    const val CHANNEL_PADA_CHANGE_ID = "nakshatra_channel_pada_change"
    const val CHANNEL_HORA_CHANGE_ID = "nakshatra_channel_hora_change"
    const val CHANNEL_UPCOMING_ID = "nakshatra_channel_upcoming"

    private const val LEGACY_ALERTS_CHANNEL_ID = "nakshatra_channel_alerts"

    const val NOTIFICATION_ID_FOREGROUND = 1001
    const val NOTIFICATION_ID_TRANSITION = 1002
    const val NOTIFICATION_ID_UPCOMING = 1003
    const val NOTIFICATION_ID_TEST_NAKSHATRA = 1004
    const val NOTIFICATION_ID_PADA = 1005
    const val NOTIFICATION_ID_TEST_PADA = 1006
    const val NOTIFICATION_ID_HORA = 1007
    const val NOTIFICATION_ID_TEST_HORA = 1008

    private const val GOLD_ACCENT_COLOR = 0xFFEAB308.toInt()

    private fun rawSoundUri(context: Context, resId: Int): Uri =
        Uri.parse("android.resource://${context.packageName}/$resId")

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Clean up legacy shared alerts channel if migrating from an older build
            notificationManager.deleteNotificationChannel(LEGACY_ALERTS_CHANNEL_ID)

            val notificationAudio = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            // 1. Live Monitoring (silent, ongoing)
            val monitoringChannel = NotificationChannel(
                CHANNEL_MONITORING_ID,
                "Nakshatra Live Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Persistent Moon Nakshatra & Pada status"
                setShowBadge(false)
            }

            // 2. Nakshatra Change (Deep Resonant Celestial Bell Triad)
            val nakshatraChannel = NotificationChannel(
                CHANNEL_NAKSHATRA_CHANGE_ID,
                "Nakshatra Changes (Temple Bell)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Plays deep temple bell chime when Moon enters a new Nakshatra"
                setSound(rawSoundUri(context, R.raw.sound_nakshatra_change), notificationAudio)
                enableLights(true)
                lightColor = Color.rgb(250, 204, 21)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 400, 200, 400)
                setShowBadge(true)
            }

            // 3. Pada Change (Light Crisp Double Chime)
            val padaChannel = NotificationChannel(
                CHANNEL_PADA_CHANGE_ID,
                "Pada Changes (Crystal Chime)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Plays crisp ascending chime when Moon moves to a new Pada"
                setSound(rawSoundUri(context, R.raw.sound_pada_change), notificationAudio)
                enableLights(true)
                lightColor = Color.rgb(254, 240, 138)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 220)
                setShowBadge(true)
            }

            // 4. Planetary Hora Changes (Gentle default alert)
            val horaChannel = NotificationChannel(
                CHANNEL_HORA_CHANGE_ID,
                "Planetary Hora Changes",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts when the Vedic planetary Hora ruler shifts"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 140)
                setShowBadge(false)
            }

            // 5. 1-Hour Upcoming Nakshatra Pre-Alerts (System default notification sound)
            val upcomingChannel = NotificationChannel(
                CHANNEL_UPCOMING_ID,
                "Upcoming 1h Warnings",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts ~1 hour before Moon changes Nakshatra"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250)
                setShowBadge(false)
            }

            notificationManager.createNotificationChannel(monitoringChannel)
            notificationManager.createNotificationChannel(nakshatraChannel)
            notificationManager.createNotificationChannel(padaChannel)
            notificationManager.createNotificationChannel(horaChannel)
            notificationManager.createNotificationChannel(upcomingChannel)
        }
    }

    /**
     * Builds persistent notification for the Foreground Service.
     */
    fun buildForegroundNotification(context: Context, info: NakshatraInfo): Notification {
        val contentIntent = createContentIntent(context)
        val expandedText = buildString {
            append("${info.currentNakshatra.nameEn} (${info.currentNakshatra.nameSa}) · Pada ${info.currentPada} (${info.currentPadaSyllable})\n")
            append("${info.rashiNameSa} (${info.degreeInRashiDms}) · ${info.panchang.tithiName}\n")
            append("Hora: ${info.hora.currentHora.planet.englishName} (until ${info.hora.currentHora.endTimeFormatted}) · Next Nak: ${info.nextNakshatra.nameEn} ~${info.timeUntilTransitionFormatted}")
        }

        return NotificationCompat.Builder(context, CHANNEL_MONITORING_ID)
            .setSmallIcon(R.drawable.ic_nakshatra_moon)
            .setContentTitle(info.watchNotificationTitle)
            .setContentText(info.watchNotificationBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
            .setColor(GOLD_ACCENT_COLOR)
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    /**
     * High-priority alert with deep bell sound when Moon enters a new Nakshatra.
     */
    fun sendTransitionNotification(
        context: Context,
        oldNakshatra: Nakshatra,
        newNakshatra: Nakshatra,
        newPada: Int,
        isTest: Boolean = false
    ) {
        createNotificationChannels(context)
        val contentIntent = createContentIntent(context)
        val syllable = newNakshatra.syllableForPada(newPada)
        val soundUri = rawSoundUri(context, R.raw.sound_nakshatra_change)

        val watchTitle = if (isTest) {
            "🌙 Test Nakshatra: ${newNakshatra.nameEn}"
        } else {
            "🌙 Nakshatra: ${newNakshatra.nameEn}"
        }
        val watchBody = "${oldNakshatra.nameEn} → ${newNakshatra.nameEn} (Pada $newPada · $syllable)"

        val expandedDetail = buildString {
            append("🌙 Moon entered ${newNakshatra.nameEn} (${newNakshatra.nameSa}) · Pada $newPada ($syllable)\n")
            append("Planet: ${newNakshatra.rulingPlanet} | Deity: ${newNakshatra.rulingDeity}\n")
            append("Muhurta: ${newNakshatra.muhurtaCategory} | Symbol: ${newNakshatra.symbol}")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_NAKSHATRA_CHANGE_ID)
            .setSmallIcon(R.drawable.ic_nakshatra_moon)
            .setContentTitle(watchTitle)
            .setContentText(watchBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedDetail))
            .setColor(GOLD_ACCENT_COLOR)
            .setSound(soundUri)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setVibrate(longArrayOf(0, 400, 200, 400))
            .build()

        val id = if (isTest) NOTIFICATION_ID_TEST_NAKSHATRA else NOTIFICATION_ID_TRANSITION
        notifySafely(context, id, notification)
    }

    /**
     * High-priority alert with crisp crystal chime when Moon enters a new Pada within the current Nakshatra.
     */
    fun sendPadaChangeNotification(
        context: Context,
        oldPada: Int,
        info: NakshatraInfo,
        isTest: Boolean = false
    ) {
        createNotificationChannels(context)
        val contentIntent = createContentIntent(context)
        val soundUri = rawSoundUri(context, R.raw.sound_pada_change)

        val watchTitle = if (isTest) {
            "✨ Test Pada ${info.currentPada}: ${info.currentNakshatra.nameEn}"
        } else {
            "✨ Pada ${info.currentPada}: ${info.currentNakshatra.nameEn}"
        }
        val watchBody = "Pada $oldPada → ${info.currentPada} (${info.currentPadaSyllable}) | D9: ${info.navamsaSignEn}"

        val expandedDetail = buildString {
            append("✨ ${info.currentNakshatra.nameEn} (${info.currentNakshatra.nameSa}) shifted to Pada ${info.currentPada}\n")
            append("Akshara: ${info.currentPadaSyllable} | Navamsa: ${info.navamsaSignSa}\n")
            append("Next Nakshatra: ${info.nextNakshatra.nameEn} in ~${info.timeUntilTransitionFormatted}")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_PADA_CHANGE_ID)
            .setSmallIcon(R.drawable.ic_nakshatra_moon)
            .setContentTitle(watchTitle)
            .setContentText(watchBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedDetail))
            .setColor(GOLD_ACCENT_COLOR)
            .setSound(soundUri)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setVibrate(longArrayOf(0, 220))
            .build()

        val id = if (isTest) NOTIFICATION_ID_TEST_PADA else NOTIFICATION_ID_PADA
        notifySafely(context, id, notification)
    }

    /**
     * Notification when the Vedic Planetary Hora ruler shifts.
     */
    fun sendHoraChangeNotification(
        context: Context,
        info: NakshatraInfo,
        isTest: Boolean = false
    ) {
        createNotificationChannels(context)
        val contentIntent = createContentIntent(context)
        val hora = info.hora.currentHora
        val next = info.hora.nextHora
        val periodLabel = if (hora.isDayHora) "Day" else "Night"

        val title = if (isTest) {
            "🪐 Test Hora: ${hora.planet.englishName} (${hora.planet.sanskritName})"
        } else {
            "🪐 Hora: ${hora.planet.englishName} (${hora.planet.sanskritName})"
        }
        val body = "$periodLabel Hora ${hora.periodNumber}/12 · ${hora.planet.quality} | Next: ${next.planet.englishName} at ${hora.endTimeFormatted}"

        val expandedDetail = buildString {
            append("🪐 ${hora.planet.englishName} (${hora.planet.sanskritName}) Hora · ${hora.startTimeFormatted} – ${hora.endTimeFormatted}\n")
            append("Quality: ${hora.planet.quality} · ${hora.planet.guidance}\n")
            append("Next Hora: ${next.planet.englishName} | Vedic Vara: ${info.hora.vedicVaraName}")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_HORA_CHANGE_ID)
            .setSmallIcon(R.drawable.ic_nakshatra_moon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedDetail))
            .setColor(GOLD_ACCENT_COLOR)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        val id = if (isTest) NOTIFICATION_ID_TEST_HORA else NOTIFICATION_ID_HORA
        notifySafely(context, id, notification)
    }

    /**
     * 1-hour pre-transition warning before Nakshatra boundary crossing.
     */
    fun sendUpcomingAlertNotification(
        context: Context,
        currentNakshatra: Nakshatra,
        nextNakshatra: Nakshatra,
        approxTime: String
    ) {
        createNotificationChannels(context)
        val contentIntent = createContentIntent(context)

        val watchTitle = "⏳ Nakshatra Soon: ${nextNakshatra.nameEn}"
        val watchBody = "${currentNakshatra.nameEn} → ${nextNakshatra.nameEn} around $approxTime"

        val expandedDetail = "⏳ ${currentNakshatra.nameEn} → ${nextNakshatra.nameEn} (${nextNakshatra.nameSa})\n" +
            "Estimated transition at ~$approxTime (within ~1 hour).\n" +
            "Next Ruler: ${nextNakshatra.rulingPlanet} | Muhurta: ${nextNakshatra.muhurtaCategory}"

        val notification = NotificationCompat.Builder(context, CHANNEL_UPCOMING_ID)
            .setSmallIcon(R.drawable.ic_nakshatra_moon)
            .setContentTitle(watchTitle)
            .setContentText(watchBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedDetail))
            .setColor(GOLD_ACCENT_COLOR)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        notifySafely(context, NOTIFICATION_ID_UPCOMING, notification)
    }

    private fun createContentIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(context, 0, intent, flags)
    }

    private fun notifySafely(context: Context, id: Int, notification: Notification) {
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted yet on Android 13+
        }
    }
}
