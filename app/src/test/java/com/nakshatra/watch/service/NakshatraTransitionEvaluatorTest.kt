package com.nakshatra.watch.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NakshatraTransitionEvaluatorTest {

    @Test
    fun initialUnseededStateDoesNotFireNotifications() {
        val decision = NakshatraTransitionEvaluator.evaluate(
            previousNakshatraIndex = -1,
            previousPada = -1,
            previousHoraKey = null,
            currentNakshatraIndex = 6,
            currentPada = 4,
            currentHoraKey = "100_14",
            isNakshatraAlertEnabled = true,
            isPadaAlertEnabled = true,
            isHoraAlertEnabled = true
        )

        assertFalse(decision.shouldNotifyNakshatra)
        assertFalse(decision.shouldNotifyPada)
        assertFalse(decision.shouldNotifyHora)
        assertEquals(6, decision.nextStoredNakshatraIndex)
        assertEquals(4, decision.nextStoredPada)
        assertEquals("100_14", decision.nextStoredHoraKey)
    }

    @Test
    fun nakshatraWraparoundRevatiToAshwiniFiresNakshatraOnly() {
        val decision = NakshatraTransitionEvaluator.evaluate(
            previousNakshatraIndex = 26, // Revati
            previousPada = 4,
            previousHoraKey = "100_14",
            currentNakshatraIndex = 0, // Ashwini
            currentPada = 1,
            currentHoraKey = "100_14",
            isNakshatraAlertEnabled = true,
            isPadaAlertEnabled = true,
            isHoraAlertEnabled = true
        )

        assertTrue(decision.shouldNotifyNakshatra)
        assertFalse(decision.shouldNotifyPada)
        assertFalse(decision.shouldNotifyHora)
        assertEquals(0, decision.nextStoredNakshatraIndex)
        assertEquals(1, decision.nextStoredPada)
    }

    @Test
    fun padaChangeWithinSameNakshatraFiresPadaOnly() {
        val decision = NakshatraTransitionEvaluator.evaluate(
            previousNakshatraIndex = 6,
            previousPada = 2,
            previousHoraKey = "100_14",
            currentNakshatraIndex = 6,
            currentPada = 3,
            currentHoraKey = "100_14",
            isNakshatraAlertEnabled = true,
            isPadaAlertEnabled = true,
            isHoraAlertEnabled = true
        )

        assertFalse(decision.shouldNotifyNakshatra)
        assertTrue(decision.shouldNotifyPada)
        assertFalse(decision.shouldNotifyHora)
    }

    @Test
    fun duplicateEvaluationSuppressesAllAlerts() {
        val decision = NakshatraTransitionEvaluator.evaluate(
            previousNakshatraIndex = 6,
            previousPada = 3,
            previousHoraKey = "100_14",
            currentNakshatraIndex = 6,
            currentPada = 3,
            currentHoraKey = "100_14",
            isNakshatraAlertEnabled = true,
            isPadaAlertEnabled = true,
            isHoraAlertEnabled = true
        )

        assertFalse(decision.shouldNotifyNakshatra)
        assertFalse(decision.shouldNotifyPada)
        assertFalse(decision.shouldNotifyHora)
    }

    @Test
    fun disabledTogglesSuppressAlertsWhileUpdatingState() {
        val decision = NakshatraTransitionEvaluator.evaluate(
            previousNakshatraIndex = 6,
            previousPada = 4,
            previousHoraKey = "100_14",
            currentNakshatraIndex = 7,
            currentPada = 1,
            currentHoraKey = "100_15",
            isNakshatraAlertEnabled = false,
            isPadaAlertEnabled = false,
            isHoraAlertEnabled = false
        )

        assertFalse(decision.shouldNotifyNakshatra)
        assertFalse(decision.shouldNotifyPada)
        assertFalse(decision.shouldNotifyHora)
        assertEquals(7, decision.nextStoredNakshatraIndex)
        assertEquals(1, decision.nextStoredPada)
        assertEquals("100_15", decision.nextStoredHoraKey)
    }

    @Test
    fun horaShiftFiresIndependentlyOfNakshatraAndPada() {
        val decision = NakshatraTransitionEvaluator.evaluate(
            previousNakshatraIndex = 6,
            previousPada = 4,
            previousHoraKey = "100_14",
            currentNakshatraIndex = 6,
            currentPada = 4,
            currentHoraKey = "100_15",
            isNakshatraAlertEnabled = true,
            isPadaAlertEnabled = true,
            isHoraAlertEnabled = true
        )

        assertFalse(decision.shouldNotifyNakshatra)
        assertFalse(decision.shouldNotifyPada)
        assertTrue(decision.shouldNotifyHora)
    }
}
