package com.example.audio

/**
 * Clean phonetic pronunciation dictionary & converter used ONLY as an automatic
 * fallback when the device lacks a native Persian (fa-IR) TTS voice pack (such as
 * emulators or fresh phones before downloading Persian speech data).
 *
 * When a native Persian TTS voice or parent-recorded audio IS available, pure
 * Persian / parent audio is always used instead.
 */
object PersianPhonetics {

    private val wordPhonetics = mapOf(
        // Animals
        "گربه" to "gorbeh",
        "سگ" to "sag",
        "گاو" to "gaav",
        "گوسفند" to "goosfand",
        "پرنده" to "parandeh",
        "شیر" to "sheer",
        // Everyday words
        "مامان" to "maamaan",
        "بابا" to "baabaa",
        "آب" to "aab",
        "نان" to "naan",
        "توپ" to "toop",
        "ماشین" to "maasheen",
        "خانه" to "khaaneh",
        "دست" to "dast",
        "پا" to "paa",
        "چشم" to "cheshm",
        "بینی" to "beenee",
        "سلام" to "salaam",
        "خداحافظ" to "khodaa haafez",
        // Vehicles & environmental sounds
        "قطار" to "ghataar",
        "هواپیما" to "havaa peymaa",
        "آمبولانس" to "aamboolans",
        "باران" to "baaraan",
        "زنگ در" to "zangeh dar",
        "خنده و شادی" to "khandeh va shaadee",
        "تشویق" to "tashveegh",
        // Extra story choices
        "کلاه" to "kolaah",
        "کفش" to "kafsh",
        "سلام مامان" to "salaam maamaan",
        // Sentence building words
        "من" to "man",
        "می‌خواهم." to "mee khaa ham",
        "این" to "een",
        "است." to "ast",
        "بیا." to "bee yaa",
        "سلام." to "salaam",
        "غذا" to "ghazaa",
        "می‌خورم." to "mee khoram"
    )

    private val exactPhrases = mapOf(
        "سلام دوست کوچولوی من! بیا با هم بازی کنیم!" to "Salaam doosteh koochooloo! Bee yaa baa ham baazee koneem!",
        // Sentences
        "من آب می‌خواهم." to "Man aab mee khaa ham.",
        "این توپ من است." to "Een toopeh man ast.",
        "مامان بیا." to "Maamaan bee yaa.",
        "بابا سلام." to "Baabaa salaam.",
        "من غذا می‌خورم." to "Man ghazaa mee khoram.",
        // Encouragements
        "آفرین! عالی گفتی دوست کوچولو!" to "Aafareen! Aa lee goftee doosteh koochooloo!",
        "هورا! چه صدای قشنگی داری!" to "Hooraa! Cheh sedaa yeh ghashangee daaree!",
        "باریکلا! یه ستاره خوشگل گرفتی!" to "Baareekallaah! Yeh setaareh khoshgel gereftee!",
        "وای چه باهوشی! آفرین به تو!" to "Vaay cheh baahooshee! Aafareen beh toh!",
        "دمت گرم کوچولوی مهربون!" to "Damet garm koochooloo yeh mehraboon!",
        "خیلی خوب تلاش کردی! آفرین!" to "Kheylee khoob talaash kardee! Aafareen!",
        // Gentle retries
        "یه بار دیگه امتحان کن، تو می‌تونی!" to "Yeh baar deegah emtehaan kon, toh mee toon ee!",
        "نزدیک بود! دوباره با هم بگیم." to "Nazdeek bood! Dobaareh baa ham begeem!",
        "آفرین که تلاش کردی! حالا یکی دیگه انتخاب کن." to "Aafareen keh talaash kardee! Haalaa yekee deegah entekhaab kon!"
    )

