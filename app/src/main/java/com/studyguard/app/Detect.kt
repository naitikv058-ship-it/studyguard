package com.studyguard.app

/** वीडियो के टाइटल/चैनल के शब्दों से पहचानो: पढ़ाई का है, मनोरंजन का है, या पता नहीं। */
object Detect {
    enum class Verdict { STUDY, ENTERTAINMENT, UNKNOWN }

    private val study = listOf(
        "lecture", "class", "chapter", "physics", "chemistry", "maths", "math", "mathematics", "biology",
        "ncert", "jee", "neet", "board", "exam", "revision", "notes", "tutorial", "syllabus", "formula",
        "numerical", "derivation", "one shot", "oneshot", "important questions", "pyq", "previous year",
        "algebra", "trigonometry", "calculus", "geometry", "history", "geography", "civics", "economics",
        "science", "grammar", "sanskrit", "accountancy", "business studies", "organic", "inorganic",
        "mechanics", "genetics", "study", "lesson", "sample paper", "physics wallah", "unacademy",
        "vedantu", "khan academy", "byju", "doubtnut", "upsc", "ssc", "cbse", "icse", "gk", "current affairs",
        "पढ़ाई", "पढाई", "अध्याय", "कक्षा", "क्लास", "भौतिक", "रसायन", "गणित", "जीव", "विज्ञान", "इतिहास",
        "भूगोल", "व्याकरण", "परीक्षा", "बोर्ड", "नोट्स", "लेक्चर", "संपूर्ण", "सम्पूर्ण", "पाठ"
    )

    private val fun_ = listOf(
        "song", "music video", "official video", "comedy", "funny", "prank", "roast", "vlog", "reaction",
        "trailer", "movie", "web series", "gameplay", "gaming", "bgmi", "free fire", "minecraft", "horror",
        "scary", "bhoot", "viral", "meme", "dance", "remix", "tiktok", "ipl", "cricket", "highlights",
        "bigg boss", "serial", "cartoon", "anime", "mrbeast", "carryminati", "romantic", "love story",
        "गाना", "गाने", "कॉमेडी", "फिल्म", "मूवी", "डरावनी", "भूतिया", "ट्रेलर", "वायरल"
    )

    private fun norm(s: String): String =
        " " + s.lowercase().replace(Regex("[^\\p{L}\\p{M}\\p{N}]+"), " ") + " "

    private fun hit(n: String, words: List<String>): Boolean =
        words.any { n.contains(" " + norm(it).trim()) }

    fun verdict(text: String, extraStudy: List<String>): Verdict {
        val n = norm(text)
        val s = hit(n, study) || hit(n, extraStudy)
        val e = hit(n, fun_)
        return when {
            s -> Verdict.STUDY
            e -> Verdict.ENTERTAINMENT
            else -> Verdict.UNKNOWN
        }
    }
}
