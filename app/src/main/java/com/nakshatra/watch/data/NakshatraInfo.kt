package com.nakshatra.watch.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.floor

/**
 * Scheduled future Nakshatra transition with entry, exit, and duration.
 */
data class UpcomingTransition(
    val nakshatra: Nakshatra,
    val startEpochMillis: Long,
    val endEpochMillis: Long
) {
    val durationMillis: Long
        get() = (endEpochMillis - startEpochMillis).coerceAtLeast(0L)

    val durationFormatted: String
        get() = NakshatraInfo.formatDuration(durationMillis)

    val startDateTimeFormatted: String
        get() = NakshatraInfo.formatDayAndTime(startEpochMillis)

    val endDateTimeFormatted: String
        get() = NakshatraInfo.formatDayAndTime(endEpochMillis)
}

/**
 * Vedic Panchang (5 limbs) and solar-lunar phase telemetry.
 */
data class PanchangSnapshot(
    val tithiNumber: Int,                       // 1 to 30
    val tithiName: String,                      // e.g., "Krishna Panchami"
    val paksha: String,                         // "Shukla Paksha" or "Krishna Paksha"
    val tithiProgressPercent: Float,            // 0 to 100
    val yogaNumber: Int,                        // 1 to 27
    val yogaName: String,                       // e.g., "Siddha"
    val yogaQuality: String,                    // "Auspicious", "Inauspicious", "Caution"
    val yogaProgressPercent: Float,             // 0 to 100
    val karanaName: String,                     // e.g., "Taitila"
    val karanaType: String,                     // "Movable" or "Fixed"
    val varaName: String,                       // e.g., "Budhavara (Wednesday)"
    val varaLord: String,                       // e.g., "Mercury"
    val moonPhaseName: String,                  // e.g., "Waning Gibbous"
    val moonPhaseEmoji: String,                 // e.g., "🌖"
    val moonIlluminationPercent: Float,         // 0 to 100
    val lunarAgeDays: Double,                   // Days since New Moon (0..29.53)
    val elongationDegrees: Double,              // Moon - Sun (0..360)
    val sunSiderealLongitude: Double,           // Sun sidereal degrees (0..360)
    val sunRashiName: String,                   // e.g., "Sagittarius"
    val sunRashiNameSa: String,                 // e.g., "Dhanu (धनु)"
    val sunNakshatra: Nakshatra,
    val sunPada: Int
) {
    val sunSiderealLongitudeDms: String
        get() = NakshatraInfo.formatDms(sunSiderealLongitude)

    val elongationDms: String
        get() = NakshatraInfo.formatDms(elongationDegrees)
}

/**
 * Complete snapshot of real-time Moon Nakshatra position, Pada,
 * lunar kinematics, Panchang, and multi-day transition schedule.
 */
