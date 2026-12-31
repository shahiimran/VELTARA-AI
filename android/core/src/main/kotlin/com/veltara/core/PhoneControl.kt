package com.veltara.core

/** One user request. Every command acts once, except [PhoneCommand.Repeat], which is time-bounded. */
sealed interface PhoneCommand {
    data class OpenApp(val name: String) : PhoneCommand
    data class Tap(val label: String) : PhoneCommand
    data class Type(val text: String) : PhoneCommand
    data class Scroll(val down: Boolean) : PhoneCommand
    data object Back : PhoneCommand
    data object Home : PhoneCommand
    data object Recents : PhoneCommand
    data object Stop : PhoneCommand

    /**
     * Keep scrolling until the user stops it or [maxMinutes] pass. [app] is opened first when named,
     * then [section] (Reels, Shorts) is pressed. It only scrolls: nothing else is ever repeated.
     */
    data class Repeat(
        val app: String? = null,
        val section: String? = null,
        val intervalSeconds: Int = 8,
        val maxMinutes: Int = 10,
    ) : PhoneCommand
}

private fun words(text: String) =
    text.lowercase().split(Regex("[^\\p{L}\\p{M}\\p{N}]+")).filter { it.isNotEmpty() }

/** Fixed Bangla / Banglish / English grammar. Anything unclear returns null and nothing happens. */
object PhoneCommandParser {
    private val fixed: List<Pair<PhoneCommand, List<String>>> = listOf(
        PhoneCommand.Stop to listOf("stop", "থামো", "থামাও", "থাম", "thamo", "বাতিল", "cancel"),
        PhoneCommand.Back to listOf(
            "back", "go back", "পিছনে যাও", "পেছনে যাও", "পিছনে", "ফিরে যাও", "ব্যাক", "ব্যাক করো",
            "pichone jao", "pechone jao", "fire jao", "back koro",
        ),
        PhoneCommand.Home to listOf("home", "go home", "go to home", "হোম", "হোমে যাও", "হোম এ যাও", "home e jao", "home jao"),
        PhoneCommand.Recents to listOf("recent apps", "recents", "সাম্প্রতিক app", "রিসেন্ট অ্যাপ", "recent app dekhao"),
        PhoneCommand.Scroll(true) to listOf(
            "scroll down", "down", "নিচে যাও", "নিচে নামো", "নিচে স্ক্রল করো", "স্ক্রল ডাউন", "নিচে",
            "niche jao", "niche scroll koro", "niche namo",
        ),
        PhoneCommand.Scroll(false) to listOf(
            "scroll up", "up", "উপরে যাও", "ওপরে যাও", "উপরে স্ক্রল করো", "স্ক্রল আপ", "উপরে",
            "upore jao", "opore jao", "upore scroll koro",
        ),
    )

    // Verb before the object (English) and after it (Bangla, Banglish).
    private val openBefore = listOf("open", "launch", "start")
    private val openAfter = listOf("open koro", "on koro", "চালু করো", "চালু কর", "ওপেন করো", "ওপেন", "খোলো", "খুলো", "খুলুন", "খোল", "kholo", "khulo", "chalu koro")
    private val tapBefore = listOf("tap on", "tap", "click on", "click", "press")
    private val tapAfter = listOf(
        "তে ক্লিক করো", "এ ক্লিক করো", "ে ক্লিক করো", "ক্লিক করো", "ক্লিক", "চাপ দাও", "চাপো", "টিপো", "ট্যাপ করো",
        "e click koro", "te click koro", "click koro", "tap koro", "chapo", "chap dao", "tipo",
    )
    private val typeBefore = listOf("type", "write", "লেখো", "লিখো", "likho", "lekho")
    private val typeAfter = listOf("লেখো", "লিখো", "টাইপ করো", "type koro", "likho", "lekho")

    fun parse(transcript: String): PhoneCommand? {
        val clean = transcript.trim().trimEnd('.', '।', '?', '!').trim()
        val spoken = words(clean)
        if (spoken.isEmpty()) return null
        fixed.firstOrNull { (_, phrases) -> phrases.any { words(it) == spoken } }?.let { return it.first }

        // Typed text keeps the user's own spelling and punctuation.
        after(clean, typeBefore)?.let { return PhoneCommand.Type(it) }
        before(clean, typeAfter)?.let { return PhoneCommand.Type(it) }
        RepeatParser.parse(clean)?.let { return it }
        if (spoken.size > 8) return null
        (after(clean, openBefore) ?: before(clean, openAfter))?.let { return PhoneCommand.OpenApp(it) }
        (after(clean, tapBefore) ?: before(clean, tapAfter))?.let { return PhoneCommand.Tap(it) }
        return null
    }

    private fun after(text: String, verbs: List<String>): String? = verbs.firstNotNullOfOrNull { verb ->
        if (text.startsWith("$verb ", ignoreCase = true)) text.substring(verb.length + 1).trim().ifEmpty { null } else null
    }

