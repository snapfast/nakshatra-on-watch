package com.nakshatra.watch.data

import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Vedic Gana (Temperament/Nature) of Nakshatra
 */
enum class GanaNature(val englishName: String, val devanagari: String) {
    DEVA("Deva (Divine)", "देव"),
    MANUSHYA("Manushya (Human)", "मनुष्य"),
    RAKSHASA("Rakshasa (Fierce)", "राक्षस")
}

/**
 * Complete metadata for one of the 27 Vedic Nakshatras
 */
data class Nakshatra(
    val id: Int,                        // 1 to 27
    val index: Int,                     // 0 to 26
    val nameEn: String,                 // English name
    val nameSa: String,                 // Devanagari script Unicode
    val rulingPlanet: String,           // Ruling Graha (English)
    val rulingPlanetSa: String,         // Ruling Graha (Sanskrit)
    val rulingDeity: String,            // Presiding Deity
    val symbol: String,                 // Astronomical & Esoteric Symbol
    val nature: GanaNature,             // Deva, Manushya, or Rakshasa
    val startDegree: Double,            // Start sidereal longitude (0° to 360°)
    val endDegree: Double,              // End sidereal longitude
    val primaryRashi: String,           // Primary Zodiac constellation
    val padaSyllables: List<String>,    // 4 Pada Aksharas (naming syllables)
    val yoni: String,                   // Animal instinct symbol (Ashta Koota)
    val nadi: String,                   // Ayurvedic pulse (Adi/Madhya/Antya)
    val muhurtaCategory: String,        // Functional quality (Dhruva/Chara/Kshipra/etc.)
    val guna: String                    // Sattva, Rajas, or Tamas
) {
    val spanDegrees: Double get() = endDegree - startDegree

    val formattedSpan: String
        get() = "${formatDegMin(startDegree)} – ${formatDegMin(endDegree)}"

    fun syllableForPada(pada: Int): String =
        padaSyllables.getOrElse((pada - 1).coerceIn(0, 3)) { "" }

    companion object {
        const val SPAN_DEGREES: Double = 360.0 / 27.0 // 13° 20' = 13.333333333333334
        const val PADA_SPAN_DEGREES: Double = SPAN_DEGREES / 4.0 // 3° 20' = 3.3333333333333335

        private fun formatDegMin(deg: Double): String {
            val totalMinutes = (deg * 60.0).roundToInt()
            val d = totalMinutes / 60
            val m = totalMinutes % 60
            return String.format(java.util.Locale.US, "%d°%02d'", d, m)
        }

        val ALL_27: List<Nakshatra> = listOf(
            Nakshatra(
                id = 1,
                index = 0,
                nameEn = "Ashwini",
                nameSa = "अश्विनी",
                rulingPlanet = "Ketu",
                rulingPlanetSa = "केतु",
                rulingDeity = "Ashwini Kumaras (Physicians of Gods)",
                symbol = "Horse's Head",
                nature = GanaNature.DEVA,
                startDegree = 0.0,
                endDegree = 13.333333333333334,
                primaryRashi = "Mesha (Aries)",
                padaSyllables = listOf("Chu (चु)", "Che (चे)", "Cho (चो)", "La (ला)"),
                yoni = "Horse (Ashwa)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Kshipra (Swift)",
                guna = "Sattva"
            ),
            Nakshatra(
                id = 2,
                index = 1,
                nameEn = "Bharani",
                nameSa = "भरणी",
                rulingPlanet = "Venus",
                rulingPlanetSa = "शुक्र (Shukra)",
                rulingDeity = "Yama (Lord of Dharma & Justice)",
                symbol = "Yoni / Celestial Triangle",
                nature = GanaNature.MANUSHYA,
                startDegree = 13.333333333333334,
                endDegree = 26.666666666666668,
                primaryRashi = "Mesha (Aries)",
                padaSyllables = listOf("Li (ली)", "Lu (लू)", "Le (ले)", "Lo (लो)"),
                yoni = "Elephant (Gaja)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Ugra (Fierce)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 3,
                index = 2,
                nameEn = "Krittika",
                nameSa = "कृत्तिका",
                rulingPlanet = "Sun",
                rulingPlanetSa = "सूर्य (Surya)",
                rulingDeity = "Agni (Sacred Fire God)",
                symbol = "Flame / Razor / Axe",
                nature = GanaNature.RAKSHASA,
                startDegree = 26.666666666666668,
                endDegree = 40.0,
                primaryRashi = "Aries / Taurus",
                padaSyllables = listOf("A (अ)", "Ee (ई)", "U (उ)", "Ae (ए)"),
                yoni = "Sheep (Mesha)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Mishra (Mixed)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 4,
                index = 3,
                nameEn = "Rohini",
                nameSa = "रोहिणी",
                rulingPlanet = "Moon",
                rulingPlanetSa = "चन्द्र (Chandra)",
                rulingDeity = "Brahma / Prajapati (Creator)",
                symbol = "Chariot / Temple / Cart",
                nature = GanaNature.MANUSHYA,
                startDegree = 40.0,
                endDegree = 53.333333333333336,
                primaryRashi = "Vrishabha (Taurus)",
                padaSyllables = listOf("O (ओ)", "Va (वा)", "Vi (वी)", "Vu (वु)"),
                yoni = "Serpent (Sarpa)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Dhruva (Fixed)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 5,
                index = 4,
                nameEn = "Mrigashira",
                nameSa = "मृगशिरा",
                rulingPlanet = "Mars",
                rulingPlanetSa = "मंगल (Mangala)",
                rulingDeity = "Soma (Divine Nectar / Chandra)",
                symbol = "Deer's Head",
                nature = GanaNature.DEVA,
                startDegree = 53.333333333333336,
                endDegree = 66.66666666666667,
                primaryRashi = "Taurus / Gemini",
                padaSyllables = listOf("Ve (वे)", "Vo (वो)", "Ka (का)", "Ki (की)"),
                yoni = "Serpent (Sarpa)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Mridu (Soft)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 6,
                index = 5,
                nameEn = "Ardra",
                nameSa = "आर्द्रा",
                rulingPlanet = "Rahu",
                rulingPlanetSa = "राहु",
                rulingDeity = "Rudra (Lord of Storms & Transformation)",
                symbol = "Teardrop / Diamond",
                nature = GanaNature.MANUSHYA,
                startDegree = 66.66666666666667,
                endDegree = 80.0,
                primaryRashi = "Mithuna (Gemini)",
                padaSyllables = listOf("Ku (कु)", "Gha (घ)", "Nga (ङ)", "Chha (छ)"),
                yoni = "Dog (Shwaan)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Tikshna (Sharp)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 7,
                index = 6,
                nameEn = "Punarvasu",
                nameSa = "पुनर्वसु",
                rulingPlanet = "Jupiter",
                rulingPlanetSa = "बृहस्पति (Guru)",
                rulingDeity = "Aditi (Cosmic Mother of Gods)",
                symbol = "Bow and Quiver of Arrows",
                nature = GanaNature.DEVA,
                startDegree = 80.0,
                endDegree = 93.33333333333333,
                primaryRashi = "Gemini / Cancer",
                padaSyllables = listOf("Ke (के)", "Ko (को)", "Ha (हा)", "Hi (ही)"),
                yoni = "Cat (Marjar)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Chara (Movable)",
                guna = "Sattva"
            ),
            Nakshatra(
                id = 8,
                index = 7,
                nameEn = "Pushya",
                nameSa = "पुष्य",
                rulingPlanet = "Saturn",
                rulingPlanetSa = "शनि (Shani)",
                rulingDeity = "Brihaspati (Spiritual Guru of Gods)",
                symbol = "Cow's Udder / Blossom / Circle",
                nature = GanaNature.DEVA,
                startDegree = 93.33333333333333,
                endDegree = 106.66666666666667,
                primaryRashi = "Karka (Cancer)",
                padaSyllables = listOf("Hu (हू)", "He (हे)", "Ho (हो)", "Da (डा)"),
                yoni = "Sheep (Mesha)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Kshipra (Swift)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 9,
                index = 8,
                nameEn = "Ashlesha",
                nameSa = "अश्लेषा",
                rulingPlanet = "Mercury",
                rulingPlanetSa = "बुध (Budha)",
                rulingDeity = "Nagas / Sarpas (Cosmic Serpents)",
                symbol = "Coiled Serpent",
                nature = GanaNature.RAKSHASA,
                startDegree = 106.66666666666667,
                endDegree = 120.0,
                primaryRashi = "Karka (Cancer)",
                padaSyllables = listOf("Di (डी)", "Du (डू)", "De (डे)", "Do (डो)"),
                yoni = "Cat (Marjar)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Tikshna (Sharp)",
                guna = "Sattva"
            ),
            Nakshatra(
                id = 10,
                index = 9,
                nameEn = "Magha",
                nameSa = "मघा",
                rulingPlanet = "Ketu",
                rulingPlanetSa = "केतु",
                rulingDeity = "Pitras (Divine Ancestors)",
                symbol = "Royal Throne / Palanquin",
                nature = GanaNature.RAKSHASA,
                startDegree = 120.0,
                endDegree = 133.33333333333334,
                primaryRashi = "Simha (Leo)",
                padaSyllables = listOf("Ma (मा)", "Mi (मी)", "Mu (मू)", "Me (मे)"),
                yoni = "Rat (Mushak)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Ugra (Fierce)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 11,
                index = 10,
                nameEn = "Purva Phalguni",
                nameSa = "पूर्वाफाल्गुनी",
                rulingPlanet = "Venus",
                rulingPlanetSa = "शुक्र (Shukra)",
                rulingDeity = "Bhaga (God of Fortune & Prosperity)",
                symbol = "Front Legs of Bed / Hammock",
                nature = GanaNature.MANUSHYA,
                startDegree = 133.33333333333334,
                endDegree = 146.66666666666666,
                primaryRashi = "Simha (Leo)",
                padaSyllables = listOf("Mo (मो)", "Ta (टा)", "Ti (टी)", "Tu (टू)"),
                yoni = "Rat (Mushak)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Ugra (Fierce)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 12,
                index = 11,
                nameEn = "Uttara Phalguni",
                nameSa = "उत्तराफाल्गुनी",
                rulingPlanet = "Sun",
                rulingPlanetSa = "सूर्य (Surya)",
                rulingDeity = "Aryaman (Lord of Honor & Friendship)",
                symbol = "Back Legs of Bed",
                nature = GanaNature.MANUSHYA,
                startDegree = 146.66666666666666,
                endDegree = 160.0,
                primaryRashi = "Leo / Virgo",
                padaSyllables = listOf("Te (टे)", "To (टो)", "Pa (पा)", "Pi (पी)"),
                yoni = "Cow (Gow)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Dhruva (Fixed)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 13,
                index = 12,
                nameEn = "Hasta",
                nameSa = "हस्त",
                rulingPlanet = "Moon",
                rulingPlanetSa = "चन्द्र (Chandra)",
                rulingDeity = "Savitar (Sun God of Dawn & Awakening)",
                symbol = "Open Hand / Fist",
                nature = GanaNature.DEVA,
                startDegree = 160.0,
                endDegree = 173.33333333333334,
                primaryRashi = "Kanya (Virgo)",
                padaSyllables = listOf("Pu (पू)", "Sha (ष)", "Na (ण)", "Tha (ठ)"),
                yoni = "Buffalo (Mahish)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Kshipra (Swift)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 14,
                index = 13,
                nameEn = "Chitra",
                nameSa = "चित्रा",
                rulingPlanet = "Mars",
                rulingPlanetSa = "मंगल (Mangala)",
                rulingDeity = "Vishvakarma / Tvashtar (Celestial Architect)",
                symbol = "Sparkling Jewel / Pearl",
                nature = GanaNature.RAKSHASA,
                startDegree = 173.33333333333334,
                endDegree = 186.66666666666666,
                primaryRashi = "Virgo / Libra",
                padaSyllables = listOf("Pe (पे)", "Po (पो)", "Ra (रा)", "Ri (री)"),
                yoni = "Tiger (Vyaghra)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Mridu (Soft)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 15,
                index = 14,
                nameEn = "Swati",
                nameSa = "स्वाति",
                rulingPlanet = "Rahu",
                rulingPlanetSa = "राहु",
                rulingDeity = "Vayu (God of Wind & Life Breath)",
                symbol = "Young Coral / Tender Sprout",
                nature = GanaNature.DEVA,
                startDegree = 186.66666666666666,
                endDegree = 200.0,
                primaryRashi = "Tula (Libra)",
                padaSyllables = listOf("Ru (रु)", "Re (रे)", "Ro (रो)", "Ta (ता)"),
                yoni = "Buffalo (Mahish)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Chara (Movable)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 16,
                index = 15,
                nameEn = "Vishakha",
                nameSa = "विशाखा",
                rulingPlanet = "Jupiter",
                rulingPlanetSa = "बृहस्पति (Guru)",
                rulingDeity = "Indra and Agni (Allied Victory)",
                symbol = "Triumphal Arch / Potter's Wheel",
                nature = GanaNature.RAKSHASA,
                startDegree = 200.0,
                endDegree = 213.33333333333334,
                primaryRashi = "Libra / Scorpio",
                padaSyllables = listOf("Ti (ती)", "Tu (तू)", "Te (ते)", "To (तो)"),
                yoni = "Tiger (Vyaghra)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Mishra (Mixed)",
                guna = "Sattva"
            ),
            Nakshatra(
                id = 17,
                index = 16,
                nameEn = "Anuradha",
                nameSa = "अनुराधा",
                rulingPlanet = "Saturn",
                rulingPlanetSa = "शनि (Shani)",
                rulingDeity = "Mitra (Lord of Harmony & Divine Light)",
                symbol = "Lotus Flower / Triumphal Arch",
                nature = GanaNature.DEVA,
                startDegree = 213.33333333333334,
                endDegree = 226.66666666666666,
                primaryRashi = "Vrishchika (Scorpio)",
                padaSyllables = listOf("Na (ना)", "Ni (नी)", "Nu (नू)", "Ne (ने)"),
                yoni = "Deer (Mriga)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Mridu (Soft)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 18,
                index = 17,
                nameEn = "Jyeshtha",
                nameSa = "ज्येष्ठा",
                rulingPlanet = "Mercury",
                rulingPlanetSa = "बुध (Budha)",
                rulingDeity = "Indra (King of the Gods)",
                symbol = "Circular Talisman / Umbrella",
                nature = GanaNature.RAKSHASA,
                startDegree = 226.66666666666666,
                endDegree = 240.0,
                primaryRashi = "Vrishchika (Scorpio)",
                padaSyllables = listOf("No (नो)", "Ya (या)", "Yi (यी)", "Yu (यू)"),
                yoni = "Deer (Mriga)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Tikshna (Sharp)",
                guna = "Sattva"
            ),
            Nakshatra(
                id = 19,
                index = 18,
                nameEn = "Mula",
                nameSa = "मूल",
                rulingPlanet = "Ketu",
                rulingPlanetSa = "केतु",
                rulingDeity = "Nirriti (Goddess of Dissolution)",
                symbol = "Bundle of Tied Roots / Lion's Tail",
                nature = GanaNature.RAKSHASA,
                startDegree = 240.0,
                endDegree = 253.33333333333334,
                primaryRashi = "Dhanu (Sagittarius)",
                padaSyllables = listOf("Ye (ये)", "Yo (यो)", "Bha (भा)", "Bhi (भी)"),
                yoni = "Dog (Shwaan)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Tikshna (Sharp)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 20,
                index = 19,
                nameEn = "Purva Ashadha",
                nameSa = "पूर्वाषाढा",
                rulingPlanet = "Venus",
                rulingPlanetSa = "शुक्र (Shukra)",
                rulingDeity = "Apas (Cosmic Primordial Waters)",
                symbol = "Elephant's Tusk / Winnowing Fan",
                nature = GanaNature.MANUSHYA,
                startDegree = 253.33333333333334,
                endDegree = 266.6666666666667,
                primaryRashi = "Dhanu (Sagittarius)",
                padaSyllables = listOf("Bhu (भू)", "Dha (धा)", "Pha (फा)", "Ddha (ढा)"),
                yoni = "Monkey (Vanar)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Ugra (Fierce)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 21,
                index = 20,
                nameEn = "Uttara Ashadha",
                nameSa = "उत्तराषाढा",
                rulingPlanet = "Sun",
                rulingPlanetSa = "सूर्य (Surya)",
                rulingDeity = "Vishvadevas (Universal Cosmic Gods)",
                symbol = "Small Bed / Elephant Tusk",
                nature = GanaNature.MANUSHYA,
                startDegree = 266.6666666666667,
                endDegree = 280.0,
                primaryRashi = "Sagittarius / Capricorn",
                padaSyllables = listOf("Bhe (भे)", "Bho (भो)", "Ja (जा)", "Ji (जी)"),
                yoni = "Mongoose (Nakul)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Dhruva (Fixed)",
                guna = "Sattva"
            ),
            Nakshatra(
                id = 22,
                index = 21,
                nameEn = "Shravana",
                nameSa = "श्रवण",
                rulingPlanet = "Moon",
                rulingPlanetSa = "चन्द्र (Chandra)",
                rulingDeity = "Vishnu (Preserver of Cosmic Order)",
                symbol = "Ear / Three Sacred Footprints",
                nature = GanaNature.DEVA,
                startDegree = 280.0,
                endDegree = 293.3333333333333,
                primaryRashi = "Makara (Capricorn)",
                padaSyllables = listOf("Khi (खी)", "Khu (खू)", "Khe (खे)", "Kho (खो)"),
                yoni = "Monkey (Vanar)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Chara (Movable)",
                guna = "Rajas"
            ),
            Nakshatra(
                id = 23,
                index = 22,
                nameEn = "Dhanishta",
                nameSa = "धनिष्ठा",
                rulingPlanet = "Mars",
                rulingPlanetSa = "मंगल (Mangala)",
                rulingDeity = "Ashta Vasus (Eight Gods of Elements)",
                symbol = "Damaru (Shiva's Drum) / Flute",
                nature = GanaNature.RAKSHASA,
                startDegree = 293.3333333333333,
                endDegree = 306.6666666666667,
                primaryRashi = "Capricorn / Aquarius",
                padaSyllables = listOf("Ga (गा)", "Gi (गी)", "Gu (गु)", "Ge (गे)"),
                yoni = "Lion (Simha)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Chara (Movable)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 24,
                index = 23,
                nameEn = "Shatabhisha",
                nameSa = "शतभिषा",
                rulingPlanet = "Rahu",
                rulingPlanetSa = "राहु",
                rulingDeity = "Varuna (God of Celestial Waters & Truth)",
                symbol = "Empty Circle / 100 Cosmic Physicians",
                nature = GanaNature.RAKSHASA,
                startDegree = 306.6666666666667,
                endDegree = 320.0,
                primaryRashi = "Kumbha (Aquarius)",
                padaSyllables = listOf("Go (गो)", "Sa (सा)", "Si (सी)", "Su (सू)"),
                yoni = "Horse (Ashwa)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Chara (Movable)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 25,
                index = 24,
                nameEn = "Purva Bhadrapada",
                nameSa = "पूर्वाभाद्रपदा",
                rulingPlanet = "Jupiter",
                rulingPlanetSa = "बृहस्पति (Guru)",
                rulingDeity = "Aja Ekapada (One-Footed Cosmic Serpent)",
                symbol = "Front Legs of Funeral Cot / Sword",
                nature = GanaNature.MANUSHYA,
                startDegree = 320.0,
                endDegree = 333.3333333333333,
                primaryRashi = "Aquarius / Pisces",
                padaSyllables = listOf("Se (से)", "So (सो)", "Da (दा)", "Di (दी)"),
                yoni = "Lion (Simha)",
                nadi = "Adi (Vata)",
                muhurtaCategory = "Ugra (Fierce)",
                guna = "Sattva"
            ),
            Nakshatra(
                id = 26,
                index = 25,
                nameEn = "Uttara Bhadrapada",
                nameSa = "उत्तराभाद्रपदा",
                rulingPlanet = "Saturn",
                rulingPlanetSa = "शनि (Shani)",
                rulingDeity = "Ahirbudhnya (Serpent of Deep Ocean)",
                symbol = "Back Legs of Cot / Water Snake",
                nature = GanaNature.MANUSHYA,
                startDegree = 333.3333333333333,
                endDegree = 346.6666666666667,
                primaryRashi = "Meena (Pisces)",
                padaSyllables = listOf("Du (दू)", "Tha (थ)", "Jha (झ)", "Jna (ञ)"),
                yoni = "Cow (Gow)",
                nadi = "Madhya (Pitta)",
                muhurtaCategory = "Dhruva (Fixed)",
                guna = "Tamas"
            ),
            Nakshatra(
                id = 27,
                index = 26,
                nameEn = "Revati",
                nameSa = "रेवती",
                rulingPlanet = "Mercury",
                rulingPlanetSa = "बुध (Budha)",
                rulingDeity = "Pushan (Protector & Celestial Guide)",
                symbol = "Pair of Fish Swimming / Drum",
                nature = GanaNature.DEVA,
                startDegree = 346.6666666666667,
                endDegree = 360.0,
                primaryRashi = "Meena (Pisces)",
                padaSyllables = listOf("De (दे)", "Do (दो)", "Cha (च)", "Chi (ची)"),
                yoni = "Elephant (Gaja)",
                nadi = "Antya (Kapha)",
                muhurtaCategory = "Mridu (Soft)",
                guna = "Sattva"
            )
        )

        fun getByIndex(index: Int): Nakshatra {
            val normalized = ((index % 27) + 27) % 27
            return ALL_27[normalized]
        }
    }
}
