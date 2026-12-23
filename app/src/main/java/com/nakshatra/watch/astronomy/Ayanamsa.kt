package com.nakshatra.watch.astronomy

import kotlin.math.PI
import kotlin.math.sin

/**
 * Computes Lahiri (Chitra Paksha) Ayanamsa.
 *
 * Lahiri Ayanamsa is the official standard adopted by the Government of India
 * Calendar Reform Committee (1952) and the Indian Astronomical Ephemeris.
 * It places the fixed star Spica (Chitra) at exactly 180°00'00" sidereal longitude.
 */
object Ayanamsa {

    private const val J2000_EPOCH_JD = 2451545.0
    private const val UNIX_EPOCH_JD = 2440587.5
    private const val MILLIS_PER_DAY = 86400000.0
    private const val DAYS_PER_CENTURY = 36525.0
    private const val DEG_TO_RAD = PI / 180.0

    // Lahiri Ayanamsa at epoch J2000.0: 23° 51' 25.532"
    private const val LAHIRI_J2000_DEG = 23.857092

    /**
     * Calculates the True Lahiri Ayanamsa in degrees for a given UTC epoch timestamp.
     */
    fun calculateLahiri(epochMillis: Long): Double {
        val jd = UNIX_EPOCH_JD + (epochMillis / MILLIS_PER_DAY)
        val t = (jd - J2000_EPOCH_JD) / DAYS_PER_CENTURY
        val t2 = t * t

        // Mean Ayanamsa with IAU precession
        val meanAyanamsa = LAHIRI_J2000_DEG + 1.396971 * t + 0.000308 * t2

        // Nutation correction (True Ayanamsa)
        val omega = MoonCalculator.normalizeDegrees(125.04452 - 1934.136261 * t + 0.0020708 * t2) * DEG_TO_RAD
        val lSun = MoonCalculator.normalizeDegrees(280.4665 + 36000.7698 * t) * DEG_TO_RAD
        val nutation = -0.004778 * sin(omega) - 0.000367 * sin(2.0 * lSun)

        return meanAyanamsa + nutation
    }

    /**
     * Converts a Tropical Ecliptic Longitude into Sidereal Longitude using Lahiri Ayanamsa.
     */
    fun toSidereal(tropicalLon: Double, epochMillis: Long): Double {
        val ayanamsa = calculateLahiri(epochMillis)
        return MoonCalculator.normalizeDegrees(tropicalLon - ayanamsa)
    }
}
