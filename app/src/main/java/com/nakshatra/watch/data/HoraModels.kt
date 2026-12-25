package com.nakshatra.watch.data

/**
 * Location coordinates used for computing local Sunrise, Sunset, and true Vedic Horas.
 */
data class HoraLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double
) {
    companion object {
        val DEFAULT_CITY = HoraLocation("New Delhi, IN", 28.6139, 77.2090)

        val PRESET_CITIES: List<HoraLocation> = listOf(
            HoraLocation("New Delhi, IN", 28.6139, 77.2090),
            HoraLocation("Mumbai, IN", 19.0760, 72.8777),
            HoraLocation("Bengaluru, IN", 12.9716, 77.5946),
            HoraLocation("Chennai, IN", 13.0827, 80.2707),
            HoraLocation("Hyderabad, IN", 17.3850, 78.4867),
            HoraLocation("Kolkata, IN", 22.5726, 88.3639),
            HoraLocation("Pune, IN", 18.5204, 73.8567),
            HoraLocation("Ahmedabad, IN", 23.0225, 72.5714),
            HoraLocation("Jaipur, IN", 26.9124, 75.7873),
            HoraLocation("Varanasi, IN", 25.3176, 82.9739),
            HoraLocation("Lucknow, IN", 26.8467, 80.9462),
            HoraLocation("Ujjain, IN", 23.1765, 75.7885),
            HoraLocation("Kathmandu, NP", 27.7172, 85.3240),
            HoraLocation("London, UK", 51.5074, -0.1278),
            HoraLocation("Dubai, UAE", 25.2048, 55.2708),
            HoraLocation("Singapore, SG", 1.3521, 103.8198),
            HoraLocation("New York, US", 40.7128, -74.0060),
            HoraLocation("San Francisco, US", 37.7749, -122.4194),
            HoraLocation("Tokyo, JP", 35.6762, 139.6503),
            HoraLocation("Sydney, AU", -33.8688, 151.2093)
        )
    }
}

/**
 * Classical Chaldean/Vedic planetary Hora ruler with astrological guidance.
 */
enum class HoraPlanet(
    val englishName: String,
    val sanskritName: String,
    val quality: String,
    val guidance: String
) {
    SUN("Sun", "सूर्य", "Dynamic", "Leadership, authority, vitality & government work"),
    VENUS("Venus", "शुक्र", "Auspicious", "Arts, romance, travel, comforts & gatherings"),
    MERCURY("Mercury", "बुध", "Auspicious", "Learning, trade, writing, analysis & communication"),
    MOON("Moon", "चन्द्र", "Auspicious", "Home, peace, creativity, nurturing & gentle starts"),
    SATURN("Saturn", "शनि", "Cautious", "Discipline, routine, endurance & structural work"),
    JUPITER("Jupiter", "गुरु", "Auspicious", "Wisdom, finance, auspicious rites & mentoring"),
    MARS("Mars", "मंगल", "Energetic", "Bold action, sports, debate & technical execution");

    companion object {
        // Descending Chaldean orbital order used for Hora progression
        val CHALDEAN_ORDER: List<HoraPlanet> = listOf(
            SATURN, JUPITER, MARS, SUN, VENUS, MERCURY, MOON
        )
    }
}

/**
 * A single Planetary Hora interval (one of the 24 Horas in a Vedic day).
 */
data class HoraSlot(
    val indexInDay: Int,            // 1 to 24 (1..12 Day, 13..24 Night)
    val isDayHora: Boolean,
    val planet: HoraPlanet,
    val startEpochMillis: Long,
    val endEpochMillis: Long
) {
    val periodNumber: Int
        get() = if (isDayHora) indexInDay else indexInDay - 12

    val durationMinutes: Int
        get() = ((endEpochMillis - startEpochMillis) / 60_000L).toInt().coerceAtLeast(1)

    val startTimeFormatted: String
        get() = NakshatraInfo.formatClockTime(startEpochMillis)

    val endTimeFormatted: String
        get() = NakshatraInfo.formatClockTime(endEpochMillis)
}

/**
 * Real-time Vedic Planetary Hora snapshot for the active moment and location.
 */
data class HoraSnapshot(
    val currentHora: HoraSlot,
    val nextHora: HoraSlot,
    val vedicVaraName: String,          // Sunrise-to-sunrise Vedic weekday
    val vedicVaraLord: HoraPlanet,
    val sunriseEpochMillis: Long,
    val sunsetEpochMillis: Long,
    val nextSunriseEpochMillis: Long,
    val progressPercent: Float,         // 0..100
    val millisecondsRemaining: Long,
    val location: HoraLocation,
    val isApproximateSolarFallback: Boolean,
    val daySchedule: List<HoraSlot>     // All 24 Horas for current Vedic day
) {
    val sunriseFormatted: String
        get() = NakshatraInfo.formatClockTime(sunriseEpochMillis)

    val sunsetFormatted: String
        get() = NakshatraInfo.formatClockTime(sunsetEpochMillis)

    val nextSunriseFormatted: String
        get() = NakshatraInfo.formatClockTime(nextSunriseEpochMillis)

    val remainingFormatted: String
        get() = NakshatraInfo.formatDuration(millisecondsRemaining)

    val dayLengthFormatted: String
        get() = NakshatraInfo.formatDuration((sunsetEpochMillis - sunriseEpochMillis).coerceAtLeast(0L))

    val nightLengthFormatted: String
        get() = NakshatraInfo.formatDuration((nextSunriseEpochMillis - sunsetEpochMillis).coerceAtLeast(0L))
}
