package com.example.engine.frontend

import java.util.Locale

object TextNormalizer {

    private val idOnes = arrayOf(
        "", "satu", "dua", "tiga", "empat", "lima",
        "enam", "tujuh", "delapan", "sembilan", "sepuluh", "sebelas",
    )

    fun idNumToWords(n: Long): String {
        if (n < 0L) return "minus " + idNumToWords(-n)
        if (n == 0L) return "nol"
        if (n < 12L) return idOnes[n.toInt()]
        if (n < 20L) return "${idNumToWords(n - 10L)} belas"
        if (n < 100L) {
            val tens = (n / 10L).toInt()
            val rem = n % 10L
            return buildString {
                append(idOnes[tens]).append(" puluh")
                if (rem > 0L) append(' ').append(idNumToWords(rem))
            }.trim()
        }
        if (n < 200L) {
            val rem = n - 100L
            return ("seratus" + if (rem > 0L) " ${idNumToWords(rem)}" else "").trim()
        }
        if (n < 1000L) {
            val hundreds = (n / 100L).toInt()
            val rem = n % 100L
            return ("${idOnes[hundreds]} ratus" + if (rem > 0L) " ${idNumToWords(rem)}" else "").trim()
        }
        if (n < 2000L) {
            val rem = n - 1000L
            return ("seribu" + if (rem > 0L) " ${idNumToWords(rem)}" else "").trim()
        }
        if (n < 1_000_000L) {
            val thousands = n / 1000L
            val rem = n % 1000L
            return ("${idNumToWords(thousands)} ribu" + if (rem > 0L) " ${idNumToWords(rem)}" else "").trim()
        }
        if (n < 1_000_000_000L) {
            val millions = n / 1_000_000L
            val rem = n % 1_000_000L
            return ("${idNumToWords(millions)} juta" + if (rem > 0L) " ${idNumToWords(rem)}" else "").trim()
        }
        if (n < 1_000_000_000_000L) {
            val billions = n / 1_000_000_000L
            val rem = n % 1_000_000_000L
            return ("${idNumToWords(billions)} miliar" + if (rem > 0L) " ${idNumToWords(rem)}" else "").trim()
        }
        val trillions = n / 1_000_000_000_000L
        val rem = n % 1_000_000_000_000L
        return ("${idNumToWords(trillions)} triliun" + if (rem > 0L) " ${idNumToWords(rem)}" else "").trim()
    }

    private val idAcronymMap: Map<String, String> = mapOf(
        "ISBN" to "i es be en",
        "QRCBN" to "kiu ar ce be en",
        "HAKI" to "haki",
        "CV" to "ceve",
        "SSO" to "es es o",
        "HRMS" to "ha er em es",
        "WA" to "watsap",
        "AI" to "e ai",
        "API" to "a pe i",
        "OTP" to "o te pe",
        "QR" to "kiu ar",
        "QRIS" to "kris",
        "PDF" to "pe de ef",
        "URL" to "yu ar el",
        "UI" to "yu ai",
        "UX" to "yu eks",
        "SMS" to "es em es",
        "WIB" to "we i be",
        "WITA" to "wita",
        "WIT" to "wit",
        "PT" to "pe te",
        "IDR" to "i de er",
        "USD" to "yu es de",
        "TTS" to "te te es",
        "CPU" to "si pi yu",
        "GPU" to "ji pi yu",
        "RAM" to "ram",
        "OS" to "o es",
        "OOM" to "o o em",
    )

    private val idAcronymRegex = Regex(
        "\\b(" + idAcronymMap.keys.sortedByDescending { it.length }.joinToString("|") + ")\\b"
    )

