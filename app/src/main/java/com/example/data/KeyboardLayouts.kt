package com.example.data

data class KeyboardLanguage(
    val id: String,
    val nameNative: String,
    val nameEn: String,
    val badge: String,
    val isRtl: Boolean,
    val quickAccents: List<String> = emptyList(),
    val rows: List<List<String>>
)

object KeyboardLayouts {

    val symbolsPage1: List<List<String>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"),
        listOf("*", "\"", "'", ":", ";", "!", "?", "،", "؛", "؟")
    )

    val arabicSymbolsPage1: List<List<String>> = listOf(
        listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠"),
        listOf("أ", "إ", "آ", "ء", "ؤ", "لا", "َ", "ُ", "ِ", "ْ"),
        listOf("ّ", "ً", "ٌ", "ٍ", "،", "؛", "؟", "!", ".", "-")
    )

    val symbolsPage2: List<List<String>> = listOf(
        listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ"),
        listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\"),
        listOf("%", "©", "®", "™", "✓", "[", "]", "<", ">", "★")
    )

    val decorationBarSymbols: List<String> = listOf(
        "꧁", "꧂", "♛", "亗", "〆", "★", "ッ", "ツ", "么", "乡",
        "✿", "✦", "✧", "❥", "༒", "彡", "☬", "メ", "×͜×", "♕",
        "♔", "☆", "◈", "◇", "❖", "⚡", "➳", "࿐", "﴿", "﴾",
        "۝", "۞", "『", "』", "【", "】", "「", "」", "༺", "༻",
        "乂", "丹", "刀", "ム", "尺", "モ", "片", "♡", "❣", "☾",
        "☽", "⚜", "⋆", "˚", "•", "✓", "™", "☠", "⚔", "👑"
    )

    val languages: List<KeyboardLanguage> = listOf(
        KeyboardLanguage(
            id = "ar",
            nameNative = "العربية",
            nameEn = "Arabic",
            badge = "AR",
            isRtl = true,
            quickAccents = decorationBarSymbols,
            rows = listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
                listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
                listOf("ذ", "د", "ر", "ز", "و", "ى", "ة", "ئ", "ظ")
            )
        ),
        KeyboardLanguage(
            id = "en",
            nameNative = "English",
            nameEn = "English",
            badge = "EN",
            isRtl = false,
            quickAccents = listOf("'", "-", ".", ",", "!", "?", "@", "#", "❤️", "🔥", "✨"),
            rows = listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("z", "x", "c", "v", "b", "n", "m")
            )
        ),
        KeyboardLanguage(
            id = "es",
            nameNative = "Español",
            nameEn = "Spanish",
            badge = "ES",
            isRtl = false,
            quickAccents = listOf("á", "é", "í", "ó", "ú", "ü", "¿", "¡", "ñ"),
            rows = listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ñ"),
                listOf("z", "x", "c", "v", "b", "n", "m")
            )
        ),
        KeyboardLanguage(
            id = "fr",
            nameNative = "Français",
            nameEn = "French",
            badge = "FR",
            isRtl = false,
            quickAccents = listOf("é", "è", "ê", "ë", "à", "â", "ç", "î", "ï", "ô", "ù", "û", "œ"),
            rows = listOf(
                listOf("a", "z", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("q", "s", "d", "f", "g", "h", "j", "k", "l", "m"),
                listOf("w", "x", "c", "v", "b", "n", "é", "è", "ç")
            )
        ),
        KeyboardLanguage(
            id = "tr",
            nameNative = "Türkçe",
            nameEn = "Turkish",
            badge = "TR",
            isRtl = false,
            quickAccents = listOf("ç", "ğ", "ı", "İ", "ö", "ş", "ü", "â", "î"),
            rows = listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "ı", "o", "p", "ğ", "ü"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ş", "i"),
                listOf("z", "x", "c", "v", "b", "n", "m", "ö", "ç")
            )
        ),
        KeyboardLanguage(
            id = "ur",
            nameNative = "اردو",
            nameEn = "Urdu",
            badge = "UR",
            isRtl = true,
            quickAccents = listOf("ٹ", "ڈ", "ڑ", "ں", "ھ", "ے", "آ", "ؤ", "ئ", "ٰ", "۔", "؟"),
            rows = listOf(
                listOf("ق", "و", "ع", "ر", "ت", "ے", "ء", "ی", "ہ", "پ", "ٹ"),
                listOf("ا", "س", "د", "ف", "گ", "ح", "ج", "ک", "ل", "ڑ", "ڈ"),
                listOf("ز", "ش", "چ", "ط", "ب", "ن", "م", "خ", "غ", "ں", "ھ")
            )
        ),
        KeyboardLanguage(
            id = "ru",
            nameNative = "Русский",
            nameEn = "Russian",
            badge = "RU",
            isRtl = false,
            quickAccents = listOf("ё", "ъ", "«", "»", "—", "№"),
            rows = listOf(
                listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
                listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"),
                listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю")
            )
        ),
        KeyboardLanguage(
            id = "zh",
            nameNative = "中文 (Pinyin)",
            nameEn = "Chinese Pinyin",
            badge = "ZH",
            isRtl = false,
            quickAccents = listOf("ā", "á", "ǎ", "à", "ē", "é", "ě", "è", "ī", "í", "ō", "ó", "ū", "ú", "ü", "你好", "谢谢", "，", "。"),
            rows = listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("z", "x", "c", "v", "b", "n", "m")
            )
        ),
        KeyboardLanguage(
            id = "de",
            nameNative = "Deutsch",
            nameEn = "German",
            badge = "DE",
            isRtl = false,
            quickAccents = listOf("ä", "ö", "ü", "ß", "„", "“", "€"),
            rows = listOf(
                listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p", "ü"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ö", "ä"),
                listOf("y", "x", "c", "v", "b", "n", "m", "ß")
            )
        )
    )

    fun byId(id: String): KeyboardLanguage = languages.firstOrNull { it.id == id } ?: languages.first()
}
