package com.nakshatra.watch.data

import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

enum class NavamsaElement(val english: String, val sanskrit: String) {
    FIRE("Fire", "Agni"),
    EARTH("Earth", "Prithvi"),
    AIR("Air", "Vayu"),
    WATER("Water", "Jala")
}

enum class Purushartha(
    val title: String,
    val devanagari: String,
    val description: String
) {
    DHARMA(
        title = "Dharma",
        devanagari = "धर्म",
        description = "Purpose, duty, ethics, and aligned initiation."
    ),
    ARTHA(
        title = "Artha",
        devanagari = "अर्थ",
        description = "Resources, craft, discipline, and material stewardship."
    ),
    KAMA(
        title = "Kama",
        devanagari = "काम",
        description = "Desire, creative expression, curiosity, and connection."
    ),
    MOKSHA(
        title = "Moksha",
        devanagari = "मोक्ष",
        description = "Wisdom, reflection, healing, completion, and release."
    );

    companion object {
        fun forPada(pada: Int): Purushartha = when (((pada - 1) % 4 + 4) % 4) {
            0 -> DHARMA
            1 -> ARTHA
            2 -> KAMA
            else -> MOKSHA
        }
    }
}

data class ZodiacSignInfo(
    val index: Int,          // 0 = Aries .. 11 = Pisces
    val nameEn: String,
    val nameSa: String,
    val devanagari: String,
    val lord: String,
    val element: NavamsaElement,
    val modality: String     // Movable, Fixed, Dual
) {
    val label: String get() = "$nameSa ($devanagari)"

    companion object {
        val ALL_12: List<ZodiacSignInfo> = listOf(
            ZodiacSignInfo(0, "Aries", "Mesha", "मेष", "Mars", NavamsaElement.FIRE, "Movable"),
            ZodiacSignInfo(1, "Taurus", "Vrishabha", "वृषभ", "Venus", NavamsaElement.EARTH, "Fixed"),
            ZodiacSignInfo(2, "Gemini", "Mithuna", "मिथुन", "Mercury", NavamsaElement.AIR, "Dual"),
            ZodiacSignInfo(3, "Cancer", "Karka", "कर्क", "Moon", NavamsaElement.WATER, "Movable"),
            ZodiacSignInfo(4, "Leo", "Simha", "सिंह", "Sun", NavamsaElement.FIRE, "Fixed"),
            ZodiacSignInfo(5, "Virgo", "Kanya", "कन्या", "Mercury", NavamsaElement.EARTH, "Dual"),
            ZodiacSignInfo(6, "Libra", "Tula", "तुला", "Venus", NavamsaElement.AIR, "Movable"),
            ZodiacSignInfo(7, "Scorpio", "Vrishchika", "वृश्चिक", "Mars", NavamsaElement.WATER, "Fixed"),
            ZodiacSignInfo(8, "Sagittarius", "Dhanu", "धनु", "Jupiter", NavamsaElement.FIRE, "Dual"),
            ZodiacSignInfo(9, "Capricorn", "Makara", "मकर", "Saturn", NavamsaElement.EARTH, "Movable"),
            ZodiacSignInfo(10, "Aquarius", "Kumbha", "कुम्भ", "Saturn", NavamsaElement.AIR, "Fixed"),
            ZodiacSignInfo(11, "Pisces", "Meena", "मीन", "Jupiter", NavamsaElement.WATER, "Dual")
        )
    }
}

data class PadaTextEntry(
    val nakshatraId: Int,    // 1..27
    val pada: Int,           // 1..4
    val archetype: String,   // Short thematic title
    val summary: String,     // Research-grounded classical explanation
    val focus: String        // 3 concise keywords separated by " · "
)

/**
 * Complete classically derived + curated knowledge bundle for one of the 108 Nakshatra Padas.
 */
