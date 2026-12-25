package com.nakshatra.watch.astronomy

import com.nakshatra.watch.data.HoraLocation
import com.nakshatra.watch.data.HoraPlanet
import com.nakshatra.watch.data.HoraSlot
import com.nakshatra.watch.data.HoraSnapshot
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Calculates local Sunrise, Sunset, and the 24 Vedic Planetary Horas (12 Day + 12 Night)
 * using Jean Meeus / NOAA solar zenith algorithms (90.833° apparent horizon).
 */
object HoraCalculator {

    private const val MILLIS_PER_DAY = 86_400_000L
    private const val UNIX_EPOCH_JD = 2440587.5
    private const val J2000_JD = 2451545.0
    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI
    private const val ZENITH_COS = -0.01453859 // cos(90.833°) for atmospheric refraction + solar radius

    private val VARA_INFO_BY_DAY_OF_WEEK = mapOf(
        Calendar.SUNDAY to ("Ravivara (Sunday)" to HoraPlanet.SUN),
        Calendar.MONDAY to ("Somavara (Monday)" to HoraPlanet.MOON),
        Calendar.TUESDAY to ("Mangalavara (Tuesday)" to HoraPlanet.MARS),
        Calendar.WEDNESDAY to ("Budhavara (Wednesday)" to HoraPlanet.MERCURY),
        Calendar.THURSDAY to ("Guruvara (Thursday)" to HoraPlanet.JUPITER),
        Calendar.FRIDAY to ("Shukravara (Friday)" to HoraPlanet.VENUS),
        Calendar.SATURDAY to ("Shanivara (Saturday)" to HoraPlanet.SATURN)
    )

    /**
     * Resolves a sensible offline default location from the device timezone when user hasn't picked one.
     */
    fun defaultLocationForTimeZone(timeZone: TimeZone = TimeZone.getDefault()): HoraLocation {
        return when (timeZone.id) {
            "Asia/Kolkata", "Asia/Calcutta" -> HoraLocation.DEFAULT_CITY
            "Asia/Kathmandu", "Asia/Katmandu" -> HoraLocation("Kathmandu, NP", 27.7172, 85.3240)
            "Europe/London" -> HoraLocation("London, UK", 51.5074, -0.1278)
            "Asia/Dubai" -> HoraLocation("Dubai, UAE", 25.2048, 55.2708)
            "Asia/Singapore" -> HoraLocation("Singapore, SG", 1.3521, 103.8198)
            "America/New_York" -> HoraLocation("New York, US", 40.7128, -74.0060)
            "America/Los_Angeles" -> HoraLocation("San Francisco, US", 37.7749, -122.4194)
            "Asia/Tokyo" -> HoraLocation("Tokyo, JP", 35.6762, 139.6503)
            "Australia/Sydney" -> HoraLocation("Sydney, AU", -33.8688, 151.2093)
            else -> HoraLocation.DEFAULT_CITY
        }
    }

