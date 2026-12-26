package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class WordCategory(val titleFa: String) {
    ANIMALS("حیوانات"),
    EVERYDAY("کلمات روزمره"),
    SOUNDS_VEHICLE("وسایل نقلیه"),
    SOUNDS_ENV("صداهای محیطی")
}

enum class SoundEffectType {
    CAT, DOG, COW, SHEEP, BIRD, LION,
    CAR, TRAIN, AIRPLANE, AMBULANCE,
    RAIN, DOORBELL, LAUGH, APPLAUSE,
    POP, STAR_CHIME, CELEBRATION, GENTLE_TRY,
    WORD_PING
}

data class WordItem(
    val id: String,
    val titleFa: String,
    val spokenText: String,
    val repeatPrompt: String,
    val emoji: String,
    val category: WordCategory,
    val soundType: SoundEffectType? = null,
    val cardColorHex: Long,
    val accentColorHex: Long,
    val soundLabelFa: String = "",
    val includeInQuiz: Boolean = true,
    val includeInRepeat: Boolean = true
) {
    val cardColor: Color get() = Color(cardColorHex)
    val accentColor: Color get() = Color(accentColorHex)
}

data class SentenceItem(
    val id: String,
    val fullSentence: String,
    val words: List<String>,
    val emoji: String,
    val hintFa: String,
    val cardColorHex: Long,
    val accentColorHex: Long
) {
    val cardColor: Color get() = Color(cardColorHex)
    val accentColor: Color get() = Color(accentColorHex)
}

data class StoryOption(
    val id: String,
    val labelFa: String,
    val emoji: String,
    val isCorrect: Boolean,
    val responseFa: String
)

data class StoryStep(
    val id: String,
    val narrationFa: String,
    val sceneEmoji: String,
    val secondaryEmoji: String,
    val promptFa: String,
    val targetWordToSay: String,
    val options: List<StoryOption>,
    val skyColorTop: Long,
    val skyColorBottom: Long
)

data class StoryItem(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val coverEmoji: String,
    val cardColorHex: Long,
    val steps: List<StoryStep>
)

data class StickerReward(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val emoji: String,
    val requiredStars: Int,
    val bgColorHex: Long
)

object AppCatalog {
    val encouragingPhrases = listOf(
        "آفرین! عالی گفتی دوست کوچولو!",
        "هورا! چه صدای قشنگی داری!",
        "باریکلا! یه ستاره خوشگل گرفتی!",
        "وای چه باهوشی! آفرین به تو!",
        "دمت گرم کوچولوی مهربون!",
        "خیلی خوب تلاش کردی! آفرین!"
    )

    val gentleRetryPhrases = listOf(
        "یه بار دیگه امتحان کن، تو می‌تونی!",
        "نزدیک بود! دوباره با هم بگیم.",
        "آفرین که تلاش کردی! حالا یکی دیگه انتخاب کن."
    )