    private val idLoanwordMap: Map<String, String> = mapOf(
        "admin" to "ad min",
        "basic" to "besik",
        "cover" to "kafer",
        "layout" to "le-aut",
        "detail" to "di tel",
        "detailnya" to "di tel nya",
        "whatsapp" to "watsap",
        "dashboard" to "dasbor",
        "template" to "templet",
        "tenant" to "tenan",
        "login" to "log in",
        "logout" to "log aut",
        "server" to "serfer",
        "client" to "klaien",
        "browser" to "brauser",
        "update" to "apdet",
        "upload" to "aplod",
        "download" to "daunlod",
        "online" to "onlain",
        "offline" to "oflain",
        "workflow" to "werkflo",
        "workspace" to "werkspes",
        "cloud" to "klaud",
        "cache" to "kes",
        "query" to "kueri",
        "email" to "imel",
        "website" to "websait",
        "invoice" to "invois",
        "e-commerce" to "i komers",
        "ecommerce" to "i komers",
        "password" to "paswerd",
        "support" to "saport",
        "export" to "ekspor",
        "import" to "impor",
        "code" to "kod",
        "mobile" to "mobail",
        "desktop" to "destop",
        "payment" to "pemen",
        "checkout" to "cekaut",
        "upgrade" to "apgred",
        "feature" to "ficer",
        "release" to "rilis",
        "deploy" to "diploi",
        "link" to "ling",
        "click" to "klik",
        "scroll" to "skrol",
        "zoom" to "zum",
        "slide" to "slaid",
        "screen" to "skrin",
        "share" to "ser",
        "streaming" to "striming",
        "subscribe" to "sabskraib",
        "database" to "databeis",
        "frontend" to "front en",
        "backend" to "bek en",
        "raspberry" to "rasberi",
        "sandbox" to "sendboks",
        "repo" to "repo",
        "workaround" to "werk eround",
    )

