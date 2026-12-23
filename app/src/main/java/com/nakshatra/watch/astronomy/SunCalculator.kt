package com.nakshatra.watch.astronomy

import kotlin.math.PI
import kotlin.math.sin

/**
 * Calculates the Sun's apparent tropical ecliptic longitude based on
 * Jean Meeus' "Astronomical Algorithms" (Chapter 25: Solar Coordinates).
 *
 * Accurate to within ~0.01°, sufficient for Tithi, Karana, Nitya Yoga,
 * Moon Phase/Illumination, and Solar Nakshatra calculations.
 */
object SunCalculator {

    private const val J2000_EPOCH_JD = 2451545.0
    private const val UNIX_EPOCH_JD = 2440587.5
    private const val MILLIS_PER_DAY = 86400000.0
    private const val DAYS_PER_CENTURY = 36525.0
    private const val DEG_TO_RAD = PI / 180.0

    /**
     * Compute Sun's Apparent Tropical Ecliptic Longitude (in degrees, [0.0, 360.0))
     * at the given UTC epoch timestamp.
     */
    fun calculateTropicalLongitude(epochMillis: Long): Double {
        val jd = UNIX_EPOCH_JD + (epochMillis / MILLIS_PER_DAY)
        val t = (jd - J2000_EPOCH_JD) / DAYS_PER_CENTURY
        val t2 = t * t

        // Geometric mean longitude of the Sun (L0)
        val l0 = MoonCalculator.normalizeDegrees(
            280.46646 + 36000.76983 * t + 0.0003032 * t2
        )

        // Mean anomaly of the Sun (M)
        val m = MoonCalculator.normalizeDegrees(
            357.52911 + 35999.05029 * t - 0.0001537 * t2
        )
        val radM = m * DEG_TO_RAD

        // Sun's equation of the center (C)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t2) * sin(radM) +
            (0.019993 - 0.000101 * t) * sin(2.0 * radM) +
            0.000289 * sin(3.0 * radM)

        val trueLon = l0 + c

        // Apparent longitude (corrected for nutation & aberration)
        val omega = MoonCalculator.normalizeDegrees(125.04 - 1934.136 * t) * DEG_TO_RAD
        val apparentLon = trueLon - 0.00569 - 0.00478 * sin(omega)

        return MoonCalculator.normalizeDegrees(apparentLon)
    }
}