    // 1. Animals (6 required: cat, dog, cow, sheep, bird, lion)
    val animals = listOf(
        WordItem(
            id = "cat",
            titleFa = "گربه",
            spokenText = "این گربه است. گربه می‌گوید میو میو!",
            repeatPrompt = "حالا تو بگو: گربه!",
            emoji = "🐱",
            category = WordCategory.ANIMALS,
            soundType = SoundEffectType.CAT,
            cardColorHex = 0xFFFFE6D0,
            accentColorHex = 0xFFFF8C42,
            soundLabelFa = "میو میو"
        ),
        WordItem(
            id = "dog",
            titleFa = "سگ",
            spokenText = "این سگ است. سگ می‌گوید هاپ هاپ!",
            repeatPrompt = "حالا تو بگو: سگ!",
            emoji = "🐶",
            category = WordCategory.ANIMALS,
            soundType = SoundEffectType.DOG,
            cardColorHex = 0xFFFFF3C7,
            accentColorHex = 0xFFE6A200,
            soundLabelFa = "هاپ هاپ"
        ),
        WordItem(
            id = "cow",
            titleFa = "گاو",
            spokenText = "این گاو است. گاو می‌گوید ما ما!",
            repeatPrompt = "حالا تو بگو: گاو!",
            emoji = "🐮",
            category = WordCategory.ANIMALS,
            soundType = SoundEffectType.COW,
            cardColorHex = 0xFFE3F4EC,
            accentColorHex = 0xFF3CA374,
            soundLabelFa = "ما ما"
        ),
        WordItem(
            id = "sheep",
            titleFa = "گوسفند",
            spokenText = "این گوسفند است. گوسفند می‌گوید بع بع!",
            repeatPrompt = "حالا تو بگو: گوسفند!",
            emoji = "🐑",
            category = WordCategory.ANIMALS,
            soundType = SoundEffectType.SHEEP,
            cardColorHex = 0xFFE8F1FF,
            accentColorHex = 0xFF4A90E2,
            soundLabelFa = "بع بع"
        ),
        WordItem(
            id = "bird",
            titleFa = "پرنده",
            spokenText = "این پرنده است. پرنده می‌گوید جیک جیک!",
            repeatPrompt = "حالا تو بگو: پرنده!",
            emoji = "🐦",
            category = WordCategory.ANIMALS,
            soundType = SoundEffectType.BIRD,
            cardColorHex = 0xFFD9F7FA,
            accentColorHex = 0xFF00ACC1,
            soundLabelFa = "جیک جیک"
        ),
        WordItem(
            id = "lion",
            titleFa = "شیر",
            spokenText = "این شیر است. شیر می‌گوید غُرّ غُرّ!",
            repeatPrompt = "حالا تو بگو: شیر!",
            emoji = "🦁",
            category = WordCategory.ANIMALS,
            soundType = SoundEffectType.LION,
            cardColorHex = 0xFFFFE1DF,
            accentColorHex = 0xFFE85D5D,
            soundLabelFa = "غُرّ غُرّ"
        )
    )

    // 2. Everyday words (all 14 required)
    val everydayWords = listOf(
        WordItem("mama", "مامان", "مامان! من مامان را دوست دارم.", "بگو: مامان!", "👩", WordCategory.EVERYDAY, cardColorHex = 0xFFFFE3EC, accentColorHex = 0xFFEC407A),
        WordItem("baba", "بابا", "بابا! سلام بابای مهربون.", "بگو: بابا!", "👨", WordCategory.EVERYDAY, cardColorHex = 0xFFDDEEFF, accentColorHex = 0xFF2196F3),
        WordItem("water", "آب", "آب! بیا آب بنوشیم.", "بگو: آب!", "💧", WordCategory.EVERYDAY, cardColorHex = 0xFFD9F6FF, accentColorHex = 0xFF039BE5),
        WordItem("milk", "شیر", "شیر! شیر خوشمزه و سفید.", "بگو: شیر!", "🥛", WordCategory.EVERYDAY, cardColorHex = 0xFFF2EEFF, accentColorHex = 0xFF7E57C2),
        WordItem("bread", "نان", "نان! نان گرم و خوشمزه.", "بگو: نان!", "🍞", WordCategory.EVERYDAY, cardColorHex = 0xFFFFECCE, accentColorHex = 0xFFEF8C22),
        WordItem("ball", "توپ", "توپ! این توپ رنگی من است.", "بگو: توپ!", "⚽", WordCategory.EVERYDAY, cardColorHex = 0xFFFFE2DE, accentColorHex = 0xFFFF5252),
        WordItem("car", "ماشین", "ماشین! ماشین می‌گوید بوق بوق!", "بگو: ماشین!", "🚗", WordCategory.EVERYDAY, SoundEffectType.CAR, cardColorHex = 0xFFDCEBFF, accentColorHex = 0xFF3B82F6, soundLabelFa = "بوق بوق"),
        WordItem("home", "خانه", "خانه! این خانه قشنگ ماست.", "بگو: خانه!", "🏠", WordCategory.EVERYDAY, cardColorHex = 0xFFE3F9E5, accentColorHex = 0xFF4CAF50),
        WordItem("hand", "دست", "دست! دست بزنیم هورا!", "بگو: دست!", "✋", WordCategory.EVERYDAY, SoundEffectType.APPLAUSE, cardColorHex = 0xFFFFF1D0, accentColorHex = 0xFFF59E0B),
        WordItem("foot", "پا", "پا! بیا با پاهامون بپریم!", "بگو: پا!", "🦶", WordCategory.EVERYDAY, cardColorHex = 0xFFEFE4FF, accentColorHex = 0xFF8B5CF6),
        WordItem("eye", "چشم", "چشم! چشم‌های قشنگ تو کجاست؟", "بگو: چشم!", "👀", WordCategory.EVERYDAY, cardColorHex = 0xFFDFFAF6, accentColorHex = 0xFF14B8A6),
        WordItem("nose", "بینی", "بینی! بینی کوچولوت رو نشون بده!", "بگو: بینی!", "👃", WordCategory.EVERYDAY, cardColorHex = 0xFFFFE8DF, accentColorHex = 0xFFFB7185),
        WordItem("hello", "سلام", "سلام! سلام دوست خوبم!", "بگو: سلام!", "👋", WordCategory.EVERYDAY, SoundEffectType.STAR_CHIME, cardColorHex = 0xFFE6F8D8, accentColorHex = 0xFF65A30D, includeInQuiz = false),
        WordItem("goodbye", "خداحافظ", "خداحافظ! به امید دیدار!", "بگو: خداحافظ!", "🥰", WordCategory.EVERYDAY, SoundEffectType.STAR_CHIME, cardColorHex = 0xFFFFE5F1, accentColorHex = 0xFFDB2777, includeInQuiz = false)
    )

