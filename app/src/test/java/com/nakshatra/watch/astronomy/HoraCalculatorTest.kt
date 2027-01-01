package com.nakshatra.watch.astronomy

import com.nakshatra.watch.data.HoraLocation
import com.nakshatra.watch.data.HoraPlanet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

class HoraCalculatorTest {

    private val ist = TimeZone.getTimeZone("Asia/Kolkata")
    private val ny = TimeZone.getTimeZone("America/New_York")

    private fun epochFor(year: Int, monthZeroBased: Int, day: Int, hour: Int, min: Int, tz: TimeZone): Long {
        return Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, day, hour, min, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun newDelhiWinterSunriseSunsetWithinExpectedWindow() {
        val anchor = epochFor(2026, Calendar.DECEMBER, 25, 12, 0, ist)
        val events = HoraCalculator.calculateSunriseSunset(
            dateAnchorMillis = anchor,
            latitude = HoraLocation.DEFAULT_CITY.latitude,
            longitude = HoraLocation.DEFAULT_CITY.longitude,
            timeZone = ist
        )
        assertNotNull("Expected valid sunrise/sunset for New Delhi", events)
        val (rise, set) = events!!

        val riseCal = Calendar.getInstance(ist).apply { timeInMillis = rise }
        val setCal = Calendar.getInstance(ist).apply { timeInMillis = set }

        val riseMins = riseCal.get(Calendar.HOUR_OF_DAY) * 60 + riseCal.get(Calendar.MINUTE)
        val setMins = setCal.get(Calendar.HOUR_OF_DAY) * 60 + setCal.get(Calendar.MINUTE)

        // Expected around 07:11 IST (431 min) and 17:30 IST (1050 min)
        assertTrue("Sunrise minutes=$riseMins out of range", abs(riseMins - 431) <= 5)
        assertTrue("Sunset minutes=$setMins out of range", abs(setMins - 1050) <= 5)
    }

    @Test
    fun scheduleHas24ContiguousChaldeanSlotsFromSunriseToNextSunrise() {
        // Friday Dec 25, 2026 20:33 IST -> Night Hora 3 (Venus)
        val t = epochFor(2026, Calendar.DECEMBER, 25, 20, 33, ist)
        val snapshot = HoraCalculator.calculateHoraSnapshot(t, HoraLocation.DEFAULT_CITY, ist)

        assertEquals(24, snapshot.daySchedule.size)
        assertEquals(12, snapshot.daySchedule.count { it.isDayHora })
        assertEquals(12, snapshot.daySchedule.count { !it.isDayHora })

        // First day hora lord must equal Vedic Vara lord (Friday = Venus)
        assertEquals(HoraPlanet.VENUS, snapshot.vedicVaraLord)
        assertEquals(HoraPlanet.VENUS, snapshot.daySchedule.first().planet)

        // Slots must be strictly contiguous with no gaps
        assertEquals(snapshot.sunriseEpochMillis, snapshot.daySchedule.first().startEpochMillis)
        assertEquals(snapshot.nextSunriseEpochMillis, snapshot.daySchedule.last().endEpochMillis)
        for (i in 0 until snapshot.daySchedule.lastIndex) {
            assertEquals(snapshot.daySchedule[i].endEpochMillis, snapshot.daySchedule[i + 1].startEpochMillis)
        }

        // Verify Chaldean order: Venus -> Mercury -> Moon -> Saturn -> Jupiter -> Mars -> Sun
        assertEquals(HoraPlanet.MERCURY, snapshot.daySchedule[1].planet)
        assertEquals(HoraPlanet.MOON, snapshot.daySchedule[2].planet)

        // At 20:33 IST on Dec 25, 2026 it should be Night Hora 3 (Venus)
        assertFalse(snapshot.currentHora.isDayHora)
        assertEquals(3, snapshot.currentHora.periodNumber)
        assertEquals(HoraPlanet.VENUS, snapshot.currentHora.planet)
    }

    @Test
    fun preSunriseTimeBelongsToPreviousVedicWeekday() {
        // Saturday Dec 26, 2026 at 04:00 IST (before ~07:11 sunrise) -> still Friday (Venus)
        val preSunrise = epochFor(2026, Calendar.DECEMBER, 26, 4, 0, ist)
        val snapshot = HoraCalculator.calculateHoraSnapshot(preSunrise, HoraLocation.DEFAULT_CITY, ist)

        assertEquals(HoraPlanet.VENUS, snapshot.vedicVaraLord)
        assertTrue(snapshot.vedicVaraName.contains("Shukravara"))
        assertFalse(snapshot.currentHora.isDayHora)
    }

    @Test
    fun nonIstTimeZoneAndDstDayProduceValid24Slots() {
        val newYork = HoraLocation("New York, US", 40.7128, -74.0060)
        // Spring-forward DST Sunday in US Eastern (March 8, 2026)
        val dstDay = epochFor(2026, Calendar.MARCH, 8, 12, 0, ny)
        val snapshot = HoraCalculator.calculateHoraSnapshot(dstDay, newYork, ny)

        assertEquals(24, snapshot.daySchedule.size)
        assertEquals(HoraPlanet.SUN, snapshot.vedicVaraLord)
        assertTrue(snapshot.sunsetEpochMillis > snapshot.sunriseEpochMillis)
        assertTrue(snapshot.progressPercent in 0f..100f)
    }

    @Test
    fun polarWinterLatitudeFallsBackGracefullyWithoutCrashing() {
        val svalbard = HoraLocation("Longyearbyen, NO", 78.2232, 15.6267)
        val dec21 = epochFor(2026, Calendar.DECEMBER, 21, 12, 0, TimeZone.getTimeZone("UTC"))
        val snapshot = HoraCalculator.calculateHoraSnapshot(dec21, svalbard, TimeZone.getTimeZone("UTC"))

        assertEquals(24, snapshot.daySchedule.size)
        assertTrue(snapshot.progressPercent in 0f..100f)
        assertTrue(snapshot.nextSunriseEpochMillis > snapshot.sunriseEpochMillis)
    }
}