    private fun before(text: String, verbs: List<String>): String? = verbs.firstNotNullOfOrNull { verb ->
        if (text.endsWith(" $verb", ignoreCase = true)) text.dropLast(verb.length + 1).trim().ifEmpty { null } else null
    }
}

/** Picks which on-screen label or app name the user meant. */
object LabelMatcher {
    // Recognizers return Bangla script for English names.
    private val aliases = mapOf(
        "ইউটিউব" to "youtube", "হোয়াটসঅ্যাপ" to "whatsapp", "ফেসবুক" to "facebook", "মেসেঞ্জার" to "messenger",
        "ক্রোম" to "chrome", "ক্যামেরা" to "camera", "গ্যালারি" to "gallery", "সেটিংস" to "settings",
        "টেলিগ্রাম" to "telegram", "টিকটক" to "tiktok", "ম্যাপ" to "maps", "ক্যালকুলেটর" to "calculator",
        "ঘড়ি" to "clock", "প্লে স্টোর" to "play store", "জিমেইল" to "gmail", "ফোন" to "phone", "ভেলটারা" to "veltara",
        "সার্চ" to "search", "সেন্ড" to "send", "পাঠান" to "send", "প্লে" to "play", "পজ" to "pause",
        "নেক্সট" to "next", "লাইক" to "like", "সাবস্ক্রাইব" to "subscribe", "সেভ" to "save",
    )

    sealed interface Match {
        data class Found(val index: Int) : Match
        data object Ambiguous : Match
        data object None : Match
    }

    /** Exact beats "starts with" beats "contains"; a weak match on different labels is refused. */
    fun find(labels: List<String>, query: String): Match {
        val asked = words(query).joinToString(" ")
        if (asked.isEmpty()) return Match.None
        val wanted = listOfNotNull(asked, aliases[asked])
        val normal = labels.map { words(it).joinToString(" ") }
        val scores = normal.map { label ->
            wanted.maxOf { w ->
                when {
                    label == w -> 3
                    w.length >= 2 && label.startsWith("$w ") -> 2
                    w.length >= 3 && " $label ".contains(" $w") -> 1
                    else -> 0
                }
            }
        }
        val best = scores.maxOrNull() ?: 0
        if (best == 0) return Match.None
        val hits = scores.indices.filter { scores[it] == best }
        if (best < 3 && hits.map { normal[it] }.distinct().size > 1) return Match.Ambiguous
        return Match.Found(hits.first())
    }
}

/** "Instagram খুলে Reels scroll করতে থাকো" and the like. */
private object RepeatParser {
    private val untilStopped = listOf(
        "থামাও বলা পর্যন্ত", "থামতে বলা পর্যন্ত", "না বলা পর্যন্ত", "না থামানো পর্যন্ত", "থামানো পর্যন্ত", "বলা পর্যন্ত",
        "thamao bola porjonto", "thamate bola porjonto", "na bola porjonto", "bola porjonto",
        "until i say stop", "till i say stop", "until i stop", "till i stop", "until stopped",
    )
    private val scrollWords = setOf("scroll", "scrolling", "স্ক্রল", "স্ক্রোল")
    private val keepWords = setOf(
        "থাকো", "থাক", "থাকুন", "thako", "thak", "thakun", "keep", "auto", "অটো", "continuously", "বারবার", "barbar",
    )
    private val stopWords = setOf("stop", "off", "বন্ধ", "bondho", "থামো", "থামাও", "thamo", "thamao")
    private val notACommand = setOf(
        "না", "na", "not", "no", "don", "dont", "never", "কেন", "কিভাবে", "কীভাবে", "keno", "kivabe", "how", "why",
        "click", "tap", "press", "ক্লিক", "চাপো", "chapo",
    )
    private val sections = mapOf(
        "reels" to "Reels", "reel" to "Reels", "রিলস" to "Reels", "রিল" to "Reels",
        "shorts" to "Shorts", "short" to "Shorts", "শর্টস" to "Shorts", "শর্ট" to "Shorts",
    )
    private val filler = setOf(
        "খুলে", "খুলো", "খোলো", "khule", "kholo", "khulo", "open", "launch", "start", "ওপেন", "চালু", "chalu", "করে", "করো",
        "করতে", "করুন", "kore", "koro", "korte", "and", "then", "তারপর", "tarpor", "আর", "ar", "ও", "গিয়ে", "giye",
        "এ", "e", "তে", "te", "in", "on", "the", "my", "app", "অ্যাপ", "নিচে", "niche", "down", "please", "প্লিজ",
        "আমার", "amar", "জন্য", "দাও", "every", "for", "পর", "por", "পরপর", "porpor", "একবার", "ekbar", "প্রতি", "ধরে", "dhore",
    )
    private val numberWords = mapOf(
        "দুই" to 2, "তিন" to 3, "চার" to 4, "পাঁচ" to 5, "ছয়" to 6, "সাত" to 7, "আট" to 8, "দশ" to 10,
        "পনেরো" to 15, "বিশ" to 20, "ত্রিশ" to 30,
    )

    private fun number(word: String): Int? =
        numberWords[word] ?: if (word.length <= 4 && word.all { it.isDigit() }) word.fold(0) { n, c -> n * 10 + Character.digit(c, 10) } else null