    // 6. Vehicle & Environmental sounds
    val vehicleSounds = listOf(
        WordItem("snd_car", "ماشین", "صدای ماشین را بشنو! بوق بوق!", "بگو: بوق بوق!", "🚗", WordCategory.SOUNDS_VEHICLE, SoundEffectType.CAR, 0xFFDCEBFF, 0xFF2563EB, "بوق بوق", includeInRepeat = false),
        WordItem("snd_train", "قطار", "صدای قطار! چیک چیک، پوچ پوچ!", "بگو: قطار!", "🚂", WordCategory.SOUNDS_VEHICLE, SoundEffectType.TRAIN, 0xFFE7E2FF, 0xFF6D28D9, "هو هو، چیک چیک", includeInRepeat = false),
        WordItem("snd_plane", "هواپیما", "صدای هواپیما در آسمان! ووووش!", "بگو: هواپیما!", "✈️", WordCategory.SOUNDS_VEHICLE, SoundEffectType.AIRPLANE, 0xFFD9F7FA, 0xFF0891B2, "ووووش", includeInRepeat = false),
        WordItem("snd_ambulance", "آمبولانس", "صدای آمبولانس! آیو آیو!", "بگو: آمبولانس!", "🚑", WordCategory.SOUNDS_VEHICLE, SoundEffectType.AMBULANCE, 0xFFFFE1DF, 0xFFDC2626, "آیو آیو", includeInRepeat = false)
    )