    /**
     * Computes Sunrise & Sunset epoch milliseconds for the local calendar date containing [dateAnchorMillis].
     * Returns Pair(sunriseMillis, sunsetMillis), or null in extreme polar day/night regions.
     */
    fun calculateSunriseSunset(
        dateAnchorMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<Long, Long>? {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = dateAnchorMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val jd0 = julianDayZeroUt(year, month, day)

        // First-pass estimate at 06:00 & 18:00 local solar time
        val approxNoonJd = jd0 + 0.5 - (longitude / 360.0)
        val sunriseMinUtc = solveSunEventMinutesUtc(approxNoonJd - 0.25, latitude, longitude, isSunrise = true)
            ?: return null
        val sunsetMinUtc = solveSunEventMinutesUtc(approxNoonJd + 0.25, latitude, longitude, isSunrise = false)
            ?: return null

        // Second pass using refined JD for ~minute-accurate sunrise/sunset
        val jdSunrise = jd0 + sunriseMinUtc / 1440.0
        val jdSunset = jd0 + sunsetMinUtc / 1440.0
        val refinedSunriseMin = solveSunEventMinutesUtc(jdSunrise, latitude, longitude, isSunrise = true)
            ?: return null
        val refinedSunsetMin = solveSunEventMinutesUtc(jdSunset, latitude, longitude, isSunrise = false)
            ?: return null

        val utcMidnightMillis = ((jd0 - UNIX_EPOCH_JD) * MILLIS_PER_DAY.toDouble()).toLong()
        val sunriseEpoch = utcMidnightMillis + (refinedSunriseMin * 60_000.0).toLong()
        val sunsetEpoch = utcMidnightMillis + (refinedSunsetMin * 60_000.0).toLong()

        return sunriseEpoch to sunsetEpoch
    }

    private fun solveSunEventMinutesUtc(
        jdEstimate: Double,
        latitude: Double,
        longitude: Double,
        isSunrise: Boolean
    ): Double? {
        val t = (jdEstimate - J2000_JD) / 36525.0

        val l0 = MoonCalculator.normalizeDegrees(280.46646 + t * (36000.76983 + 0.0003032 * t))
        val m = MoonCalculator.normalizeDegrees(357.52911 + t * (35999.05029 - 0.0001537 * t))
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)

        val radM = m * DEG_TO_RAD
        val sunEqCenter = sin(radM) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sin(2.0 * radM) * (0.019993 - 0.000101 * t) +
            sin(3.0 * radM) * 0.000289

        val trueLon = l0 + sunEqCenter
        val omega = (125.04 - 1934.136 * t) * DEG_TO_RAD
        val apparentLon = (trueLon - 0.00569 - 0.00478 * sin(omega)) * DEG_TO_RAD

        val meanObliq = 23.0 + (26.0 + (21.448 - t * (46.8150 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val obliqCorr = (meanObliq + 0.00256 * cos(omega)) * DEG_TO_RAD

        val decl = asin(sin(obliqCorr) * sin(apparentLon))
        val latRad = latitude * DEG_TO_RAD

        val cosH0 = (ZENITH_COS - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))
        if (cosH0 < -1.0 || cosH0 > 1.0) return null

        val h0Deg = acos(cosH0) * RAD_TO_DEG

        val tanHalfObliq = tan(obliqCorr / 2.0)
        val varY = tanHalfObliq * tanHalfObliq
        val radL0 = l0 * DEG_TO_RAD
        val eqOfTime = 4.0 * RAD_TO_DEG * (
            varY * sin(2.0 * radL0) -
                2.0 * e * sin(radM) +
                4.0 * e * varY * sin(radM) * cos(2.0 * radL0) -
                0.5 * varY * varY * sin(4.0 * radL0) -
                1.25 * e * e * sin(2.0 * radM)
            )

        val solarNoonMinUtc = 720.0 - 4.0 * longitude - eqOfTime
        val eventMinUtc = if (isSunrise) {
            solarNoonMinUtc - 4.0 * h0Deg
        } else {
            solarNoonMinUtc + 4.0 * h0Deg
        }
        // Relative to 0h UTC of jd0
        return eventMinUtc
    }

    private fun julianDayZeroUt(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716.0)) + floor(30.6001 * (m + 1.0)) + day + b - 1524.5
    }

