package com.example.data

enum class DecorationCategory(val id: String, val labelAr: String, val labelEn: String) {
    ALL("all", "الكل", "All"),
    COOL_GAMER("gamer", "جيمر", "Gamer"),
    CALLIGRAPHIC("calligraphic", "خطوط وزخارف", "Calligraphic"),
    SYMBOL_RICH("symbol", "رموز مميزة", "Symbols"),
    NEON_GOTHIC("gothic", "نيون وقوطي", "Neon/Gothic"),
    AESTHETIC("aesthetic", "جمالي ناعم", "Aesthetic"),
    BRACKETED("bracketed", "أقواس وإطارات", "Bracketed"),
    WINGED("winged", "أجنحة", "Winged")
}

data class DecoratedStyle(
    val id: String,
    val styleName: String,
    val category: DecorationCategory,
    val result: String
)

data class PremadeBadge(
    val label: String,
    val text: String
)

object NameDecorationEngine {

    private fun mapChars(input: String, map: Map<Char, String>): String {
        val sb = StringBuilder()
        for (ch in input) {
            sb.append(map[ch] ?: ch.toString())
        }
        return sb.toString()
    }

    private fun buildUnicodeAlphabet(
        upperBase: Int,
        lowerBase: Int,
        digitBase: Int? = null,
        overrides: Map<Char, String> = emptyMap()
    ): Map<Char, String> {
        val map = mutableMapOf<Char, String>()
        for (i in 0 until 26) {
            val u = ('A' + i)
            val l = ('a' + i)
            map[u] = overrides[u] ?: String(Character.toChars(upperBase + i))
            map[l] = overrides[l] ?: String(Character.toChars(lowerBase + i))
        }
        if (digitBase != null) {
            for (i in 0 until 10) {
                map['0' + i] = String(Character.toChars(digitBase + i))
            }
        }
        return map
    }

    private val boldSerif = buildUnicodeAlphabet(0x1D400, 0x1D41A, 0x1D7CE)
    private val italicSerif = buildUnicodeAlphabet(
        0x1D434, 0x1D44E,
        overrides = mapOf('h' to "ℎ")
    )
    private val boldItalicSerif = buildUnicodeAlphabet(0x1D468, 0x1D482)
    private val scriptBold = buildUnicodeAlphabet(0x1D4D0, 0x1D4EA)
    private val fraktur = buildUnicodeAlphabet(
        0x1D504, 0x1D51E,
        overrides = mapOf('C' to "ℭ", 'H' to "ℌ", 'I' to "ℑ", 'R' to "ℜ", 'Z' to "ℨ")
    )
    private val frakturBold = buildUnicodeAlphabet(0x1D56C, 0x1D586)
    private val doubleStruck = buildUnicodeAlphabet(
        0x1D538, 0x1D552, 0x1D7D8,
        overrides = mapOf('C' to "ℂ", 'H' to "ℍ", 'N' to "ℕ", 'P' to "ℙ", 'Q' to "ℚ", 'R' to "ℝ", 'Z' to "ℤ")
    )
    private val sansBold = buildUnicodeAlphabet(0x1D5D4, 0x1D5EE, 0x1D7EC)
    private val sansItalic = buildUnicodeAlphabet(0x1D608, 0x1D622)
    private val monospace = buildUnicodeAlphabet(0x1D670, 0x1D68A, 0x1D7F6)
    private val circled = buildUnicodeAlphabet(0x24B6, 0x24D0).toMutableMap().apply {
        this['0'] = "⓪"
        for (i in 1..9) this['0' + i] = String(Character.toChars(0x2460 + i - 1))
    }
    private val squared = buildUnicodeAlphabet(0x1F130, 0x1F130)
    private val filledSquared = buildUnicodeAlphabet(0x1F170, 0x1F170)