    val envSounds = listOf(
        WordItem("snd_rain", "باران", "صدای باران مهربان! شُر شُر!", "بگو: باران!", "🌧️", WordCategory.SOUNDS_ENV, SoundEffectType.RAIN, 0xFFE0F2FE, 0xFF0284C7, "شُر شُر", includeInRepeat = false),
        WordItem("snd_doorbell", "زنگ در", "صدای زنگ در! دینگ دانگ! کی اومده؟", "بگو: دینگ دانگ!", "🔔", WordCategory.SOUNDS_ENV, SoundEffectType.DOORBELL, 0xFFFFF3C4, 0xFFD97706, "دینگ دانگ", includeInRepeat = false),
        WordItem("snd_laugh", "خنده و شادی", "صدای خنده و شادی کودکانه! هاهاها!", "بخند و بگو: شادی!", "😄", WordCategory.SOUNDS_ENV, SoundEffectType.LAUGH, 0xFFFFE4EC, 0xFFE11D48, "هاهاها", includeInRepeat = false),
        WordItem("snd_applause", "تشویق", "صدای دست و تشویق برای تو! آفرین!", "دست بزن و بگو: هورا!", "👏", WordCategory.SOUNDS_ENV, SoundEffectType.APPLAUSE, 0xFFE3F9E5, 0xFF16A34A, "آفرین هورا", includeInRepeat = false)
    )

    val allWords: List<WordItem> = animals + everydayWords + vehicleSounds + envSounds

    val learnableWords: List<WordItem> = animals + everydayWords

    val repeatWords: List<WordItem> = animals + everydayWords

    val quizWords: List<WordItem> = (animals + everydayWords).filter { it.includeInQuiz }

    val soundWords: List<WordItem> = animals + vehicleSounds + envSounds

    // 5. Simple sentences (all 5 required)
    val sentences = listOf(
        SentenceItem(
            id = "sent_water",
            fullSentence = "من آب می‌خواهم.",
            words = listOf("من", "آب", "می‌خواهم."),
            emoji = "💧",
            hintFa = "وقتی تشنه‌ای چه می‌گویی؟",
            cardColorHex = 0xFFD9F6FF,
            accentColorHex = 0xFF0284C7
        ),
        SentenceItem(
            id = "sent_ball",
            fullSentence = "این توپ من است.",
            words = listOf("این", "توپ", "من", "است."),
            emoji = "⚽",
            hintFa = "توپ خوشگلت را نشان بده!",
            cardColorHex = 0xFFFFE6D0,
            accentColorHex = 0xFFFF7A59
        ),
        SentenceItem(
            id = "sent_mama",
            fullSentence = "مامان بیا.",
            words = listOf("مامان", "بیا."),
            emoji = "👩",
            hintFa = "مامان را صدا بزن!",
            cardColorHex = 0xFFFFE3EC,
            accentColorHex = 0xFFEC407A
        ),
        SentenceItem(
            id = "sent_baba",
            fullSentence = "بابا سلام.",
            words = listOf("بابا", "سلام."),
            emoji = "👨",
            hintFa = "به بابا سلام کن!",
            cardColorHex = 0xFFDDEEFF,
            accentColorHex = 0xFF2563EB
        ),
        SentenceItem(
            id = "sent_food",
            fullSentence = "من غذا می‌خورم.",
            words = listOf("من", "غذا", "می‌خورم."),
            emoji = "🍽️",
            hintFa = "موقع ناهار و شام چه می‌گویی؟",
            cardColorHex = 0xFFE3F9E5,
            accentColorHex = 0xFF16A34A
        )
    )