data class NakshatraInfo(
    val currentNakshatra: Nakshatra,
    val currentPada: Int,                           // 1 to 4
    val nextNakshatra: Nakshatra,
    val siderealLongitude: Double,                  // In degrees (0° to 360°)
    val tropicalLongitude: Double,                  // In degrees (0° to 360°)
    val ayanamsa: Double,                           // Lahiri Ayanamsa in degrees
    val progressPercent: Float,                     // 0.0% to 100.0%
    val padaProgressPercent: Float,                 // 0.0% to 100.0%
    val degreesIntoNakshatra: Double,               // 0.0° to 13.3333°
    val degreesRemainingInNakshatra: Double,        // 0.0° to 13.3333°
    val enteredAtEpochMillis: Long,                 // When Moon entered current nakshatra
    val nextTransitionEpochMillis: Long,            // Estimated epoch when entering next nakshatra
    val millisecondsUntilTransition: Long,          // Milliseconds from calculation to transition
    val nextPadaEpochMillis: Long,                  // Estimated epoch when current pada ends
    val millisecondsUntilNextPada: Long,            // Milliseconds until next pada
    val isUpcomingTransition: Boolean,              // True if transition is within ~1 hour
    val rashiName: String,                          // Western Zodiac Sign (e.g., "Taurus")
    val rashiNameSa: String,                        // Vedic Rashi (e.g., "Vrishabha (वृषभ)")
    val rashiLord: String,                          // Planetary ruler of Moon's Rashi
    val degreeInRashi: Double,                      // Degree within current sign (0° to 30°)
    val navamsaSignEn: String,                      // D9 Navamsa sign (English)
    val navamsaSignSa: String,                      // D9 Navamsa sign (Sanskrit)
    val moonSpeedDegPerDay: Double,                 // Instantaneous angular velocity (°/day)
    val panchang: PanchangSnapshot,                 // Tithi, Yoga, Karana, Vara, Sun, Phase
    val hora: HoraSnapshot,                         // Sunrise, Sunset & 24 Planetary Horas
    val upcomingTransitions: List<UpcomingTransition>, // Next 5 Nakshatras
    val calculationTimestamp: Long = System.currentTimeMillis()
) {
    val siderealLongitudeDms: String
        get() = formatDms(siderealLongitude)

    val tropicalLongitudeDms: String
        get() = formatDms(tropicalLongitude)

    val degreeInRashiDms: String
        get() = formatDms(degreeInRashi)

    val degreesIntoNakshatraDms: String
        get() = formatDms(degreesIntoNakshatra)

    val degreesRemainingDms: String
        get() = formatDms(degreesRemainingInNakshatra)

    val ayanamsaDms: String
        get() = formatDms(ayanamsa)

    val currentPadaSyllable: String
        get() = currentNakshatra.syllableForPada(currentPada)

    val nextPadaNumber: Int
        get() = if (currentPada < 4) currentPada + 1 else 1

    val nextPadaSyllable: String
        get() = if (currentPada < 4) {
            currentNakshatra.syllableForPada(currentPada + 1)
        } else {
            nextNakshatra.syllableForPada(1)
        }

    val totalDurationMillis: Long
        get() = (nextTransitionEpochMillis - enteredAtEpochMillis).coerceAtLeast(0L)

    val totalDurationFormatted: String
        get() = formatDuration(totalDurationMillis)

    val enteredAtFormatted: String
        get() = formatDayAndTime(enteredAtEpochMillis)

    val timeUntilTransitionFormatted: String
        get() = formatDuration(millisecondsUntilTransition)

    val timeUntilNextPadaFormatted: String
        get() = formatDuration(millisecondsUntilNextPada)

    val nextTransitionTimeFormatted: String
        get() = formatClockTime(nextTransitionEpochMillis)

    val nextTransitionDayTimeFormatted: String
        get() = formatDayAndTime(nextTransitionEpochMillis)

    val nextPadaTimeFormatted: String
        get() = formatClockTime(nextPadaEpochMillis)

    val lastUpdatedFormatted: String
        get() = formatClockTime(calculationTimestamp)

    val moonSpeedPerHour: Double
        get() = moonSpeedDegPerDay / 24.0

    val moonSpeedCategory: String
        get() = when {
            moonSpeedDegPerDay >= 14.2 -> "Very Fast"
            moonSpeedDegPerDay >= 13.4 -> "Fast"
            moonSpeedDegPerDay <= 12.2 -> "Slow"
            else -> "Average"
        }

    /**
     * Concise title optimized for smartwatch notification header
     */
    val watchNotificationTitle: String
        get() = "🌙 ${currentNakshatra.nameEn}"

    /**
     * Concise single-line summary optimized for smartwatch mirrored notifications
     * Format: "Pada [N] | [Planet] | Next: [Next Nakshatra] ~[time]"
     */
    val watchNotificationBody: String
        get() = "Pada $currentPada | ${currentNakshatra.rulingPlanet} | Next: ${nextNakshatra.nameEn} ~$timeUntilTransitionFormatted"

    companion object {
        fun formatDms(deg: Double): String {
            val normalized = ((deg % 360.0) + 360.0) % 360.0
            val d = floor(normalized).toInt()
            val remM = (normalized - d) * 60.0
            val m = floor(remM).toInt()
            val s = floor((remM - m) * 60.0).toInt()
            return String.format(Locale.US, "%d° %02d' %02d\"", d, m, s)
        }

        fun formatDuration(millis: Long): String {
            if (millis <= 0L) return "Imminent"
            val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(millis)
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60
            return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
        }

        fun formatClockTime(epochMillis: Long): String {
            val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
            return sdf.format(Date(epochMillis))
        }

        fun formatDayAndTime(epochMillis: Long): String {
            val nowCal = Calendar.getInstance()
            val targetCal = Calendar.getInstance().apply { timeInMillis = epochMillis }
            val clock = formatClockTime(epochMillis)

            val sameYear = nowCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR)
            val dayDiff = targetCal.get(Calendar.DAY_OF_YEAR) - nowCal.get(Calendar.DAY_OF_YEAR)

            return when {
                sameYear && dayDiff == 0 -> "Today $clock"
                sameYear && dayDiff == 1 -> "Tom $clock"
                sameYear && dayDiff == -1 -> "Yest $clock"
                else -> {
                    val sdf = SimpleDateFormat("EEE, MMM d · h:mm a", Locale.getDefault())
                    sdf.format(Date(epochMillis))
                }
            }
        }
    }
}
