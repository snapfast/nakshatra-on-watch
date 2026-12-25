package com.nakshatra.watch.astronomy

import com.nakshatra.watch.data.HoraLocation
import com.nakshatra.watch.data.HoraPlanet
import com.nakshatra.watch.data.Nakshatra
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AstronomicalCalculationTest {

    @Test
    fun testAll27NakshatrasCompleteness() {
        assertEquals("There must be exactly 27 Nakshatras", 27, Nakshatra.ALL_27.size)

        Nakshatra.ALL_27.forEachIndexed { idx, nakshatra ->
            assertEquals(idx + 1, nakshatra.id)
            assertEquals(idx, nakshatra.index)
            assertTrue("English name should not be blank", nakshatra.nameEn.isNotBlank())
            assertTrue("Devanagari name should not be blank", nakshatra.nameSa.isNotBlank())
            assertTrue("Ruling planet should not be blank", nakshatra.rulingPlanet.isNotBlank())
            assertTrue("Ruling deity should not be blank", nakshatra.rulingDeity.isNotBlank())
            assertTrue("Symbol should not be blank", nakshatra.symbol.isNotBlank())
            assertEquals("Each Nakshatra must have 4 pada syllables", 4, nakshatra.padaSyllables.size)
            assertTrue("Yoni should not be blank", nakshatra.yoni.isNotBlank())
            assertTrue("Nadi should not be blank", nakshatra.nadi.isNotBlank())
            assertTrue("Muhurta category should not be blank", nakshatra.muhurtaCategory.isNotBlank())
            assertTrue("Guna should not be blank", nakshatra.guna.isNotBlank())
            assertNotNull("Nature must be set", nakshatra.nature)

            // Verify degree span
            val expectedStart = idx * Nakshatra.SPAN_DEGREES
            val expectedEnd = (idx + 1) * Nakshatra.SPAN_DEGREES
            assertEquals(expectedStart, nakshatra.startDegree, 0.001)
            assertEquals(expectedEnd, nakshatra.endDegree, 0.001)
        }
    }

    @Test
    fun testLahiriAyanamsaEpoch2000() {
        val j2000Millis = 946728000000L
        val ayanamsa2000 = Ayanamsa.calculateLahiri(j2000Millis)
        assertEquals(23.857, ayanamsa2000, 0.05)
    }

    @Test
    fun testLahiriAyanamsaCurrentEra() {
        val year2026Millis = 1767225600000L
        val ayanamsa2026 = Ayanamsa.calculateLahiri(year2026Millis)
        assertTrue("Ayanamsa in 2026 should be between 24.15° and 24.30°", ayanamsa2026 in 24.15..24.30)
    }

    @Test
    fun testMoonAndSunLongitudeRange() {
        val now = System.currentTimeMillis()
        val moonTropical = MoonCalculator.calculateTropicalLongitude(now)
        assertTrue("Moon tropical longitude must be in [0, 360)", moonTropical in 0.0..<360.0)

        val moonSidereal = NakshatraCalculator.getSiderealLongitude(now)
        assertTrue("Moon sidereal longitude must be in [0, 360)", moonSidereal in 0.0..<360.0)

        val sunTropical = SunCalculator.calculateTropicalLongitude(now)
        assertTrue("Sun tropical longitude must be in [0, 360)", sunTropical in 0.0..<360.0)
    }

    @Test
    fun testNakshatraInfoAndPanchangCalculation() {
        val now = System.currentTimeMillis()
        val info = NakshatraCalculator.calculateCurrentInfo(now)

        assertNotNull(info.currentNakshatra)
        assertNotNull(info.nextNakshatra)
        assertTrue("Current Pada must be 1, 2, 3, or 4", info.currentPada in 1..4)
        assertTrue("Progress percent should be in [0, 100]", info.progressPercent in 0f..100f)
        assertTrue("Pada progress percent should be in [0, 100]", info.padaProgressPercent in 0f..100f)
        assertTrue("Entry time must be at or before now", info.enteredAtEpochMillis <= now)
        assertTrue("Transition must be in the future", info.nextTransitionEpochMillis >= now)
        assertTrue("Next Pada transition must be <= next Nakshatra transition", info.nextPadaEpochMillis <= info.nextTransitionEpochMillis + 10_000L)
        assertTrue("Moon speed must be realistic (11 to 16 deg/day)", info.moonSpeedDegPerDay in 11.0..16.0)
        assertTrue("DMS formatting should contain °", info.siderealLongitudeDms.contains("°"))
        assertTrue("Pada syllable should not be blank", info.currentPadaSyllable.isNotBlank())

        // Verify Panchang values
        assertTrue("Tithi number must be 1..30", info.panchang.tithiNumber in 1..30)
        assertTrue("Yoga number must be 1..27", info.panchang.yogaNumber in 1..27)
        assertTrue("Moon illumination must be in 0..100", info.panchang.moonIlluminationPercent in 0f..100f)
        assertTrue("Lunar age must be in 0..30", info.panchang.lunarAgeDays in 0.0..30.0)
        assertTrue("Karana name should not be blank", info.panchang.karanaName.isNotBlank())

        // Verify upcoming schedule has 5 sequential entries
        assertEquals(5, info.upcomingTransitions.size)
        info.upcomingTransitions.forEachIndexed { idx, transition ->
            assertEquals((info.currentNakshatra.index + idx + 1) % 27, transition.nakshatra.index)
            assertTrue("Transition end must be after start", transition.endEpochMillis > transition.startEpochMillis)
        }

        // Verify Hora snapshot
        assertEquals(24, info.hora.daySchedule.size)
        assertTrue("Current Hora index must be 1..24", info.hora.currentHora.indexInDay in 1..24)
        assertTrue("Hora progress must be in 0..100", info.hora.progressPercent in 0f..100f)
        assertTrue("Sunset must be after Sunrise", info.hora.sunsetEpochMillis > info.hora.sunriseEpochMillis)
        assertTrue("Next Sunrise must be after Sunset", info.hora.nextSunriseEpochMillis > info.hora.sunsetEpochMillis)
    }

    @Test
    fun testSunriseSunsetNewDelhiAnd24HoraSchedule() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(ist).apply {
            set(2026, Calendar.DECEMBER, 25, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val pair = HoraCalculator.calculateSunriseSunset(
            dateAnchorMillis = cal.timeInMillis,
            latitude = HoraLocation.DEFAULT_CITY.latitude,
            longitude = HoraLocation.DEFAULT_CITY.longitude,
            timeZone = ist
        )
        assertNotNull("Sunrise/Sunset must resolve for New Delhi", pair)
        val (sunrise, sunset) = pair!!

        val riseCal = Calendar.getInstance(ist).apply { timeInMillis = sunrise }
        val setCal = Calendar.getInstance(ist).apply { timeInMillis = sunset }
        val riseMinutes = riseCal.get(Calendar.HOUR_OF_DAY) * 60 + riseCal.get(Calendar.MINUTE)
        val setMinutes = setCal.get(Calendar.HOUR_OF_DAY) * 60 + setCal.get(Calendar.MINUTE)

        // New Delhi late-Dec sunrise ~7:11 AM (431m), sunset ~5:31 PM (1051m)
        assertTrue("Sunrise should be between 6:50 AM and 7:30 AM IST, got $riseMinutes m", riseMinutes in 410..450)
        assertTrue("Sunset should be between 5:15 PM and 5:55 PM IST, got $setMinutes m", setMinutes in 1035..1075)

        // Dec 25, 2026 12:00 PM IST is Friday (Shukravara -> Venus)
        val snapshot = HoraCalculator.calculateHoraSnapshot(cal.timeInMillis, HoraLocation.DEFAULT_CITY, ist)
        assertEquals("New Delhi, IN", HoraCalculator.defaultLocationForTimeZone(ist).name)
        assertEquals(HoraPlanet.VENUS, snapshot.vedicVaraLord)
        assertEquals(HoraPlanet.VENUS, snapshot.daySchedule.first().planet)
        assertEquals(24, snapshot.daySchedule.size)
        // 24th Hora of Friday = Mercury -> next day Hora 1 = Saturn (Saturday!)
        val dayOffset = HoraPlanet.CHALDEAN_ORDER.indexOf(snapshot.vedicVaraLord)
        assertEquals(HoraPlanet.SATURN, HoraPlanet.CHALDEAN_ORDER[(dayOffset + 24) % 7])
    }

    @Test
    fun testPadaBoundaries() {
        val padaSpan = Nakshatra.PADA_SPAN_DEGREES

        assertEquals(1, (1.0 / padaSpan).toInt() + 1)
        assertEquals(2, (4.0 / padaSpan).toInt() + 1)
        assertEquals(3, (7.5 / padaSpan).toInt() + 1)
        assertEquals(4, (11.0 / padaSpan).toInt() + 1)
    }
}