    // 7. Interactive Persian stories
    val stories = listOf(
        StoryItem(
            id = "story_ball",
            titleFa = "توپ قرمز خرگوش",
            subtitleFa = "پیدا کردن توپ در باغ شاد",
            coverEmoji = "⚽",
            cardColorHex = 0xFFFFE6D0,
            steps = listOf(
                StoryStep(
                    id = "s1_1",
                    narrationFa = "یک روز آفتابی، خرگوش کوچولو به باغ رفت. او می‌خواست با توپ قرمزش بازی کند!",
                    sceneEmoji = "🐰",
                    secondaryEmoji = "⚽",
                    promptFa = "توپ کجاست؟ آن را لمس کن!",
                    targetWordToSay = "توپ",
                    options = listOf(
                        StoryOption("o1", "توپ", "⚽", true, "آفرین! توپ قرمز را پیدا کردی!"),
                        StoryOption("o2", "خانه", "🏠", false, "این خانه است. توپ گرد و قرمز را لمس کن!")
                    ),
                    skyColorTop = 0xFFBDE0FE,
                    skyColorBottom = 0xFFE8F8DC
                ),
                StoryStep(
                    id = "s1_2",
                    narrationFa = "توپ قل خورد و پیش یک گربه کوچولو رفت. گربه گفت: میو میو! سلام خرگوش!",
                    sceneEmoji = "🐱",
                    secondaryEmoji = "⚽",
                    promptFa = "دوست جدید خرگوش کیست؟",
                    targetWordToSay = "گربه",
                    options = listOf(
                        StoryOption("o1", "گربه", "🐱", true, "هورا! گربه کوچولو می‌گوید میو میو!"),
                        StoryOption("o2", "ماشین", "🚗", false, "گربه کوچولو پشمالو است و می‌گوید میو میو!")
                    ),
                    skyColorTop = 0xFFFFE8CC,
                    skyColorBottom = 0xFFFFF8EE
                ),
                StoryStep(
                    id = "s1_3",
                    narrationFa = "خرگوش و گربه کلی بازی کردند و خندیدند. حالا خرگوش تشنه شده!",
                    sceneEmoji = "🐰",
                    secondaryEmoji = "💧",
                    promptFa = "به خرگوش چه بدهیم؟",
                    targetWordToSay = "آب",
                    options = listOf(
                        StoryOption("o1", "آب", "💧", true, "آفرین! بگو: من آب می‌خواهم!"),
                        StoryOption("o2", "کلاه", "🎩", false, "خرگوش تشنه است! آب را انتخاب کن.")
                    ),
                    skyColorTop = 0xFFD0F4DE,
                    skyColorBottom = 0xFFEAF9FF
                )
            )
        ),
        StoryItem(
            id = "story_morning",
            titleFa = "صبحانه با مامان",
            subtitleFa = "یک صبح خوشمزه و پر از لبخند",
            coverEmoji = "🥛",
            cardColorHex = 0xFFFFE3EC,
            steps = listOf(
                StoryStep(
                    id = "s2_1",
                    narrationFa = "صبح شد! خورشید خانم سلام کرد. خرگوش چشم‌هایش را باز کرد.",
                    sceneEmoji = "🌞",
                    secondaryEmoji = "🐰",
                    promptFa = "به مامان چه بگوییم؟",
                    targetWordToSay = "سلام",
                    options = listOf(
                        StoryOption("o1", "سلام مامان", "👋", true, "آفرین! مامان از سلام تو خیلی خوشحال شد!"),
                        StoryOption("o2", "کفش", "👟", false, "صبح که بیدار می‌شویم با دست می‌گوییم سلام!")
                    ),
                    skyColorTop = 0xFFFFE5B4,
                    skyColorBottom = 0xFFFFF9E6
                ),
                StoryStep(
                    id = "s2_2",
                    narrationFa = "مامان روی میز صبحانه گذاشت. خرگوش خیلی گرسنه است!",
                    sceneEmoji = "🍞",
                    secondaryEmoji = "🥛",
                    promptFa = "شیر خوشمزه را پیدا کن!",
                    targetWordToSay = "شیر",
                    options = listOf(
                        StoryOption("o1", "شیر", "🥛", true, "عالی! شیر سفید و مقوی! نوش جان!"),
                        StoryOption("o2", "توپ", "⚽", false, "توپ مال بازی است! لیوان شیر را لمس کن.")
                    ),
                    skyColorTop = 0xFFFFD6E0,
                    skyColorBottom = 0xFFFFF4F6
                ),
                StoryStep(
                    id = "s2_3",
                    narrationFa = "بابا از در آمد! دینگ دانگ! خرگوش دست تکان داد و گفت: بابا سلام!",
                    sceneEmoji = "👨",
                    secondaryEmoji = "🥰",
                    promptFa = "بابای مهربان را لمس کن!",
                    targetWordToSay = "بابا",
                    options = listOf(
                        StoryOption("o1", "بابا", "👨", true, "هورا! بگو: بابا سلام!"),
                        StoryOption("o2", "پرنده", "🐦", false, "بیا بابا را پیدا کنیم!")
                    ),
                    skyColorTop = 0xFFDDEEFF,
                    skyColorBottom = 0xFFF5FAFF
                )
            )
        ),
        StoryItem(
            id = "story_rain",
            titleFa = "باران مهربان در پارک",
            subtitleFa = "شنیدن صداهای قشنگ طبیعت",
            coverEmoji = "🌈",
            cardColorHex = 0xFFD9F6FF,
            steps = listOf(
                StoryStep(
                    id = "s3_1",
                    narrationFa = "یک ابر کوچک آمد و باران بارید! شُر شُر! گل‌ها خوشحال شدند.",
                    sceneEmoji = "🌧️",
                    secondaryEmoji = "🌸",
                    promptFa = "ابر بارانی را لمس کن!",
                    targetWordToSay = "باران",
                    options = listOf(
                        StoryOption("o1", "باران", "🌧️", true, "آفرین! باران می‌گوید شُر شُر!"),
                        StoryOption("o2", "نان", "🍞", false, "ابر بارانی آبی‌رنگ را لمس کن!")
                    ),
                    skyColorTop = 0xFFCBE8FF,
                    skyColorBottom = 0xFFEAF7FF
                ),
                StoryStep(
                    id = "s3_2",
                    narrationFa = "روی شاخه درخت یک پرنده آبی نشست و خواند: جیک جیک!",
                    sceneEmoji = "🐦",
                    secondaryEmoji = "🌳",
                    promptFa = "پرنده کوچک کجاست؟",
                    targetWordToSay = "پرنده",
                    options = listOf(
                        StoryOption("o1", "پرنده", "🐦", true, "باریکلا! پرنده می‌گوید جیک جیک!"),
                        StoryOption("o2", "گاو", "🐮", false, "پرنده کوچولوی آبی را لمس کن!")
                    ),
                    skyColorTop = 0xFFD4F8F2,
                    skyColorBottom = 0xFFEFFCF9
                ),
                StoryStep(
                    id = "s3_3",
                    narrationFa = "باران تمام شد و رنگین‌کمان قشنگ در آسمان ظاهر شد! وقت برگشت به خانه است.",
                    sceneEmoji = "🌈",
                    secondaryEmoji = "🏠",
                    promptFa = "خانه قشنگ خرگوش کجاست؟",
                    targetWordToSay = "خانه",
                    options = listOf(
                        StoryOption("o1", "خانه", "🏠", true, "هورا! داستان تمام شد! آفرین دوست خوبم!"),
                        StoryOption("o2", "قطار", "🚂", false, "بیا به خانه قشنگ خرگوش برگردیم!")
                    ),
                    skyColorTop = 0xFFFFE6F2,
                    skyColorBottom = 0xFFE6F9E8
                )
            )
        )
    )

    // 8. Stickers / Cartoon Awards
    val stickers = listOf(
        StickerReward("stk_welcome", "ستاره سلام", "شروع اولین بازی با خرگوش", "🌟", 1, 0xFFFFF3C4),
        StickerReward("stk_cat_friend", "دوست حیوانات", "کسب ۵ ستاره در بازی‌ها", "🐱", 5, 0xFFFFE6D0),
        StickerReward("stk_speaker", "سخنگوی کوچولو", "کسب ۱۰ ستاره شاد", "🎤", 10, 0xFFD9F7FA),
        StickerReward("stk_genius", "کشف‌کننده باهوش", "کسب ۱۸ ستاره رنگی", "🏆", 18, 0xFFE8F5E9),
        StickerReward("stk_story", "قهرمان قصه‌ها", "کسب ۲۸ ستاره درخشان", "👑", 28, 0xFFF3E5F5),
        StickerReward("stk_superstar", "سوپراستار خرگوش", "کسب ۴۰ ستاره طلایی", "🦄", 40, 0xFFFFE4EC)
    )
}