data class PadaDetail(
    val nakshatra: Nakshatra,
    val pada: Int,
    val globalPadaNumber: Int,       // 1..108
    val startDegree: Double,
    val endDegree: Double,
    val syllable: String,
    val d1Sign: ZodiacSignInfo,
    val navamsaSign: ZodiacSignInfo,
    val navamsaInSign: Int,          // 1..9
    val purushartha: Purushartha,
    val isPushkaraNavamsa: Boolean,
    val isVargottama: Boolean,
    val isGandanta: Boolean,
    val archetype: String,
    val summary: String,
    val focus: String
) {
    val siderealSpanFormatted: String
        get() = "${formatDegMin(startDegree)} – ${formatDegMin(endDegree)}"

    val rashiSpanFormatted: String
        get() {
            val localStart = startDegree - d1Sign.index * 30.0
            val localEnd = endDegree - d1Sign.index * 30.0
            return "${d1Sign.nameEn} ${formatDegMin(localStart)} – ${formatDegMin(localEnd)}"
        }

    private fun formatDegMin(deg: Double): String {
        val totalMinutes = (deg * 60.0).roundToInt()
        val d = totalMinutes / 60
        val m = totalMinutes % 60
        return String.format(Locale.US, "%d°%02d'", d, m)
    }
}

object PadaKnowledge {

    private const val PADA_SPAN = Nakshatra.PADA_SPAN_DEGREES // 3.3333333333333335

    // Exact 6 Gandanta padas at the 3 Water <-> Fire zodiac junctions
    private val GANDANTA_GLOBAL_INDICES = setOf(
        107, 0,   // Revati P4 <-> Ashwini P1 (Pisces <-> Aries)
        35, 36,   // Ashlesha P4 <-> Magha P1 (Cancer <-> Leo)
        71, 72    // Jyeshtha P4 <-> Mula P1 (Scorpio <-> Sagittarius)
    )

    // Classical 24 Pushkara Navamsas by D1 element (1-based navamsa slot within the 30° sign)
    fun isPushkaraNavamsa(d1Element: NavamsaElement, navamsaInSign: Int): Boolean = when (d1Element) {
        NavamsaElement.FIRE -> navamsaInSign == 7 || navamsaInSign == 9
        NavamsaElement.EARTH -> navamsaInSign == 3 || navamsaInSign == 5
        NavamsaElement.AIR -> navamsaInSign == 6 || navamsaInSign == 8
        NavamsaElement.WATER -> navamsaInSign == 1 || navamsaInSign == 3
    }

    fun getPadaDetail(nakshatra: Nakshatra, pada: Int): PadaDetail {
        val safePada = pada.coerceIn(1, 4)
        val globalIndex = nakshatra.index * 4 + (safePada - 1) // 0..107
        val startDeg = globalIndex * PADA_SPAN
        val endDeg = (globalIndex + 1) * PADA_SPAN

        val d1SignIndex = floor((startDeg + 1e-6) / 30.0).toInt().coerceIn(0, 11)
        val d1Sign = ZodiacSignInfo.ALL_12[d1SignIndex]
        val navamsaInSign = (globalIndex % 9) + 1 // 1..9
        val navamsaSign = ZodiacSignInfo.ALL_12[globalIndex % 12]
        val purushartha = Purushartha.forPada(safePada)
        val isPushkara = isPushkaraNavamsa(d1Sign.element, navamsaInSign)
        val isVargottama = d1Sign.index == navamsaSign.index
        val isGandanta = globalIndex in GANDANTA_GLOBAL_INDICES

        val entry = PadaCatalogData.entryFor(nakshatra.id, safePada)

        return PadaDetail(
            nakshatra = nakshatra,
            pada = safePada,
            globalPadaNumber = globalIndex + 1,
            startDegree = startDeg,
            endDegree = endDeg,
            syllable = nakshatra.syllableForPada(safePada),
            d1Sign = d1Sign,
            navamsaSign = navamsaSign,
            navamsaInSign = navamsaInSign,
            purushartha = purushartha,
            isPushkaraNavamsa = isPushkara,
            isVargottama = isVargottama,
            isGandanta = isGandanta,
            archetype = entry.archetype,
            summary = entry.summary,
            focus = entry.focus
        )
    }

    fun allPadasFor(nakshatra: Nakshatra): List<PadaDetail> =
        (1..4).map { getPadaDetail(nakshatra, it) }

    fun all108Padas(): List<PadaDetail> =
        Nakshatra.ALL_27.flatMap { allPadasFor(it) }
}