    private val idLoanwordRegex = Regex(
        "(?<!\\w)(" +
            idLoanwordMap.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) } +
            ")(?!\\w)",
        RegexOption.IGNORE_CASE,
    )

    private val domainIdRegex = Regex("(\\w+)\\.id\\b", RegexOption.IGNORE_CASE)
    private val domainComRegex = Regex("(\\w+)\\.com\\b", RegexOption.IGNORE_CASE)
    private val phoneRegex = Regex(
        "(?<!\\w)\\+62(?:[- ]?\\d){8,14}\\b|\\b08\\d{1,3}(?:[- ]\\d{3,5}){1,3}\\b|\\b08\\d{7,12}\\b"
    )
    private val rupiahRegex = Regex("(?:Rp\\.?|rupiah\\s*)\\s*(\\d[\\d.,]*)", RegexOption.IGNORE_CASE)
    private val versionRegex = Regex("\\bv(\\d+(?:\\.\\d+)+)\\b", RegexOption.IGNORE_CASE)
    private val timeColonRegex = Regex("\\b(\\d{1,2}):(\\d{2})\\b")
    private val timePukulRegex = Regex("(?<=\\bpukul\\s)(\\d{1,2})\\.(\\d{2})\\b", RegexOption.IGNORE_CASE)
    private val timeJamRegex = Regex("(?<=\\bjam\\s)(\\d{1,2})\\.(\\d{2})\\b", RegexOption.IGNORE_CASE)
    private val timeTzRegex = Regex("\\b(\\d{1,2})\\.(\\d{2})(?=\\s*(?:WIB|WITA|WIT)\\b)")
    private val ordinalRegex = Regex("\\bke-(\\d+)\\b", RegexOption.IGNORE_CASE)
    private val percentRegex = Regex("(\\d+(?:,\\d+)?)\\s*%")
    private val negativeRegex = Regex("(?:^|(?<=\\s))-(\\d+(?:,\\d+)?)\\b")
    private val decimalCommaRegex = Regex("\\b(\\d+),(\\d+)\\b")
    private val thousandIntRegex = Regex("\\b\\d{1,3}(?:\\.\\d{3})+\\b")
    private val dotDecimalRegex = Regex("\\b(\\d+)\\.(\\d{1,2})\\b")
    private val plainIntRegex = Regex("\\b\\d+\\b")

    private fun idDigitsToWords(digits: String): String =
        digits.map { c ->
            when {
                c == '0' -> "kosong"
                c.isDigit() -> idOnes[c - '0']
                else -> c.toString()
            }
        }.joinToString(" ")

    private fun expandCommaNum(numStr: String): String {
        if (',' in numStr) {
            val (whole, frac) = numStr.split(',', limit = 2)
            val wholeWords = whole.toLongOrNull()?.let { idNumToWords(it) } ?: whole
            val fracWords = frac.map { c ->
                when {
                    c == '0' -> "nol"
                    c.isDigit() -> idOnes[c - '0']
                    else -> c.toString()
                }
            }.joinToString(" ")
            return "$wholeWords koma $fracWords"
        }
        return numStr.toLongOrNull()?.let { idNumToWords(it) } ?: numStr
    }

    private fun expandTime(hourStr: String, minStr: String): String {
        val hourWords = hourStr.toLongOrNull()?.let { idNumToWords(it) } ?: hourStr
        val minWords = when {
            minStr == "00" -> "nol nol"
            minStr.startsWith("0") -> "nol ${idNumToWords(minStr.substring(1).toLong())}"
            else -> idNumToWords(minStr.toLong())
        }
        return "$hourWords $minWords"
    }

    fun normalizeIdLoanwords(text: String): String {
        var t = domainIdRegex.replace(text) { "${it.groupValues[1]} dot aidi" }
        t = domainComRegex.replace(t) { "${it.groupValues[1]} dot kom" }
        t = idAcronymRegex.replace(t) { idAcronymMap[it.value] ?: it.value }
        t = idLoanwordRegex.replace(t) { idLoanwordMap[it.value.lowercase(Locale.ROOT)] ?: it.value }
        return t
    }

    fun normalizeIdText(text: String): String {
        var t = text.trim()

        t = phoneRegex.replace(t) { m ->
            var raw = m.value.trim()
            var prefix = ""
            if (raw.startsWith("+")) {
                prefix = "plus "
                raw = raw.substring(1).trimStart()
            }
            val groups = raw.split(Regex("[- ]+")).filter { it.isNotEmpty() }
            prefix + groups.joinToString(", ") { idDigitsToWords(it) }
        }

        t = rupiahRegex.replace(t) { m ->
            val clean = m.groupValues[1].replace(".", "").replace(",", "")
            val valLong = clean.toLongOrNull()
            if (valLong != null) "${idNumToWords(valLong)} rupiah" else m.value
        }

        t = versionRegex.replace(t) { m ->
            val parts = m.groupValues[1].split(".")
            "fersi " + parts.joinToString(" titik ") { p ->
                p.toLongOrNull()?.let { idNumToWords(it) } ?: p
            }
        }

        t = timeColonRegex.replace(t) { expandTime(it.groupValues[1], it.groupValues[2]) }
        t = timePukulRegex.replace(t) { expandTime(it.groupValues[1], it.groupValues[2]) }
        t = timeJamRegex.replace(t) { expandTime(it.groupValues[1], it.groupValues[2]) }
        t = timeTzRegex.replace(t) { expandTime(it.groupValues[1], it.groupValues[2]) }

        t = ordinalRegex.replace(t) { m ->
            val n = m.groupValues[1].toLongOrNull() ?: return@replace m.value
            if (n == 1L) "kesatu"
            else {
                val words = idNumToWords(n)
                if (n < 10L) "ke$words" else "ke $words"
            }
        }

        t = percentRegex.replace(t) { "${expandCommaNum(it.groupValues[1])} persen" }
        t = negativeRegex.replace(t) { "minus ${expandCommaNum(it.groupValues[1])}" }

        t = decimalCommaRegex.replace(t) { m ->
            val whole = m.groupValues[1].toLongOrNull() ?: return@replace m.value
            val frac = m.groupValues[2]
            val fWords = frac.map { c ->
                when {
                    c == '0' -> "nol"
                    c.isDigit() -> idOnes[c - '0']
                    else -> c.toString()
                }
            }.joinToString(" ")
            "${idNumToWords(whole)} koma $fWords"
        }

        t = thousandIntRegex.replace(t) { m ->
            val clean = m.value.replace(".", "")
            clean.toLongOrNull()?.let { idNumToWords(it) } ?: m.value
        }

        t = dotDecimalRegex.replace(t) { m ->
            val whole = m.groupValues[1].toLongOrNull() ?: return@replace m.value
            val fWords = m.groupValues[2].map { c ->
                when {
                    c == '0' -> "nol"
                    c.isDigit() -> idOnes[c - '0']
                    else -> c.toString()
                }
            }.joinToString(" ")
            "${idNumToWords(whole)} titik $fWords"
        }

        t = plainIntRegex.replace(t) { m ->
            m.value.toLongOrNull()?.let { idNumToWords(it) } ?: m.value
        }

        t = normalizeIdLoanwords(t)
        return t.replace(Regex("\\s+"), " ").trim()
    }

    private val enOnes = arrayOf(
        "", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
        "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen",
        "seventeen", "eighteen", "nineteen",
    )
    private val enTens = arrayOf(
        "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety",
    )

    fun enNumToWords(n: Long): String {
        if (n < 0L) return "minus ${enNumToWords(-n)}"
        if (n == 0L) return "zero"
        if (n < 20L) return enOnes[n.toInt()]
        if (n < 100L) {
            val t = (n / 10L).toInt()
            val r = (n % 10L).toInt()
            return (enTens[t] + if (r > 0) " ${enOnes[r]}" else "").trim()
        }
        if (n < 1000L) {
            val h = (n / 100L).toInt()
            val r = n % 100L
            return ("${enOnes[h]} hundred" + if (r > 0L) " ${enNumToWords(r)}" else "").trim()
        }
        if (n < 1_000_000L) {
            val th = n / 1000L
            val r = n % 1000L
            return ("${enNumToWords(th)} thousand" + if (r > 0L) " ${enNumToWords(r)}" else "").trim()
        }
        val m = n / 1_000_000L
        val r = n % 1_000_000L
        return ("${enNumToWords(m)} million" + if (r > 0L) " ${enNumToWords(r)}" else "").trim()
    }

    fun normalizeEnText(text: String): String {
        var t = text.trim()
        t = Regex("\\$(\\d[\\d,]*)").replace(t) { m ->
            val clean = m.groupValues[1].replace(",", "")
            clean.toLongOrNull()?.let { "${enNumToWords(it)} dollars" } ?: m.value
        }
        t = Regex("\\b\\d+\\b").replace(t) { m ->
            m.value.toLongOrNull()?.let { enNumToWords(it) } ?: m.value
        }
        return t.replace(Regex("\\s+"), " ").trim()
    }

    fun normalizeText(text: String, lang: String = "id"): String =
        if (lang.lowercase(Locale.ROOT).startsWith("en")) normalizeEnText(text)
        else normalizeIdText(text)

    fun detectLang(text: String): String {
        val words = Regex("\\b[a-zA-Z]+\\b").findAll(text.lowercase(Locale.ROOT))
            .map { it.value }
            .toSet()
        if (words.isEmpty()) return "id"
        val enMarkers = setOf(
            "the", "is", "are", "this", "that", "and", "to", "of", "in", "for",
            "with", "welcome", "good", "morning", "hello", "we", "you", "have", "a", "an",
        )
        val idMarkers = setOf(
            "yang", "dan", "di", "ke", "dari", "ini", "itu", "untuk", "pada", "dengan",
            "adalah", "selamat", "pagi", "hari", "bisa", "akan", "sudah", "tidak", "untuk",
        )
        val enHits = words.intersect(enMarkers).size
        val idHits = words.intersect(idMarkers).size
        return if (enHits > idHits) "en" else "id"
    }
}