    /**
     * Computes the active Vedic Hora, Sunrise/Sunset boundaries, and full 24-Hora schedule.
     */
    fun calculateHoraSnapshot(
        epochMillis: Long = System.currentTimeMillis(),
        location: HoraLocation = defaultLocationForTimeZone(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): HoraSnapshot {
        val todayEvents = calculateSunriseSunset(epochMillis, location.latitude, location.longitude, timeZone)
        val yesterdayEvents = calculateSunriseSunset(
            epochMillis - MILLIS_PER_DAY,
            location.latitude,
            location.longitude,
            timeZone
        )
        val tomorrowEvents = calculateSunriseSunset(
            epochMillis + MILLIS_PER_DAY,
            location.latitude,
            location.longitude,
            timeZone
        )

        var fallbackUsed = false
        val vedicAnchorMillis: Long
        val vedicSunrise: Long
        val vedicSunset: Long
        val nextSunrise: Long

        if (todayEvents != null && yesterdayEvents != null && tomorrowEvents != null) {
            val (todayRise, todaySet) = todayEvents
            if (epochMillis >= todayRise) {
                vedicAnchorMillis = epochMillis
                vedicSunrise = todayRise
                vedicSunset = todaySet
                nextSunrise = tomorrowEvents.first
            } else {
                // Before local sunrise -> still in yesterday's Vedic day
                vedicAnchorMillis = epochMillis - MILLIS_PER_DAY
                vedicSunrise = yesterdayEvents.first
                vedicSunset = yesterdayEvents.second
                nextSunrise = todayRise
            }
        } else {
            // Polar region fallback: 6:00 AM to 6:00 PM local equal 60m hours
            fallbackUsed = true
            val baseCal = Calendar.getInstance(timeZone).apply {
                timeInMillis = epochMillis
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val hour = baseCal.get(Calendar.HOUR_OF_DAY)
            if (hour < 6) {
                baseCal.add(Calendar.DAY_OF_MONTH, -1)
            }
            vedicAnchorMillis = baseCal.timeInMillis
            baseCal.set(Calendar.HOUR_OF_DAY, 6)
            vedicSunrise = baseCal.timeInMillis
            vedicSunset = vedicSunrise + 12 * 3_600_000L
            nextSunrise = vedicSunrise + 24 * 3_600_000L
        }

        // Determine Vedic Vara (weekday at vedicSunrise)
        val varaCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = vedicAnchorMillis
        }
        val (vedicVaraName, vedicVaraLord) = VARA_INFO_BY_DAY_OF_WEEK[varaCal.get(Calendar.DAY_OF_WEEK)]
            ?: ("Ravivara (Sunday)" to HoraPlanet.SUN)

        val dayLordOffset = HoraPlanet.CHALDEAN_ORDER.indexOf(vedicVaraLord)
        val dayDuration = (vedicSunset - vedicSunrise).coerceAtLeast(12_000L)
        val nightDuration = (nextSunrise - vedicSunset).coerceAtLeast(12_000L)

        val schedule = ArrayList<HoraSlot>(24)
        for (i in 0 until 24) {
            val isDay = i < 12
            val start = if (isDay) {
                vedicSunrise + (dayDuration * i) / 12
            } else {
                vedicSunset + (nightDuration * (i - 12)) / 12
            }
            val end = if (isDay) {
                vedicSunrise + (dayDuration * (i + 1)) / 12
            } else {
                vedicSunset + (nightDuration * (i - 11)) / 12
            }
            val planet = HoraPlanet.CHALDEAN_ORDER[(dayLordOffset + i) % 7]
            schedule.add(
                HoraSlot(
                    indexInDay = i + 1,
                    isDayHora = isDay,
                    planet = planet,
                    startEpochMillis = start,
                    endEpochMillis = end
                )
            )
        }

        val currentSlotIndex = schedule.indexOfFirst {
            epochMillis >= it.startEpochMillis && epochMillis < it.endEpochMillis
        }.let { if (it >= 0) it else 23 }

        val currentHora = schedule[currentSlotIndex]
        val nextHora = if (currentSlotIndex < 23) {
            schedule[currentSlotIndex + 1]
        } else {
            // First Hora of next Vedic day = next Vara lord
            val nextVaraLord = HoraPlanet.CHALDEAN_ORDER[(dayLordOffset + 24) % 7]
            val tomorrowDayDur = if (tomorrowEvents != null) {
                (tomorrowEvents.second - tomorrowEvents.first).coerceAtLeast(12_000L)
            } else {
                dayDuration
            }
            val nextEnd = nextSunrise + (tomorrowDayDur / 12)
            HoraSlot(
                indexInDay = 1,
                isDayHora = true,
                planet = nextVaraLord,
                startEpochMillis = nextSunrise,
                endEpochMillis = nextEnd
            )
        }

        val span = (currentHora.endEpochMillis - currentHora.startEpochMillis).coerceAtLeast(1L)
        val elapsed = (epochMillis - currentHora.startEpochMillis).coerceIn(0L, span)
        val progressPercent = ((elapsed.toDouble() / span.toDouble()) * 100.0).toFloat().coerceIn(0f, 100f)
        val remaining = (currentHora.endEpochMillis - epochMillis).coerceAtLeast(0L)

        return HoraSnapshot(
            currentHora = currentHora,
            nextHora = nextHora,
            vedicVaraName = vedicVaraName,
            vedicVaraLord = vedicVaraLord,
            sunriseEpochMillis = vedicSunrise,
            sunsetEpochMillis = vedicSunset,
            nextSunriseEpochMillis = nextSunrise,
            progressPercent = progressPercent,
            millisecondsRemaining = remaining,
            location = location,
            isApproximateSolarFallback = fallbackUsed,
            daySchedule = schedule
        )
    }
}