    private val smallCaps = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ", 'f' to "ғ",
        'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ", 'k' to "ᴋ", 'l' to "ʟ",
        'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ", 'p' to "ᴘ", 'q' to "ǫ", 'r' to "ʀ",
        's' to "s", 't' to "ᴛ", 'u' to "ᴜ", 'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x",
        'y' to "ʏ", 'z' to "ᴢ"
    )

    private val fullWidth = buildMap<Char, String> {
        for (c in '!'..'~') {
            put(c, String(Character.toChars(c.code - 0x21 + 0xFF01)))
        }
        put(' ', "　")
    }

    private fun stretchArabic(input: String, tatweel: String = "ـ"): String {
        val nonConnecting = setOf('ا', 'أ', 'إ', 'آ', 'د', 'ذ', 'ر', 'ز', 'و', 'ؤ', 'ة', 'ى', 'ء', ' ')
        val sb = StringBuilder()
        input.forEachIndexed { idx, ch ->
            sb.append(ch)
            if (ch in '\u0621'..'\u064A' && ch !in nonConnecting && idx < input.lastIndex) {
                val next = input[idx + 1]
                if (next in '\u0621'..'\u064A') {
                    sb.append(tatweel)
                }
            }
        }
        return sb.toString()
    }

    private fun addTashkeelLight(input: String): String {
        val marks = listOf("ْ", "َ", "ِ", "ُ", "ّ", "ٰ")
        val sb = StringBuilder()
        var m = 0
        for (ch in input) {
            sb.append(ch)
            if (ch in '\u0621'..'\u064A' && ch != 'ا' && ch != ' ') {
                sb.append(marks[m % marks.size])
                m++
            }
        }
        return sb.toString()
    }

    private fun addTashkeelRoyal(input: String): String {
        val marks = listOf("ٰ", "ٌ", "ّ", "ٍ", "ْ", "َ", "ً")
        val sb = StringBuilder()
        var m = 0
        for (ch in input) {
            sb.append(ch)
            if (ch in '\u0621'..'\u064A' && ch != ' ') {
                sb.append(marks[m % marks.size])
                m++
            }
        }
        return sb.toString()
    }

    private fun dotSeparate(input: String, sep: String): String =
        input.trim().split("").filter { it.isNotEmpty() }.joinToString(sep)

    private fun underlineEach(input: String, mark: String): String =
        input.map { if (it == ' ') " " else "$it$mark" }.joinToString("")

    private fun isArabicHeavy(input: String): Boolean =
        input.any { it in '\u0600'..'\u06FF' }

    /**
     * Generates 38+ live decorated styles tailored to Arabic and English input.
     */
    fun generateStyles(rawInput: String): List<DecoratedStyle> {
        val name = rawInput.trim().ifEmpty { "أحمد · Ahmed" }
        val arabic = isArabicHeavy(name)
        val stretched = if (arabic) stretchArabic(name, "ـ") else name
        val doubleStretched = if (arabic) stretchArabic(name, "ــ") else name
        val tashkeel = if (arabic) addTashkeelLight(name) else name
        val royal = if (arabic) addTashkeelRoyal(name) else name
        val gamerCore = if (arabic) stretched else mapChars(name, frakturBold)
        val boldCore = if (arabic) stretched else mapChars(name, boldSerif)
        val scriptCore = if (arabic) tashkeel else mapChars(name, scriptBold)
        val dsCore = if (arabic) stretched else mapChars(name, doubleStruck)
        val monoCore = if (arabic) name else mapChars(name, monospace)
        val wideCore = if (arabic) dotSeparate(name, " ") else mapChars(name, fullWidth)
        val capsCore = if (arabic) name else mapChars(name.lowercase(), smallCaps)
        val italicCore = if (arabic) tashkeel else mapChars(name, boldItalicSerif)
        val sansCore = if (arabic) doubleStretched else mapChars(name, sansBold)

        return listOf(
            // COOL / GAMER (6)
            DecoratedStyle("g1", "Clan Leader / قائد", DecorationCategory.COOL_GAMER, "꧁༒☬ $gamerCore ☬༒꧂"),
            DecoratedStyle("g2", "PUBG Pro / ببجي", DecorationCategory.COOL_GAMER, "メ $boldCore メ"),
            DecoratedStyle("g3", "Free Fire / فري فاير", DecorationCategory.COOL_GAMER, "×͜× $sansCore ×͜×"),
            DecoratedStyle("g4", "Headshot Sniper", DecorationCategory.COOL_GAMER, "ツ $boldCore 乡"),
            DecoratedStyle("g5", "Venom Striker", DecorationCategory.COOL_GAMER, "彡★ $gamerCore ★彡"),
            DecoratedStyle("g6", "Blade King / ملك", DecorationCategory.COOL_GAMER, "◥ ツ $boldCore ツ ◤"),

            // CALLIGRAPHIC / ISLAMIC (6)
            DecoratedStyle("c1", "تشكيل فاخر / Royal", DecorationCategory.CALLIGRAPHIC, "۞ $royal ۞"),
            DecoratedStyle("c2", "خط ممدود / Stretched", DecorationCategory.CALLIGRAPHIC, "꧁ $doubleStretched ꧂"),
            DecoratedStyle("c3", "زخرفة إسلامية", DecorationCategory.CALLIGRAPHIC, "﴿ $tashkeel ﴾"),
            DecoratedStyle("c4", "تاج الملوك / Crown", DecorationCategory.CALLIGRAPHIC, "♛ $scriptCore ♛"),
            DecoratedStyle("c5", "مدّ ملكي ناعم", DecorationCategory.CALLIGRAPHIC, "✦ $stretched ✦"),
            DecoratedStyle("c6", "نسخ مشكّل", DecorationCategory.CALLIGRAPHIC, "۝ $scriptCore ۝"),

            // SYMBOL-RICH (6)
            DecoratedStyle("s1", "Sparkle Elite", DecorationCategory.SYMBOL_RICH, "★·.·´¯`·.·★ $boldCore ★·.·´¯`·.·★"),
            DecoratedStyle("s2", "Starlight Chain", DecorationCategory.SYMBOL_RICH, "✧･ﾟ: *✧･ﾟ:* $name *:･ﾟ✧*:･ﾟ✧"),
            DecoratedStyle("s3", "Diamond Aura", DecorationCategory.SYMBOL_RICH, "◈◇◈ $dsCore ◈◇◈"),
            DecoratedStyle("s4", "Crossed Spark", DecorationCategory.SYMBOL_RICH, "꧁☆ $boldCore ☆꧂"),
            DecoratedStyle("s5", "Thunder Vibe", DecorationCategory.SYMBOL_RICH, "⚡ $sansCore ⚡"),
            DecoratedStyle("s6", "Royal Dots", DecorationCategory.SYMBOL_RICH, dotSeparate(name, "・")),

            // NEON / GOTHIC (6)
            DecoratedStyle("n1", "Gothic Fraktur", DecorationCategory.NEON_GOTHIC, mapChars(name, fraktur)),
            DecoratedStyle("n2", "Gothic Bold", DecorationCategory.NEON_GOTHIC, mapChars(name, frakturBold)),
            DecoratedStyle("n3", "Double Struck Neon", DecorationCategory.NEON_GOTHIC, mapChars(name, doubleStruck)),
            DecoratedStyle("n4", "Cyber Brackets", DecorationCategory.NEON_GOTHIC, "『 $monoCore 』"),
            DecoratedStyle("n5", "Dark Slash / داكن", DecorationCategory.NEON_GOTHIC, underlineEach(name, "\u0336")),
            DecoratedStyle("n6", "Voltage Underline", DecorationCategory.NEON_GOTHIC, underlineEach(name, "\u0332")),

            // AESTHETIC (6)
            DecoratedStyle("a1", "Soft Aesthetic", DecorationCategory.AESTHETIC, "˚₊· ͟͟͞͞➳❥ $italicCore"),
            DecoratedStyle("a2", "Vaporwave Wide", DecorationCategory.AESTHETIC, wideCore),
            DecoratedStyle("a3", "Small Caps", DecorationCategory.AESTHETIC, capsCore),
            DecoratedStyle("a4", "Circled Bubbles", DecorationCategory.AESTHETIC, mapChars(name, circled)),
            DecoratedStyle("a5", "Square Keycaps", DecorationCategory.AESTHETIC, mapChars(name.uppercase(), squared)),
            DecoratedStyle("a6", "Solid Badges", DecorationCategory.AESTHETIC, mapChars(name.uppercase(), filledSquared)),

            // BRACKETED (5)
            DecoratedStyle("b1", "Japanese Corner", DecorationCategory.BRACKETED, "「 $boldCore 」"),
            DecoratedStyle("b2", "Double Lens", DecorationCategory.BRACKETED, "【 $sansCore 】"),
            DecoratedStyle("b3", "Ornate Frame", DecorationCategory.BRACKETED, "〖 $scriptCore 〗"),
            DecoratedStyle("b4", "Arrow Box", DecorationCategory.BRACKETED, "《 $boldCore 》"),
            DecoratedStyle("b5", "Shield Tag", DecorationCategory.BRACKETED, "◥ $dsCore ◤"),

            // WINGED (5)
            DecoratedStyle("w1", "Angel Wings", DecorationCategory.WINGED, "꧁ $scriptCore ꧂"),
            DecoratedStyle("w2", "Phoenix Feathers", DecorationCategory.WINGED, "༺ $boldCore ༻"),
            DecoratedStyle("w3", "Twin Blades", DecorationCategory.WINGED, "╰☆☆ $sansCore ☆☆╮"),
            DecoratedStyle("w4", "Valkyrie Crest", DecorationCategory.WINGED, "࿐ $italicCore ࿐"),
            DecoratedStyle("w5", "Imperial Wings", DecorationCategory.WINGED, "꧁༺ $gamerCore ༻꧂")
        )
    }

    val premadeBadges: List<PremadeBadge> = listOf(
        PremadeBadge("VIP Crown", "『♛ 𝐕𝐈𝐏 ♛』"),
        PremadeBadge("Legend", "꧁༒ 𝐋𝐄𝐆𝐄𝐍𝐃 ༒꧂"),
        PremadeBadge("MVP Pro", "★彡 𝐌𝐕𝐏 彡★"),
        PremadeBadge("الأسطورة", "﴿ الـأسـطـورة ﴾"),
        PremadeBadge("الملك", "♛ الــمــلــك ♛"),
        PremadeBadge("ببجي", "メ 𝐏𝐔𝐁𝐆 𝐏𝐑𝐎 メ"),
        PremadeBadge("فري فاير", "×͜× 𝐅𝐑𝐄𝐄 𝐅𝐈𝐑𝐄 ×͜×"),
        PremadeBadge("الذئب", "꧁★ الــذئــب ★꧂"),
        PremadeBadge("Sniper", "◥ 𝐒𝐍𝐈𝐏𝐄𝐑 ◤"),
        PremadeBadge("Verified", "✓ 𝐎𝐅𝐅𝐈𝐂𝐈𝐀𝐋"),
        PremadeBadge("فخم", "۞ فـخـم بـالـفـطـرة ۞"),
        PremadeBadge("Gaming", "⚡ 𝐆𝐀𝐌𝐄𝐑 ⚡")
    )

    val gamingSymbols: List<String> = listOf(
        "꧁", "꧂", "༒", "☬", "メ", "×͜×", "ツ", "乡", "彡", "★",
        "☆", "♛", "♚", "♕", "♔", "⚡", "☠", "⚔", "🛡", "⌖",
        "◥", "◤", "◣", "◢", "『", "』", "【", "】", "「", "」",
        "༺", "༻", "〖", "〗", "《", "》", "﴿", "﴾", "۝", "۞",
        "◈", "◇", "◆", "✦", "✧", "⋆", "˚", "➳", "࿐", "연",
        "么", "乂", "丹", "刀", "ム", "尺", "モ", "片", "✓", "™"
    )

    val textBorders: List<String> = listOf(
        "╔═══════ ೋღღೋ ═══════╗\n  النص هنا · Text  \n╚═══════ ೋღღೋ ═══════╝",
        "┏━━━━━━━━━━━━━━━━━━┓\n   ✦ عنوان مميز ✦   \n┗━━━━━━━━━━━━━━━━━━┛",
        "◈━━━━━━━ ⸙ ━━━━━━━◈\n   رسالة فاخرة   \n◈━━━━━━━ ⸙ ━━━━━━━◈",
        "╰────────── · · ──────────╯",
        "✦ ═══ ⋆★⋆ ═══ ✦",
        "•°•°•°•°•°•°•°•°•°•",
        "▀▄▀▄▀▄▀▄▀▄▀▄▀▄▀▄▀▄",
        "━═━═━═━═━═━═━═━═━═━"
    )
}
