package com.nakshatra.watch.astronomy

import com.nakshatra.watch.data.HoraLocation
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.data.PanchangSnapshot
import com.nakshatra.watch.data.UpcomingTransition
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor

/**
 * High-precision Vedic Lunar Nakshatra, Pada, and Panchang calculator.
 *
 * Divides the 360° sidereal zodiac into 27 equal Nakshatras of 13°20' (13.333333°)
 * each, and 4 Padas of 3°20' (3.333333°) each. Calculates exact entry/exit
 * transition times, lunar velocity, Navamsa, and Panchang limbs using Meeus ephemerides.
 */
object NakshatraCalculator {

    private const val SYNODIC_MONTH_DAYS = 29.530588853
    private const val AVERAGE_MOON_SPEED_DEG_PER_HOUR = 0.549015

    private val RASHI_NAMES_EN = listOf(
        "Aries", "Taurus", "Gemini", "Cancer",
        "Leo", "Virgo", "Libra", "Scorpio",
        "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    )

    private val RASHI_NAMES_SA = listOf(
        "Mesha (मेष)", "Vrishabha (वृषभ)", "Mithuna (मिथुन)", "Karka (कर्क)",
        "Simha (सिंह)", "Kanya (कन्या)", "Tula (तुला)", "Vrishchika (वृश्चिक)",
        "Dhanu (धनु)", "Makara (मकर)", "Kumbha (कुम्भ)", "Meena (मीन)"
    )

    private val RASHI_LORDS = listOf(
        "Mars", "Venus", "Mercury", "Moon",
        "Sun", "Mercury", "Venus", "Mars",
        "Jupiter", "Saturn", "Saturn", "Jupiter"
    )

    private val TITHI_BASE_NAMES = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi"
    )