    private val wordIdToPhonetic = mapOf(
        "cat" to "Een gorbeh ast. Gorbeh meegoo yad: mee yoo, mee yoo!",
        "dog" to "Een sag ast. Sag meegoo yad: haap haap!",
        "cow" to "Een gaav ast. Gaav meegoo yad: maa maa!",
        "sheep" to "Een goosfand ast. Goosfand meegoo yad: beh beh!",
        "bird" to "Een parandeh ast. Parandeh meegoo yad: jeek jeek!",
        "lion" to "Een sheer ast. Sheer meegoo yad: ghor ghor!",
        "mama" to "Maamaan! Man maamaan raa doost daaram.",
        "baba" to "Baabaa! Salaam baabaa yeh mehraboon.",
        "water" to "Aab! Bee yaa aab benoosheem.",
        "milk" to "Sheer! Sheereh khoshmazeh va sefeed.",
        "bread" to "Naan! Naaneh garm va khoshmazeh.",
        "ball" to "Toop! Een toopeh rangee yeh man ast.",
        "car" to "Maasheen! Maasheen meegoo yad: boogh boogh!",
        "home" to "Khaaneh! Een khaaneh ghashangeh maast.",
        "hand" to "Dast! Dast bezaneem hooraa!",
        "foot" to "Paa! Bee yaa baa paa haamoon bepareem!",
        "eye" to "Cheshm! Cheshm haayeh ghashangeh toh kojaast?",
        "nose" to "Beenee! Beenee koochooloot roh neshoon bedeh!",
        "hello" to "Salaam! Salaam doosteh khoobam!",
        "goodbye" to "Khodaa haafez! Beh omeedeh deedaaar!",
        "snd_car" to "Sedaa yeh maasheen! Boogh boogh!",
        "snd_train" to "Sedaa yeh ghataar! Cheek cheek, pooch pooch!",
        "snd_plane" to "Sedaa yeh havaa peymaa! Vooosh!",
        "snd_ambulance" to "Sedaa yeh aamboolans! Aa yoo aa yoo!",
        "snd_rain" to "Sedaa yeh baaraaneh mehrabaan! Shor shor!",
        "snd_doorbell" to "Sedaa yeh zangeh dar! Deeng daang!",
        "snd_laugh" to "Sedaa yeh khandeh va shaadee! Haa haa haa!",
        "snd_applause" to "Sedaa yeh dast va tashveegh! Aafareen hooraa!"
    )

    fun forWordId(wordId: String, includeRepeatPrompt: Boolean, titleFa: String): String {
        val base = wordIdToPhonetic[wordId] ?: wordPhonetics[titleFa] ?: titleFa
        return if (includeRepeatPrompt) {
            val short = wordPhonetics[titleFa] ?: ""
            if (short.isNotBlank()) "$base Haalaa toh bego: $short!" else base
        } else {
            base
        }
    }

    fun forText(persianText: String): String {
        val trimmed = persianText.trim()
        exactPhrases[trimmed]?.let { return it }
        wordPhonetics[trimmed]?.let { return it }

        // Handle quiz prompt: «...» کجاست؟
        val quizMatch = Regex("«([^»]+)»\\s*کجاست").find(trimmed)
        if (quizMatch != null) {
            val target = quizMatch.groupValues[1]
            val pTarget = wordPhonetics[target] ?: target
            return "$pTarget kojaast? Aan raa lams kon!"
        }

        // Handle repeat praise: آفرین! خیلی دقیق گفتی «...»!
        val exactMatch = Regex("«([^»]+)»").find(trimmed)
        if (exactMatch != null && trimmed.contains("آفرین")) {
            val target = exactMatch.groupValues[1]
            val pTarget = exactPhrases[target] ?: wordPhonetics[target] ?: target
            return "Aafareen! $pTarget!"
        }

        // Handle story/sound common lines
        var output = trimmed
        val replacements = listOf(
            "سلام" to "salaam",
            "خداحافظ" to "khodaa haafez",
            "آفرین" to "aafareen",
            "هورا" to "hooraa",
            "باریکلا" to "baareekallaah",
            "ستاره" to "setaareh",
            "خرگوش" to "khargoosh",
            "کوچولو" to "koochooloo",
            "گربه" to "gorbeh",
            "سگ" to "sag",
            "گاو" to "gaav",
            "گوسفند" to "goosfand",
            "پرنده" to "parandeh",
            "شیر" to "sheer",
            "مامان" to "maamaan",
            "بابا" to "baabaa",
            "توپ" to "toop",
            "ماشین" to "maasheen",
            "قطار" to "ghataar",
            "خانه" to "khaaneh",
            "باران" to "baaraan",
            "آب" to "aab",
            "نان" to "naan",
            "غذا" to "ghazaa",
            "دست" to "dast",
            "پا" to "paa",
            "چشم" to "cheshm",
            "بینی" to "beenee",
            "کجاست" to "kojaast",
            "لمس کن" to "lams kon",
            "بگو" to "bego",
            "باغ" to "baagh",
            "داستان" to "daastaan",
            "تموم شد" to "tamoom shod",
            "میو میو" to "mee yoo mee yoo",
            "هاپ هاپ" to "haap haap",
            "جیک جیک" to "jeek jeek",
            "شُر شُر" to "shor shor",
            "بوق بوق" to "boogh boogh",
            "دینگ دانگ" to "deeng daang"
        )
        for ((fa, ph) in replacements) {
            output = output.replace(fa, " $ph ")
        }
        // Strip remaining Persian characters if any couldn't be mapped so non-Persian TTS speaks cleanly
        val latinOnly = output
            .replace(Regex("[^a-zA-Z0-9.,!? ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (latinOnly.length >= 2) latinOnly else "Aafareen!"
    }
}
