package com.nakshatra.watch.data

/**
 * Curated classical Jyotisha profiles for all 108 Nakshatra Padas (27 × 4).
 * Synthesizes each Nakshatra's presiding deity, planetary lord, Navamsa (D9) sign,
 * element, and Purushartha (Dharma / Artha / Kama / Moksha).
 */
internal object PadaCatalogData {

    private val entriesMap: Map<Pair<Int, Int>, PadaTextEntry> by lazy {
        ALL_108_ENTRIES.associateBy { it.nakshatraId to it.pada }
    }

    fun entryFor(nakshatraId: Int, pada: Int): PadaTextEntry {
        return entriesMap[nakshatraId to pada]
            ?: error("Missing Pada catalog entry for nakshatra=$nakshatraId pada=$pada")
    }

    val ALL_108_ENTRIES: List<PadaTextEntry> = listOf(
        // 1. Ashwini (Ketu · Ashwini Kumaras · Aries)
        PadaTextEntry(1, 1, "Swift Initiator", "In Aries Navamsa ruled by Mars at the Gandanta knot, this Dharma pada ignites pioneering energy, decisive courage, and fresh beginnings. Channel urgency into constructive action rather than haste.", "Courage · Speed · Renewal"),
        PadaTextEntry(1, 2, "Practical Healer", "Taurus Navamsa governed by Venus grounds Ashwini's swiftness into tangible craft, steady skill, and restorative care. Supports building reliable systems, physical vitality, and lasting resources.", "Vitality · Craft · Stability"),
        PadaTextEntry(1, 3, "Nimble Messenger", "Gemini Navamsa under Mercury sharpens wit, communication, and quick adaptability. Strong for learning, writing, travel, and connecting ideas with clarity and lightness.", "Intellect · Agility · Speech"),
        PadaTextEntry(1, 4, "Compassionate Caregiver", "Cancer Navamsa led by the Moon softens Ashwini's fire into emotional attunement and intuitive healing. A Moksha quarter favoring empathy, family care, and restorative rest.", "Empathy · Healing · Nurture"),

        // 2. Bharani (Venus · Yama · Aries)
        PadaTextEntry(2, 1, "Fierce Transformer", "Leo Navamsa ruled by the Sun empowers bold creative will, leadership, and willingness to confront hard truths. Rewards integrity, self-discipline, and honorable authority.", "Willpower · Truth · Leadership"),
        PadaTextEntry(2, 2, "Methodical Steward", "Virgo Navamsa under Mercury brings discerning patience to Bharani's intensity. Excels at organizing complex work, refining habits, and carrying responsibilities to completion.", "Service · Precision · Duty"),
        PadaTextEntry(2, 3, "Harmonizing Judge", "Libra Navamsa (Pushkara) blends Venusian grace with Yama's sense of balance, softening extremes through fairness and diplomacy. Nourishing for partnerships, art, and reconciliation.", "Balance · Grace · Fairness"),
        PadaTextEntry(2, 4, "Deep Alchemist", "Scorpio Navamsa under Mars intensifies inner transformation, shadow work, and emotional resilience. A potent Moksha quarter for releasing outgrown attachments decisively.", "Depth · Release · Rebirth"),

        // 3. Krittika (Sun · Agni · Aries / Taurus)
        PadaTextEntry(3, 1, "Purifying Torch", "Sagittarius Navamsa (Pushkara) turns Agni's flame toward higher truth, righteous conviction, and philosophical clarity. Supports teaching, bold ethical choices, and spiritual courage.", "Truth · Wisdom · Conviction"),
        PadaTextEntry(3, 2, "Disciplined Builder", "Capricorn Navamsa under Saturn channels Krittika's sharp focus into durable structure and mastery over time. Ideal for patient planning, craftsmanship, and long-term commitments.", "Discipline · Ethics · Structure"),
        PadaTextEntry(3, 3, "Visionary Reformer", "Aquarius Navamsa under Saturn applies sharp discernment to collective progress and original thinking. Favors questioning outdated norms with calm objectivity and humane vision.", "Clarity · Reform · Insight"),
        PadaTextEntry(3, 4, "Gentle Protector", "Pisces Navamsa (Pushkara) cools solar fire into nurturing compassion, devotion, and creative grace. Nourishing for healing, quiet reflection, and caring stewardship.", "Compassion · Protection · Devotion"),

        // 4. Rohini (Moon · Brahma · Taurus)
        PadaTextEntry(4, 1, "Radiant Creator", "Aries Navamsa under Mars adds vigor and entrepreneurial drive to Rohini's fertile imagination. Strong for launching aesthetic, agricultural, or artistic projects with confidence.", "Creation · Drive · Spark"),
        PadaTextEntry(4, 2, "Abundant Steward", "Taurus Navamsa (Pushkara & Vargottama) is among the most nourishing arcs in the zodiac, uniting stability, beauty, and emotional contentment. Deeply auspicious for growth and preservation.", "Abundance · Beauty · Stillness"),
        PadaTextEntry(4, 3, "Expressive Artisan", "Gemini Navamsa under Mercury brings playful eloquence, storytelling, and versatile artistry. Favorable for commerce, design, music, and thoughtful communication.", "Artistry · Expression · Trade"),
        PadaTextEntry(4, 4, "Devoted Nurturer", "Cancer Navamsa under the Moon amplifies lunar tenderness, memory, and domestic devotion. Invites inner peace, gratitude, and heartfelt connection with loved ones.", "Devotion · Memory · Care"),

        // 5. Mrigashira (Mars · Soma · Taurus / Gemini)
        PadaTextEntry(5, 1, "Curious Pathfinder", "Leo Navamsa under the Sun energizes Mrigashira's quest with noble curiosity and joyful self-expression. Encourages exploring creative passions and sharing discoveries warmly.", "Exploration · Pride · Discovery"),
        PadaTextEntry(5, 2, "Discerning Researcher", "Virgo Navamsa under Mercury refines wandering curiosity into methodical inquiry and sharp analysis. Well-suited for writing, editing, science, and practical problem-solving.", "Analysis · Inquiry · Clarity"),
        PadaTextEntry(5, 3, "Social Seeker", "Libra Navamsa under Venus turns the search toward harmony, aesthetics, and meaningful companionship. Supports collaboration, design, and balanced dialogue.", "Harmony · Dialogue · Taste"),
        PadaTextEntry(5, 4, "Mystic Investigator", "Scorpio Navamsa under Mars probes beneath surfaces toward hidden patterns and spiritual truth. A reflective Moksha quarter for deep study and quiet contemplation.", "Mystery · Focus · Insight"),

        // 6. Ardra (Rahu · Rudra · Gemini)
        PadaTextEntry(6, 1, "Inspiring Innovator", "Sagittarius Navamsa under Jupiter directs Ardra's storm energy toward bold inquiry, philosophy, and reform. Helps convert disruption into higher perspective and clear purpose.", "Perspective · Truth · Breakthrough"),
        PadaTextEntry(6, 2, "Stoic Strategist", "Capricorn Navamsa under Saturn stabilizes turbulent ideas into disciplined execution and endurance. Productive for technical work, crisis management, and steady rebuilding.", "Endurance · Strategy · Grit"),
        PadaTextEntry(6, 3, "Electric Thinker", "Aquarius Navamsa under Saturn fuels original science, research, and unconventional insights. Strong for computing, systems thinking, and candid exchange of ideas.", "Innovation · Logic · Science"),
        PadaTextEntry(6, 4, "Merciful Renewer", "Pisces Navamsa (Pushkara) transforms Rudra's tempest into cleansing rain and quiet compassion. Deeply supportive for emotional release, forgiveness, and restorative calm.", "Catharsis · Mercy · Renewal"),

        // 7. Punarvasu (Jupiter · Aditi · Gemini / Cancer)
        PadaTextEntry(7, 1, "Hopeful Adventurer", "Aries Navamsa under Mars sparks resilient optimism and the courage to begin again. Good for travel, teaching, mentoring, and restoring momentum after setbacks.", "Optimism · Renewal · Action"),
        PadaTextEntry(7, 2, "Grounded Benefactor", "Taurus Navamsa (Pushkara) brings steady prosperity, generosity, and calm contentment to Punarvasu. Auspicious for home, hospitality, sustainable finances, and nourishment.", "Stability · Generosity · Peace"),
        PadaTextEntry(7, 3, "Eloquence & Learning", "Gemini Navamsa under Mercury enhances versatile study, clear teaching, and light-hearted wit. Ideal for publishing, counseling, philosophy, and collaborative learning.", "Wisdom · Speech · Study"),
        PadaTextEntry(7, 4, "Sanctuary Keeper", "Cancer Navamsa (Pushkara & Vargottama) unites Jupiterian grace with Aditi's cosmic shelter. Among the most benevolent arcs for home, emotional renewal, and spiritual refuge.", "Shelter · Grace · Devotion"),

        // 8. Pushya (Saturn · Brihaspati · Cancer)
        PadaTextEntry(8, 1, "Noble Mentor", "Leo Navamsa under the Sun lends warmth, authority, and ethical guidance to Pushya's stewardship. Strong for teaching, leadership, family traditions, and principled service.", "Guidance · Honor · Warmth"),
        PadaTextEntry(8, 2, "Devoted Caretaker", "Virgo Navamsa (Pushkara) refines nourishment into attentive service, craft, and steady healing routines. Highly auspicious for health, disciplined study, and helping others.", "Service · Health · Care"),
        PadaTextEntry(8, 3, "Gracious Mediator", "Libra Navamsa under Venus harmonizes Saturn's discipline with social warmth and refined taste. Supports diplomacy, domestic comfort, art, and mutual respect.", "Peace · Balance · Hospitality"),
        PadaTextEntry(8, 4, "Sacred Contemplative", "Scorpio Navamsa under Mars deepens Pushya into mystical devotion, quiet sacrifice, and spiritual maturity. Favors meditation, ancestral remembrance, and inner strength.", "Depth · Devotion · Faith"),

        // 9. Ashlesha (Mercury · Nagas · Cancer)
        PadaTextEntry(9, 1, "Shrewd Teacher", "Sagittarius Navamsa under Jupiter sharpens penetrating insight into ethical wisdom and clear counsel. Helpful for psychology, strategy, and protecting vulnerable truths.", "Insight · Ethics · Counsel"),
        PadaTextEntry(9, 2, "Patient Tactician", "Capricorn Navamsa under Saturn adds restraint, resilience, and long-horizon planning to Ashlesha's intellect. Supports careful negotiations and intricate problem-solving.", "Strategy · Restraint · Focus"),
        PadaTextEntry(9, 3, "Subtle Analyst", "Aquarius Navamsa under Saturn deepens detachment and investigative clarity. Suited for uncovering complex root causes, research, and keeping calm under pressure.", "Observation · Research · Poise"),
        PadaTextEntry(9, 4, "Mystic Serpent", "Pisces Navamsa at the Gandanta knot dissolves guardedness into intuitive healing and spiritual surrender. A potent Moksha quarter for introspection and releasing old fears.", "Intuition · Healing · Surrender"),

        // 10. Magha (Ketu · Pitris · Leo)
        PadaTextEntry(10, 1, "Sovereign Flame", "Aries Navamsa at the Gandanta knot channels ancestral pride into decisive courage and noble beginnings. Calls for humble leadership rooted in responsibility rather than ego.", "Authority · Courage · Heritage"),
        PadaTextEntry(10, 2, "Keeper of Legacy", "Taurus Navamsa under Venus honors tradition, lineage, and enduring craftsmanship. Supports preserving family heritage, art, music, and steady material stewardship.", "Legacy · Craft · Respect"),
        PadaTextEntry(10, 3, "Eloquent Chronicler", "Gemini Navamsa under Mercury brings wit, storytelling, and scholarly respect for history. Ideal for teaching, writing, genealogy, and sharing timeless lessons clearly.", "History · Wit · Sharing"),
        PadaTextEntry(10, 4, "Reverent Elder", "Cancer Navamsa under the Moon turns regal pride inward into gratitude, family devotion, and emotional generosity. A Moksha quarter honoring ancestors and inner dignity.", "Gratitude · Family · Dignity"),

        // 11. Purva Phalguni (Venus · Bhaga · Leo)
        PadaTextEntry(11, 1, "Joyful Patron", "Leo Navamsa under the Sun radiates warmth, creative pride, and generous celebration. Encourages artistic expression, heartfelt hospitality, and confident presence.", "Joy · Creativity · Warmth"),
        PadaTextEntry(11, 2, "Refined Craftsman", "Virgo Navamsa under Mercury tempers indulgence with discrimination and polished skill. Productive for design, editing, grooming details, and balancing leisure with work.", "Polish · Craft · Balance"),
        PadaTextEntry(11, 3, "Charming Harmonizer", "Libra Navamsa (Pushkara) amplifies Venusian beauty, sociability, and ease in relationships. Nourishing for partnerships, celebration, music, and mutual delight.", "Harmony · Romance · Beauty"),
        PadaTextEntry(11, 4, "Soulful Romantic", "Scorpio Navamsa under Mars deepens pleasure into emotional intimacy, devotion, and creative intensity. Invites meaningful artistic depth and loyal heartfelt bonds.", "Intimacy · Passion · Loyalty"),

        // 12. Uttara Phalguni (Sun · Aryaman · Leo / Virgo)
        PadaTextEntry(12, 1, "Honorable Ally", "Sagittarius Navamsa (Pushkara) elevates agreements and friendships with dharma, generosity, and noble purpose. Auspicious for vows, mentorship, and long-term alliances.", "Honor · Alliances · Purpose"),
        PadaTextEntry(12, 2, "Reliable Pillar", "Capricorn Navamsa under Saturn anchors Aryaman's patronage in dependable execution and duty. Strong for contracts, civic service, planning, and keeping promises.", "Duty · Reliability · Order"),
        PadaTextEntry(12, 3, "Principled Organizer", "Aquarius Navamsa under Saturn pairs service with humane vision and fair systems. Ideal for community projects, teamwork, and practical social improvements.", "Service · Equity · Structure"),
        PadaTextEntry(12, 4, "Compassionate Patron", "Pisces Navamsa (Pushkara) softens solar discipline into quiet benevolence and gracious forgiveness. Deeply supportive for healing bonds and charitable deeds.", "Kindness · Forgiveness · Grace"),

        // 13. Hasta (Moon · Savitar · Virgo)
        PadaTextEntry(13, 1, "Agile Maker", "Aries Navamsa under Mars brings decisive dexterity and initiative to Hasta's skillful hands. Great for hands-on projects, quick troubleshooting, and active craft.", "Skill · Speed · Initiative"),
        PadaTextEntry(13, 2, "Master Artisan", "Taurus Navamsa (Pushkara) blends steady patience with tactile mastery and eye for beauty. Auspicious for fine craft, cooking, gardening, design, and mindful work.", "Mastery · Patience · Craft"),
        PadaTextEntry(13, 3, "Clever Communicator", "Gemini Navamsa under Mercury quickens humor, writing, trade, and precision of speech. Ideal for teaching, commerce, software, and organizing detailed ideas.", "Precision · Wit · Commerce"),
        PadaTextEntry(13, 4, "Gentle Healer", "Cancer Navamsa under the Moon turns skillful effort toward comforting care and emotional attentiveness. Supportive for counseling, nursing, hospitality, and home care.", "Care · Healing · Tenderness"),

        // 14. Chitra (Mars · Tvashtar · Virgo / Libra)
        PadaTextEntry(14, 1, "Bold Architect", "Leo Navamsa under the Sun energizes Chitra's vision with radiant confidence and signature style. Supports bold creative direction, architecture, and expressive craftsmanship.", "Vision · Style · Radiance"),
        PadaTextEntry(14, 2, "Exact Designer", "Virgo Navamsa under Mercury sharpens structural symmetry, proportion, and fine editing. Excels at engineering, jewelry, coding, and perfecting technical details.", "Symmetry · Logic · Detail"),
        PadaTextEntry(14, 3, "Aesthetic Diplomat", "Libra Navamsa under Venus brings effortless grace, beauty, and visual harmony. Favorable for fashion, photography, interiors, and graceful collaboration.", "Beauty · Design · Grace"),
        PadaTextEntry(14, 4, "Radiant Mystic", "Scorpio Navamsa under Mars transforms outer artistry into deep symbolic perception and inner clarity. A Moksha quarter for seeing the sacred geometry behind form.", "Depth · Symbolism · Insight"),

        // 15. Swati (Rahu · Vayu · Libra)
        PadaTextEntry(15, 1, "Independent Pioneer", "Sagittarius Navamsa under Jupiter directs Swati's wind-like freedom toward higher learning, ethics, and exploration. Encourages independent thought paired with broad wisdom.", "Freedom · Ethics · Learning"),
        PadaTextEntry(15, 2, "Grounded Tactician", "Capricorn Navamsa under Saturn anchors airy adaptability in steady discipline and patient commerce. Ideal for fair business, contracts, and sustainable growth.", "Trade · Discipline · Patience"),
        PadaTextEntry(15, 3, "Articulate Diplomat", "Aquarius Navamsa under Saturn elevates impartiality, open-minded dialogue, and original ideas. Strong for negotiation, writing, networking, and humane innovation.", "Dialogue · Fairness · Originality"),
        PadaTextEntry(15, 4, "Compassionate Seeker", "Pisces Navamsa (Pushkara) calms restless winds into gentle devotion, humility, and artistic grace. Deeply nourishing for spiritual study, music, and peaceful solitude.", "Humility · Grace · Peace"),

        // 16. Vishakha (Jupiter · Indragni · Libra / Scorpio)
        PadaTextEntry(16, 1, "Driven Trailblazer", "Aries Navamsa under Mars combines fiery ambition with ethical clarity to overcome obstacles. Strong for focused goals, leadership, and determined fresh starts.", "Focus · Ambition · Courage"),
        PadaTextEntry(16, 2, "Steadfast Achiever", "Taurus Navamsa (Pushkara) channels Vishakha's determination into enduring prosperity and graceful poise. Highly auspicious for building wealth, skill, and lasting alliances.", "Persistence · Growth · Poise"),
        PadaTextEntry(16, 3, "Persuasive Scholar", "Gemini Navamsa under Mercury sharpens strategic speech, debate, and broad curiosity. Productive for research, mentoring, media, and bridging competing viewpoints.", "Strategy · Speech · Breadth"),
        PadaTextEntry(16, 4, "Devoted Transformer", "Cancer Navamsa (Pushkara) softens intense drive with emotional devotion and inner faith. Supportive for healing rivalries, spiritual dedication, and deep personal renewal.", "Devotion · Renewal · Faith"),

        // 17. Anuradha (Saturn · Mitra · Scorpio)
        PadaTextEntry(17, 1, "Loyal Leader", "Leo Navamsa under the Sun brings warmth, courage, and quiet integrity to Anuradha's devotion. Supports guiding teams, honoring friends, and standing by noble principles.", "Loyalty · Integrity · Warmth"),
        PadaTextEntry(17, 2, "Disciplined Devotee", "Virgo Navamsa (Pushkara) turns friendship into reliable service, careful organization, and quiet mastery. Auspicious for research, study, healing arts, and steady progress.", "Devotion · Study · Service"),
        PadaTextEntry(17, 3, "Bridge Builder", "Libra Navamsa under Venus enhances Mitra's gift for harmony across cultures and viewpoints. Ideal for diplomacy, partnerships, music, and cooperative ventures.", "Friendship · Harmony · Culture"),
        PadaTextEntry(17, 4, "Deep Mystic", "Scorpio Navamsa under Mars intensifies inner loyalty, contemplative focus, and spiritual endurance. A quiet Moksha quarter for meditation and heartfelt surrender.", "Depth · Focus · Mysticism"),

        // 18. Jyeshtha (Mercury · Indra · Scorpio)
        PadaTextEntry(18, 1, "Wise Protector", "Sagittarius Navamsa under Jupiter balances Indra's leadership with fairness, philosophy, and mentorship. Strong for guiding others through responsibility and clear ethics.", "Protection · Wisdom · Ethics"),
        PadaTextEntry(18, 2, "Composed Elder", "Capricorn Navamsa under Saturn stabilizes sharp intelligence into calm authority and endurance. Productive for administration, complex stewardship, and long-term strategy.", "Authority · Patience · Strategy"),
        PadaTextEntry(18, 3, "Sharp Strategist", "Aquarius Navamsa under Saturn fosters detached brilliance, systems insight, and protective foresight. Effective for analysis, technology, and solving hard dilemmas.", "Foresight · Logic · Clarity"),
        PadaTextEntry(18, 4, "Humbling Grace", "Pisces Navamsa at the Gandanta knot dissolves pride and mental tension into compassion and surrender. A deep Moksha quarter favoring forgiveness and inner stillness.", "Humility · Release · Stillness"),

        // 19. Mula (Ketu · Nirriti · Sagittarius)
        PadaTextEntry(19, 1, "Root Seeker", "Aries Navamsa at the Gandanta knot cuts cleanly to root causes with fierce honesty and courage. Suits truth-seeking, starting anew, and clearing outdated structures.", "Truth · Courage · Roots"),
        PadaTextEntry(19, 2, "Grounded Investigator", "Taurus Navamsa under Venus stabilizes uprooting energy into practical inquiry and restorative value. Supports herbalism, finance, craftsmanship, and steady rebuilding.", "Inquiry · Value · Stability"),
        PadaTextEntry(19, 3, "Philosophical Voice", "Gemini Navamsa under Mercury sharpens questioning, teaching, and clear debate about fundamentals. Strong for research, writing, law, and candid dialogue.", "Philosophy · Debate · Clarity"),
        PadaTextEntry(19, 4, "Compassionate Philosopher", "Cancer Navamsa under the Moon softens Mula's intensity with empathy, emotional wisdom, and quiet faith. Invites healing ancestral patterns and resting in gratitude.", "Empathy · Healing · Wisdom"),

        // 20. Purva Ashadha (Venus · Apas · Sagittarius)
        PadaTextEntry(20, 1, "Radiant Optimist", "Leo Navamsa under the Sun energizes Apas's invigorating spirit with pride, eloquence, and conviction. Encourages inspiring leadership, creative boldness, and clear ideals.", "Vitality · Conviction · Expression"),
        PadaTextEntry(20, 2, "Refined Strategist", "Virgo Navamsa under Mercury channels enthusiasm into careful preparation and practical polish. Great for refining plans, editing, teaching, and purposeful service.", "Preparation · Skill · Clarity"),
        PadaTextEntry(20, 3, "Graceful Advocate", "Libra Navamsa (Pushkara) blends persuasion with Venusian fairness and broad social ease. Auspicious for diplomacy, partnerships, art, and uplifting community dialogue.", "Persuasion · Grace · Harmony"),
        PadaTextEntry(20, 4, "Invincible Spirit", "Scorpio Navamsa under Mars deepens conviction into quiet resilience and emotional courage. A potent Moksha quarter for inner purification and resolute faith.", "Resilience · Depth · Renewal"),

        // 21. Uttara Ashadha (Sun · Vishvedevas · Sagittarius / Capricorn)
        PadaTextEntry(21, 1, "Principled Victor", "Sagittarius Navamsa (Pushkara & Vargottama) unites universal dharma with noble authority and lasting integrity. Deeply auspicious for ethical leadership, vows, and teaching.", "Dharma · Integrity · Victory"),
        PadaTextEntry(21, 2, "Enduring Architect", "Capricorn Navamsa under Saturn anchors high ideals in disciplined effort and durable foundations. Strong for governance, long-term projects, and steadfast duty.", "Endurance · Order · Duty"),
        PadaTextEntry(21, 3, "Civic Visionary", "Aquarius Navamsa under Saturn turns leadership toward collective good and fair institutions. Supports teamwork, policy, science, and inclusive progress.", "Service · Vision · Fairness"),
        PadaTextEntry(21, 4, "Benevolent Sage", "Pisces Navamsa (Pushkara) softens solar firmness into humility, spiritual grace, and quiet generosity. Nourishing for contemplation, reconciliation, and wise counsel.", "Humility · Benevolence · Grace"),

        // 22. Shravana (Moon · Vishnu · Capricorn)
        PadaTextEntry(22, 1, "Attentive Pioneer", "Aries Navamsa under Mars adds decisive energy to Shravana's gift for listening and learning. Good for initiating study, teaching, and acting on wise counsel.", "Listening · Action · Focus"),
        PadaTextEntry(22, 2, "Patient Scholar", "Taurus Navamsa (Pushkara) brings serene memory, steadiness, and grounded devotion to learning. Auspicious for music, languages, traditions, and lasting mastery.", "Memory · Music · Stability"),
        PadaTextEntry(22, 3, "Clear Communicator", "Gemini Navamsa under Mercury unites careful listening with articulate teaching and writing. Ideal for media, education, translation, and counseling.", "Learning · Speech · Clarity"),
        PadaTextEntry(22, 4, "Devoted Listener", "Cancer Navamsa under the Moon deepens Vishnu's preservation into empathetic care and quiet devotion. Supportive for family harmony, healing dialogue, and prayer.", "Empathy · Devotion · Peace"),

        // 23. Dhanishta (Mars · Eight Vasus · Capricorn / Aquarius)
        PadaTextEntry(23, 1, "Rhythmic Leader", "Leo Navamsa under the Sun energizes Dhanishta's rhythm with charisma, vitality, and generous spirit. Strong for music, athletics, teamwork, and confident initiative.", "Rhythm · Charisma · Drive"),
        PadaTextEntry(23, 2, "Resourceful Builder", "Virgo Navamsa under Mercury converts ambition into disciplined planning and practical mastery. Excels at administration, engineering, finance, and coordinated craft.", "Timing · Craft · Precision"),
        PadaTextEntry(23, 3, "Harmonious Patron", "Libra Navamsa under Venus brings musical grace, refined sociability, and cooperative timing. Favorable for arts, events, collaborations, and community joy.", "Harmony · Art · Wealth"),
        PadaTextEntry(23, 4, "Mystic Drummer", "Scorpio Navamsa under Mars deepens outward drive into intense focus and spiritual rhythm. A reflective Moksha quarter for inner discipline and silent retreat.", "Discipline · Depth · Rhythm"),

        // 24. Shatabhisha (Rahu · Varuna · Aquarius)
        PadaTextEntry(24, 1, "Truthful Healer", "Sagittarius Navamsa under Jupiter widens Varuna's cosmic order into ethical wisdom and optimism. Supports holistic medicine, astronomy, philosophy, and honest counsel.", "Healing · Truth · Perspective"),
        PadaTextEntry(24, 2, "Disciplined Scientist", "Capricorn Navamsa under Saturn stabilizes abstract curiosity into structured research and endurance. Ideal for diagnostics, engineering, coding, and patient problem-solving.", "Research · Rigor · Calm"),
        PadaTextEntry(24, 3, "Independent Visionary", "Aquarius Navamsa under Saturn heightens detachment, originality, and humanitarian insight. Strong for systems thinking, innovation, and seeing past collective noise.", "Originality · Logic · Solitude"),
        PadaTextEntry(24, 4, "Serene Mystic", "Pisces Navamsa (Pushkara) softens analytical solitude into deep compassion, spiritual healing, and forgiveness. Highly nourishing for meditation and restorative rest.", "Compassion · Stillness · Healing"),

        // 25. Purva Bhadrapada (Jupiter · Aja Ekapada · Aquarius / Pisces)
        PadaTextEntry(25, 1, "Fierce Idealist", "Aries Navamsa under Mars channels fiery conviction into bold reform and ethical initiative. Calls for balancing righteous passion with patience and humility.", "Idealism · Fire · Reform"),
        PadaTextEntry(25, 2, "Steadfast Teacher", "Taurus Navamsa (Pushkara) grounds soaring visions into calm stability, practical wisdom, and generosity. Auspicious for study, teaching, and steady material balance.", "Wisdom · Grounding · Peace"),
        PadaTextEntry(25, 3, "Bridge of Worlds", "Gemini Navamsa under Mercury sharpens eloquence, paradox, and philosophical breadth. Suits writing, teaching, comparative study, and thoughtful dialogue.", "Depth · Speech · Breadth"),
        PadaTextEntry(25, 4, "Mystic Ascetic", "Cancer Navamsa (Pushkara) softens intensity into luminous devotion, emotional grace, and surrender. Deeply supportive for spiritual practice, charity, and healing.", "Devotion · Grace · Surrender"),

        // 26. Uttara Bhadrapada (Saturn · Ahir Budhnya · Pisces)
        PadaTextEntry(26, 1, "Quiet Sovereign", "Leo Navamsa under the Sun brings warm dignity and steady courage to deep inner wisdom. Encourages patient leadership, family stewardship, and honorable restraint.", "Dignity · Patience · Warmth"),
        PadaTextEntry(26, 2, "Methodical Sage", "Virgo Navamsa (Pushkara) anchors watery depth in calm discernment, service, and practical clarity. Highly auspicious for scholarly work, counseling, and steady healing.", "Discernment · Service · Calm"),
        PadaTextEntry(26, 3, "Compassionate Mediator", "Libra Navamsa under Venus harmonizes Saturn's depth with gentle diplomacy and artistic grace. Ideal for reconciliation, music, poetry, and balanced partnerships.", "Peace · Balance · Empathy"),
        PadaTextEntry(26, 4, "Oceanic Stillness", "Scorpio Navamsa under Mars completes the depth of Ahir Budhnya in quiet resilience and inner liberation. A profound Moksha quarter for reflection and letting go.", "Stillness · Depth · Liberation"),

        // 27. Revati (Mercury · Pushan · Pisces)
        PadaTextEntry(27, 1, "Kind Guide", "Sagittarius Navamsa under Jupiter fills Pushan's journey with generous wisdom, faith, and benevolent guidance. Supportive for mentorship, travel, teaching, and noble purpose.", "Guidance · Faith · Generosity"),
        PadaTextEntry(27, 2, "Graceful Steward", "Capricorn Navamsa under Saturn adds gentle structure, reliability, and care to creative dreams. Practical for finishing long projects and caring for travelers or elders.", "Stewardship · Patience · Completion"),
        PadaTextEntry(27, 3, "Compassionate Companion", "Aquarius Navamsa under Saturn fosters humane empathy, quiet detachment, and inclusive friendship. Ideal for service, writing, music, and thoughtful community care.", "Kindness · Vision · Care"),
        PadaTextEntry(27, 4, "Luminous Threshold", "Pisces Navamsa at the final Gandanta knot closes the 108-pada zodiac cycle in forgiveness, devotion, and pure surrender. A sacred Moksha arc for rest and peaceful completion.", "Completion · Devotion · Peace")
    )
}