    private val NITYA_YOGA_NAMES = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana",
        "Atiganda", "Sukarma", "Dhriti", "Shoola", "Ganda",
        "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra",
        "Siddhi", "Vyatipata", "Variyan", "Parigha", "Shiva",
        "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma",
        "Indra", "Vaidhriti"
    )

    private val INAUSPICIOUS_YOGA_INDICES = setOf(0, 5, 8, 9, 12, 14, 16, 18, 26)
    private val SEVERE_YOGA_INDICES = setOf(16, 26) // Vyatipata & Vaidhriti

    private val MOVABLE_KARANAS = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti (Bhadra)"
    )

    /**
     * Compute current Sidereal Moon Longitude at a given timestamp.
     */
    fun getSiderealLongitude(epochMillis: Long): Double {
        val tropical = MoonCalculator.calculateTropicalLongitude(epochMillis)
        return Ayanamsa.toSidereal(tropical, epochMillis)
    }

    /**
     * Complete calculation of Nakshatra, Pada, kinematics, Panchang, and upcoming schedule.
     */
    fun calculateCurrentInfo(
        epochMillis: Long = System.currentTimeMillis(),
        location: HoraLocation = HoraCalculator.defaultLocationForTimeZone()
    ): NakshatraInfo {
        val tropicalLon = MoonCalculator.calculateTropicalLongitude(epochMillis)
        val ayanamsa = Ayanamsa.calculateLahiri(epochMillis)
        val siderealLon = MoonCalculator.normalizeDegrees(tropicalLon - ayanamsa)

        // Nakshatra Index (0 to 26)
        val rawIndex = floor(siderealLon / Nakshatra.SPAN_DEGREES).toInt()
        val index = ((rawIndex % 27) + 27) % 27
        val currentNakshatra = Nakshatra.getByIndex(index)
        val nextNakshatra = Nakshatra.getByIndex((index + 1) % 27)

        // Degrees within current Nakshatra (0.0° to 13.333333°)
        val nakshatraStartDegree = index * Nakshatra.SPAN_DEGREES
        val degreesIntoNakshatra = siderealLon - nakshatraStartDegree
        val degreesRemaining = (Nakshatra.SPAN_DEGREES - degreesIntoNakshatra).coerceAtLeast(0.0)

        // Progress percentage through current nakshatra
        val progressPercent = ((degreesIntoNakshatra / Nakshatra.SPAN_DEGREES) * 100.0)
            .toFloat().coerceIn(0f, 100f)

        // Pada (1, 2, 3, or 4)
        val rawPada = floor(degreesIntoNakshatra / Nakshatra.PADA_SPAN_DEGREES).toInt() + 1
        val currentPada = rawPada.coerceIn(1, 4)

        // Progress percentage through current Pada
        val degreesIntoPada = degreesIntoNakshatra - ((currentPada - 1) * Nakshatra.PADA_SPAN_DEGREES)
        val degreesRemainingInPada = (Nakshatra.PADA_SPAN_DEGREES - degreesIntoPada).coerceAtLeast(0.0)
        val padaProgressPercent = ((degreesIntoPada / Nakshatra.PADA_SPAN_DEGREES) * 100.0)
            .toFloat().coerceIn(0f, 100f)

        // Western & Vedic Rashi (Zodiac Sign) + Lord + Navamsa D9
        val rashiIndex = floor(siderealLon / 30.0).toInt().coerceIn(0, 11)
        val degreeInRashi = siderealLon % 30.0
        val rashiName = RASHI_NAMES_EN[rashiIndex]
        val rashiNameSa = RASHI_NAMES_SA[rashiIndex]
        val rashiLord = RASHI_LORDS[rashiIndex]

        val navamsaIndex = (index * 4 + (currentPada - 1)) % 12
        val navamsaSignEn = RASHI_NAMES_EN[navamsaIndex]
        val navamsaSignSa = RASHI_NAMES_SA[navamsaIndex]

        // Moon instantaneous angular speed (°/day) via symmetric ±10 min difference
        val deltaMs = 600_000L // 10 minutes
        val lonPrev = MoonCalculator.calculateTropicalLongitude(epochMillis - deltaMs)
        val lonNext = MoonCalculator.calculateTropicalLongitude(epochMillis + deltaMs)
        var deltaDeg = lonNext - lonPrev
        if (deltaDeg < 0.0) deltaDeg += 360.0
        val moonSpeedDegPerDay = deltaDeg * (86_400_000.0 / (2.0 * deltaMs))

        // Exact entry & exit of current Nakshatra + next Pada transition
        val enteredAtEpochMillis = findPreviousCrossing(epochMillis, siderealLon, degreesIntoNakshatra)
        val nextTransitionEpochMillis = findForwardCrossing(epochMillis, siderealLon, degreesRemaining)
        val millisUntilTransition = (nextTransitionEpochMillis - epochMillis).coerceAtLeast(0L)
        val isUpcomingTransition = millisUntilTransition in 1L..3_600_000L

        val nextPadaEpochMillis = findForwardCrossing(epochMillis, siderealLon, degreesRemainingInPada)
        val millisUntilNextPada = (nextPadaEpochMillis - epochMillis).coerceAtLeast(0L)

        // Upcoming 5 Nakshatras timeline
        val upcomingTransitions = buildUpcomingSchedule(
            firstStartMillis = nextTransitionEpochMillis,
            firstNakshatraIndex = (index + 1) % 27,
            count = 5
        )

        // Panchang snapshot (Tithi, Yoga, Karana, Vara, Sun, Phase)
        val panchang = calculatePanchang(epochMillis, tropicalLon, siderealLon, ayanamsa)
        val hora = HoraCalculator.calculateHoraSnapshot(epochMillis, location)

        return NakshatraInfo(
            currentNakshatra = currentNakshatra,
            currentPada = currentPada,
            nextNakshatra = nextNakshatra,
            siderealLongitude = siderealLon,
            tropicalLongitude = tropicalLon,
            ayanamsa = ayanamsa,
            progressPercent = progressPercent,
            padaProgressPercent = padaProgressPercent,
            degreesIntoNakshatra = degreesIntoNakshatra,
            degreesRemainingInNakshatra = degreesRemaining,
            enteredAtEpochMillis = enteredAtEpochMillis,
            nextTransitionEpochMillis = nextTransitionEpochMillis,
            millisecondsUntilTransition = millisUntilTransition,
            nextPadaEpochMillis = nextPadaEpochMillis,
            millisecondsUntilNextPada = millisUntilNextPada,
            isUpcomingTransition = isUpcomingTransition,
            rashiName = rashiName,
            rashiNameSa = rashiNameSa,
            rashiLord = rashiLord,
            degreeInRashi = degreeInRashi,
            navamsaSignEn = navamsaSignEn,
            navamsaSignSa = navamsaSignSa,
            moonSpeedDegPerDay = moonSpeedDegPerDay,
            panchang = panchang,
            hora = hora,
            upcomingTransitions = upcomingTransitions,
            calculationTimestamp = epochMillis
        )
    }

    private fun calculatePanchang(
        epochMillis: Long,
        moonTropicalLon: Double,
        moonSiderealLon: Double,
        ayanamsa: Double
    ): PanchangSnapshot {
        val sunTropicalLon = SunCalculator.calculateTropicalLongitude(epochMillis)
        val sunSiderealLon = MoonCalculator.normalizeDegrees(sunTropicalLon - ayanamsa)

        // Moon-Sun elongation [0, 360)
        val elongation = MoonCalculator.normalizeDegrees(moonTropicalLon - sunTropicalLon)

        // Tithi (12° each, 1..30)
        val tithiIndex = floor(elongation / 12.0).toInt().coerceIn(0, 29)
        val tithiNumber = tithiIndex + 1
        val paksha = if (tithiNumber <= 15) "Shukla Paksha" else "Krishna Paksha"
        val tithiName = when (tithiNumber) {
            15 -> "Purnima (Full Moon)"
            30 -> "Amavasya (New Moon)"
            else -> {
                val baseIdx = if (tithiNumber < 15) tithiIndex else tithiIndex - 15
                val prefix = if (tithiNumber < 15) "Shukla" else "Krishna"
                "$prefix ${TITHI_BASE_NAMES[baseIdx]}"
            }
        }
        val tithiProgressPercent = (((elongation % 12.0) / 12.0) * 100.0).toFloat().coerceIn(0f, 100f)

        // Karana (6° each, 0..59)
        val karanaSlot = floor(elongation / 6.0).toInt().coerceIn(0, 59)
        val (karanaName, karanaType) = when (karanaSlot) {
            0 -> "Kimstughna" to "Fixed"
            57 -> "Shakuni" to "Fixed"
            58 -> "Chatushpada" to "Fixed"
            59 -> "Naga" to "Fixed"
            else -> MOVABLE_KARANAS[(karanaSlot - 1) % 7] to "Movable"
        }

        // Nitya Yoga ((MoonSid + SunSid) / 13°20')
        val yogaLon = MoonCalculator.normalizeDegrees(moonSiderealLon + sunSiderealLon)
        val yogaIndex = floor(yogaLon / Nakshatra.SPAN_DEGREES).toInt().coerceIn(0, 26)
        val yogaName = NITYA_YOGA_NAMES[yogaIndex]
        val yogaQuality = when {
            yogaIndex in SEVERE_YOGA_INDICES -> "Caution"
            yogaIndex in INAUSPICIOUS_YOGA_INDICES -> "Inauspicious"
            else -> "Auspicious"
        }
        val yogaProgressPercent = (((yogaLon % Nakshatra.SPAN_DEGREES) / Nakshatra.SPAN_DEGREES) * 100.0)
            .toFloat().coerceIn(0f, 100f)

        // Moon Illumination & Phase
        val illumination = ((1.0 - cos(elongation * PI / 180.0)) / 2.0 * 100.0).toFloat().coerceIn(0f, 100f)
        val lunarAgeDays = (elongation / 360.0) * SYNODIC_MONTH_DAYS
        val (moonPhaseName, moonPhaseEmoji) = when {
            elongation < 11.25 || elongation >= 348.75 -> "New Moon" to "🌑"
            elongation < 78.75 -> "Waxing Crescent" to "🌒"
            elongation < 101.25 -> "First Quarter" to "🌓"
            elongation < 168.75 -> "Waxing Gibbous" to "🌔"
            elongation < 191.25 -> "Full Moon" to "🌕"
            elongation < 258.75 -> "Waning Gibbous" to "🌖"
            elongation < 281.25 -> "Last Quarter" to "🌗"
            else -> "Waning Crescent" to "🌘"
        }

        // Vara (Vedic weekday)
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val (varaName, varaLord) = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Ravivara (Sunday)" to "Sun"
            Calendar.MONDAY -> "Somavara (Monday)" to "Moon"
            Calendar.TUESDAY -> "Mangalavara (Tuesday)" to "Mars"
            Calendar.WEDNESDAY -> "Budhavara (Wednesday)" to "Mercury"
            Calendar.THURSDAY -> "Guruvara (Thursday)" to "Jupiter"
            Calendar.FRIDAY -> "Shukravara (Friday)" to "Venus"
            else -> "Shanivara (Saturday)" to "Saturn"
        }

        // Sun Rashi & Nakshatra
        val sunRashiIndex = floor(sunSiderealLon / 30.0).toInt().coerceIn(0, 11)
        val sunNakshatraIndex = floor(sunSiderealLon / Nakshatra.SPAN_DEGREES).toInt().coerceIn(0, 26)
        val degInSunNak = sunSiderealLon - (sunNakshatraIndex * Nakshatra.SPAN_DEGREES)
        val sunPada = (floor(degInSunNak / Nakshatra.PADA_SPAN_DEGREES).toInt() + 1).coerceIn(1, 4)

        return PanchangSnapshot(
            tithiNumber = tithiNumber,
            tithiName = tithiName,
            paksha = paksha,
            tithiProgressPercent = tithiProgressPercent,
            yogaNumber = yogaIndex + 1,
            yogaName = yogaName,
            yogaQuality = yogaQuality,
            yogaProgressPercent = yogaProgressPercent,
            karanaName = karanaName,
            karanaType = karanaType,
            varaName = varaName,
            varaLord = varaLord,
            moonPhaseName = moonPhaseName,
            moonPhaseEmoji = moonPhaseEmoji,
            moonIlluminationPercent = illumination,
            lunarAgeDays = lunarAgeDays,
            elongationDegrees = elongation,
            sunSiderealLongitude = sunSiderealLon,
            sunRashiName = RASHI_NAMES_EN[sunRashiIndex],
            sunRashiNameSa = RASHI_NAMES_SA[sunRashiIndex],
            sunNakshatra = Nakshatra.getByIndex(sunNakshatraIndex),
            sunPada = sunPada
        )
    }

    private fun buildUpcomingSchedule(
        firstStartMillis: Long,
        firstNakshatraIndex: Int,
        count: Int
    ): List<UpcomingTransition> {
        val result = ArrayList<UpcomingTransition>(count)
        var cursorMillis = firstStartMillis
        var cursorIndex = firstNakshatraIndex

        for (i in 0 until count) {
            val nakshatra = Nakshatra.getByIndex(cursorIndex)
            val currentLon = getSiderealLongitude(cursorMillis)
            val endMillis = findForwardCrossing(cursorMillis, currentLon, Nakshatra.SPAN_DEGREES)
            result.add(
                UpcomingTransition(
                    nakshatra = nakshatra,
                    startEpochMillis = cursorMillis,
                    endEpochMillis = endMillis
                )
            )
            cursorMillis = endMillis
            cursorIndex = (cursorIndex + 1) % 27
        }
        return result
    }

    /**
     * Finds the future epoch millisecond when the Moon advances by [degreesForward]
     * from [startSiderealLon] using iterative binary search on the Meeus curve.
     */
    fun findForwardCrossing(
        startEpochMillis: Long,
        startSiderealLon: Double,
        degreesForward: Double
    ): Long {
        if (degreesForward <= 0.0) return startEpochMillis
        val estimatedHours = degreesForward / AVERAGE_MOON_SPEED_DEG_PER_HOUR
        val windowMarginMs = (4.5 * 3_600_000.0).toLong()

        var tLow = startEpochMillis + (estimatedHours * 3_600_000.0).toLong() - windowMarginMs
        if (tLow < startEpochMillis) tLow = startEpochMillis
        var tHigh = startEpochMillis + (estimatedHours * 3_600_000.0).toLong() + windowMarginMs

        for (i in 0 until 35) {
            val tMid = (tLow + tHigh) / 2
            val midLon = getSiderealLongitude(tMid)

            var forwardTravel = midLon - startSiderealLon
            if (forwardTravel < 0.0) forwardTravel += 360.0
            if (forwardTravel > 180.0 && degreesForward < 45.0) {
                forwardTravel -= 360.0
            }

            if (forwardTravel < degreesForward) {
                tLow = tMid
            } else {
                tHigh = tMid
            }

            if ((tHigh - tLow) < 5_000L) {
                return (tLow + tHigh) / 2
            }
        }
        return (tLow + tHigh) / 2
    }

    /**
     * Finds the past epoch millisecond when the Moon entered the current Nakshatra
     * ([degreesElapsed] behind [nowSiderealLon]).
     */
    fun findPreviousCrossing(
        nowEpochMillis: Long,
        nowSiderealLon: Double,
        degreesElapsed: Double
    ): Long {
        if (degreesElapsed <= 0.0) return nowEpochMillis
        val estimatedHours = degreesElapsed / AVERAGE_MOON_SPEED_DEG_PER_HOUR
        val windowMarginMs = (4.5 * 3_600_000.0).toLong()

        var tLow = nowEpochMillis - (estimatedHours * 3_600_000.0).toLong() - windowMarginMs
        var tHigh = nowEpochMillis - (estimatedHours * 3_600_000.0).toLong() + windowMarginMs
        if (tHigh > nowEpochMillis) tHigh = nowEpochMillis

        for (i in 0 until 35) {
            val tMid = (tLow + tHigh) / 2
            val midLon = getSiderealLongitude(tMid)

            var backwardTravel = nowSiderealLon - midLon
            if (backwardTravel < 0.0) backwardTravel += 360.0
            if (backwardTravel > 180.0 && degreesElapsed < 45.0) {
                backwardTravel -= 360.0
            }

            if (backwardTravel > degreesElapsed) {
                tLow = tMid
            } else {
                tHigh = tMid
            }

            if ((tHigh - tLow) < 5_000L) {
                return (tLow + tHigh) / 2
            }
        }
        return (tLow + tHigh) / 2
    }
}