    fun parse(text: String): PhoneCommand? {
        var spoken = " " + words(text).joinToString(" ") + " "
        if (spoken.trim().split(' ').size > 16) return null
        var until = false
        for (phrase in untilStopped) {
            val target = " ${words(phrase).joinToString(" ")} "
            if (target in spoken) {
                spoken = spoken.replace(target, " ")
                until = true
            }
        }
        val all = spoken.trim().split(' ').filter { it.isNotEmpty() }
        if (all.none { it in scrollWords }) return null
        // "auto scroll বন্ধ করো" must stop, never start.
        if (all.any { it in stopWords }) return PhoneCommand.Stop
        if (all.any { it in notACommand } || !(until || all.any { it in keepWords })) return null

        var interval = 8
        var minutes = 10
        var section: String? = null
        val name = ArrayList<String>()
        var i = 0
        while (i < all.size) {
            val word = all[i]
            val value = number(word)
            val unit = all.getOrNull(i + 1).orEmpty()
            when {
                value != null && (unit.startsWith("সেকেন্ড") || unit.startsWith("sec")) -> {
                    interval = value.coerceIn(3, 60)
                    i++
                }
                value != null && (unit.startsWith("মিনিট") || unit.startsWith("min")) -> {
                    minutes = value.coerceIn(1, 30)
                    i++
                }
                word in sections -> section = sections.getValue(word)
                word !in filler && word !in scrollWords && word !in keepWords -> name += word
            }
            i++
        }
        // Too many unexplained words means this was ordinary talk.
        if (name.size > 3) return null
        return PhoneCommand.Repeat(name.joinToString(" ").ifEmpty { null }, section, interval, minutes)
    }
}

/** When a repeating routine must end. Checked before every step. */
object RoutineGuard {
    private val humanChecks = Regex("captcha|not a robot|verify (that )?you.{0,3}re human|রোবট নন", RegexOption.IGNORE_CASE)

    fun stopReason(
        elapsedMillis: Long,
        maxMinutes: Int,
        startPackage: String,
        frontPackage: String?,
        screen: List<ScreenItem>,
        screenOn: Boolean,
        failures: Int,
    ): String? = when {
        elapsedMillis >= maxMinutes * 60_000L -> "$maxMinutes মিনিট পূর্ণ হয়েছে"
        !screenOn -> "Screen বন্ধ হয়েছে"
        frontPackage == null -> "Screen পড়া যাচ্ছে না"
        frontPackage != startPackage -> "অন্য screen সামনে এসেছে"
        failures >= 3 -> "পরপর তিনবার scroll করা যায়নি"
        screen.any { humanChecks.containsMatchIn(it.text) } -> "মানুষ যাচাইয়ের (CAPTCHA) screen এসেছে"
        else -> ScreenGuard.refusal(startPackage, screen)
    }
}

data class ScreenItem(val text: String, val isPassword: Boolean = false)

/** Limits on what a voice command may do, checked against the screen at the moment of acting. */
object ScreenGuard {
    private val moneyApps = listOf("bkash", "nagad", "com.dbbl", "upay", "bank", "wallet", "paypal", "nbu.paisa", "binance", "payoneer")
    private val grantScreens = listOf("permissioncontroller", "packageinstaller")
    private val secrets = Regex(
        "(?<![\\p{L}])(otp|pin|cvv|password|passcode|one.time (password|code)|verification code|card number)(?![\\p{L}])|ওটিপি|পিন নম্বর|পিন দিন|পাসওয়ার্ড",
        RegexOption.IGNORE_CASE,
    )
    private val consequential = Regex(
        "(?<![\\p{L}])(send|delete|remove|pay|buy|purchase|order|call|post|share|publish|submit|confirm|uninstall|install|" +
            "allow|reset|erase|format|log ?out|sign ?out|transfer|block|report)(?![\\p{L}])|" +
            "পাঠা|মুছ|ডিলিট|কিনুন|অর্ডার|কল করুন|পোস্ট|শেয়ার|আনইনস্টল|ইনস্টল|অনুমতি|টাকা পাঠ|সেন্ড",
        RegexOption.IGNORE_CASE,
    )

    /** A reason to refuse tap, type and scroll here, or null. Back, Home and opening apps stay possible. */
    fun refusal(packageName: String, screen: List<ScreenItem>): String? {
        val app = packageName.lowercase()
        return when {
            moneyApps.any { it in app } -> "টাকার app-এ voice control কাজ করে না"
            grantScreens.any { it in app } -> "Permission বা install-এর screen নিজের হাতে করুন"
            screen.any { it.isPassword } -> "Password field আছে, এই screen নিজের হাতে করুন"
            screen.any { secrets.containsMatchIn(it.text) } -> "PIN, OTP বা password-এর screen নিজের হাতে করুন"
            else -> null
        }
    }

    /** True when pressing something with this label needs a visible yes from the user first. */
    fun needsConfirmation(label: String): Boolean = consequential.containsMatchIn(label)
}
