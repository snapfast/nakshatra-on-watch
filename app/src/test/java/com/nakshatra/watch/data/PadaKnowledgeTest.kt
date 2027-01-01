package com.nakshatra.watch.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PadaKnowledgeTest {

    @Test
    fun all108PadasExistWithCompleteEnrichedTextAndContinuousArcs() {
        val all = PadaKnowledge.all108Padas()
        assertEquals(108, all.size)
        assertEquals((1..108).toList(), all.map { it.globalPadaNumber })

        // Verify continuous 0°..360° coverage with zero gaps
        assertEquals(0.0, all.first().startDegree, 1e-6)
        assertEquals(360.0, all.last().endDegree, 1e-6)
        for (i in 0 until all.lastIndex) {
            assertEquals(all[i].endDegree, all[i + 1].startDegree, 1e-6)
        }

        // Verify every single entry has rich non-empty copy
        val uniqueSummaries = all.map { it.summary }.toSet()
        assertEquals("Every pada must have its own distinct summary", 108, uniqueSummaries.size)
        all.forEach { detail ->
            assertTrue("Blank archetype for ${detail.globalPadaNumber}", detail.archetype.isNotBlank())
            assertTrue("Short summary for ${detail.globalPadaNumber}", detail.summary.length >= 60)
            assertTrue("Blank focus for ${detail.globalPadaNumber}", detail.focus.isNotBlank())
            assertTrue("Blank syllable for ${detail.globalPadaNumber}", detail.syllable.isNotBlank())
        }
    }

    @Test
    fun classicalPushkaraVargottamaAndGandantaCountsAreExact() {
        val all = PadaKnowledge.all108Padas()

        val pushkara = all.filter { it.isPushkaraNavamsa }
        assertEquals(24, pushkara.size)

        val vargottama = all.filter { it.isVargottama }
        assertEquals(12, vargottama.size)

        // Exact 3 intersections: Rohini P2 (Taurus), Punarvasu P4 (Cancer), Uttara Ashadha P1 (Sagittarius)
        val both = all.filter { it.isPushkaraNavamsa && it.isVargottama }
        assertEquals(
            setOf("Rohini P2", "Punarvasu P4", "Uttara Ashadha P1"),
            both.map { "${it.nakshatra.nameEn} P${it.pada}" }.toSet()
        )

        // Exact 6 Gandanta padas at the 3 Water <-> Fire junctions
        val gandanta = all.filter { it.isGandanta }
        assertEquals(
            setOf("Ashwini P1", "Ashlesha P4", "Magha P1", "Jyeshtha P4", "Mula P1", "Revati P4"),
            gandanta.map { "${it.nakshatra.nameEn} P${it.pada}" }.toSet()
        )
    }

    @Test
    fun knownPadaMappingsMatchClassicalNavamsaAndPurushartha() {
        val swati = Nakshatra.ALL_27[14] // #15 Swati (Libra 6°40'–20°00')
        val swatiP1 = PadaKnowledge.getPadaDetail(swati, 1)
        assertEquals(57, swatiP1.globalPadaNumber)
        assertEquals("Libra", swatiP1.d1Sign.nameEn)
        assertEquals("Sagittarius", swatiP1.navamsaSign.nameEn)
        assertEquals("Jupiter", swatiP1.navamsaSign.lord)
        assertEquals(Purushartha.DHARMA, swatiP1.purushartha)

        val swatiP4 = PadaKnowledge.getPadaDetail(swati, 4)
        assertEquals("Pisces", swatiP4.navamsaSign.nameEn)
        assertTrue(swatiP4.isPushkaraNavamsa)
        assertEquals(Purushartha.MOKSHA, swatiP4.purushartha)
    }
}
