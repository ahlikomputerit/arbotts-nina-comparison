package com.example.engine.frontend

import java.text.Normalizer
import java.util.Locale

object Phonemizer {

    const val PAD_ID = 0L
    const val BOS_ID = 1L
    const val EOS_ID = 2L

    private val enBasicMap: Map<String, String> = mapOf(
        "the" to "ðə", "is" to "ɪz", "are" to "ɑːr", "was" to "wʌz", "were" to "wɜːr",
        "and" to "ænd", "to" to "tuː", "of" to "ʌv", "in" to "ɪn", "that" to "ðæt",
        "it" to "ɪt", "for" to "fɔːr", "on" to "ɑːn", "with" to "wɪð", "as" to "æz",
        "at" to "æt", "by" to "baɪ", "this" to "ðɪs", "from" to "frʌm", "have" to "hæv",
        "has" to "hæz", "had" to "hæd", "we" to "wiː", "you" to "juː", "your" to "jʊr",
        "they" to "ðeɪ", "he" to "hiː", "she" to "ʃiː", "good" to "ɡʊd", "morning" to "mɔːrnɪŋ",
        "welcome" to "wɛlkəm", "wonderful" to "wʌndərfəl", "productive" to "prədʌktɪv",
        "day" to "deɪ", "hello" to "həloʊ", "world" to "wɜːrld", "fast" to "fæst",
        "speech" to "spiːtʃ", "clear" to "klɪr", "natural" to "nætʃərəl",
        "intelligence" to "ɪntɛlɪdʒəns", "artificial" to "ɑːrtɪfɪʃəl", "model" to "mɑːdəl",
        "breaking" to "breɪkɪŋ", "news" to "nuːz", "global" to "ɡloʊbəl", "tech" to "tɛk",
        "markets" to "mɑːrkɪts", "showed" to "ʃoʊd", "positive" to "pɑːzətɪv",
        "momentum" to "moʊmɛntəm", "today" to "tədeɪ", "following" to "fɑːloʊɪŋ",
        "latest" to "leɪtəst", "report" to "rɪpɔːrt", "certainly" to "sɜːrtənli",
        "scheduled" to "skɛdʒuːld", "team" to "tiːm", "meeting" to "miːtɪŋ",
        "tomorrow" to "təmɑːroʊ", "nine" to "naɪn", "old" to "oʊld", "oak" to "oʊk",
        "tree" to "triː", "stood" to "stʊd", "quietly" to "kwaɪətli", "edge" to "ɛdʒ",
        "forest" to "fɔːrəst", "watching" to "wɑːtʃɪŋ", "generations" to "dʒɛnəreɪʃənz",
        "pass" to "pæs", "test" to "tɛst", "audio" to "ɔːdioʊ", "voice" to "vɔɪs",
        "text" to "tɛkst", "running" to "rʌnɪŋ", "device" to "dɪvaɪs",
    )

    fun wordToIdIpa(word: String): String {
        var w = IndonesianLexicon.resolvePepet(word)
        if (w.endsWith("k") && w.length > 2) {
            w = w.dropLast(1) + "ʔ"
        }
        w = w.replace("ng", "ŋ")
            .replace("ny", "ɲ")
            .replace("sy", "ʃ")
            .replace("kh", "x")
            .replace("ai", "aj")
            .replace("au", "aw")
            .replace("oi", "oj")

        val out = StringBuilder(w.length + 2)
        for (ch in w) {
            when (ch) {
                'c' -> out.append("tʃ")
                'j' -> out.append("dʒ")
                'y' -> out.append('j')
                'g' -> out.append('ɡ')
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    private fun enWordToFallbackIpa(word: String): String {
        val clean = word.lowercase(Locale.ROOT)
        enBasicMap[clean]?.let { return it }

        var w = clean
        w = w.replace("tion", "ʃən")
            .replace("sion", "ʒən")
            .replace("ch", "tʃ")
            .replace("sh", "ʃ")
            .replace("th", "θ")
            .replace("ng", "ŋ")
            .replace("ee", "iː")
            .replace("oo", "uː")
            .replace("ai", "eɪ")
            .replace("ay", "eɪ")
            .replace("ou", "aʊ")
            .replace("ow", "oʊ")
            .replace("qu", "kw")
            .replace("ph", "f")
            .replace("ck", "k")
        if (w.endsWith("e") && w.length > 3 && w[w.length - 2] !in "aeiou") {
            w = w.dropLast(1)
        }
        val sb = StringBuilder(w.length)
        for (ch in w) {
            when (ch) {
                'c' -> sb.append('k')
                'j' -> sb.append("dʒ")
                'y' -> sb.append('i')
                'g' -> sb.append('ɡ')
                'r' -> sb.append('ɹ')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun textToParadeeIpa(text: String, lang: String = "id"): String {
        val targetLang = if (lang.equals("auto", ignoreCase = true)) {
            TextNormalizer.detectLang(text)
        } else {
            lang.lowercase(Locale.ROOT)
        }
        val cleaned = text.replace(Regex("[\\r\\n\\t]+"), " ").replace(Regex("\\s+"), " ").trim()
        if (cleaned.isEmpty()) return ""

        val normalized = TextNormalizer.normalizeText(cleaned, targetLang)
        val tokens = Regex("[\\p{L}\\p{N}_']+|[.,!?;:\\-—–]").findAll(normalized).map { it.value }.toList()
        val out = tokens.map { tok ->
            if (tok.matches(Regex("[.,!?;:\\-—–]"))) {
                tok
            } else if (targetLang.startsWith("en")) {
                enWordToFallbackIpa(tok)
            } else {
                wordToIdIpa(tok)
            }
        }
        return out.joinToString(" ").replace(Regex("\\s+([.,!?;:\\-—–])"), "$1")
    }

    fun textToParadeeTokens(
        text: String,
        vocab: Map<String, Int>,
        lang: String = "id",
    ): Pair<LongArray, String> {
        val ipa = textToParadeeIpa(text, lang)
        val tokens = ArrayList<Long>(ipa.length + 2)
        tokens.add(0L)
        for (ch in ipa) {
            val id = vocab[ch.toString()]
            if (id != null) tokens.add(id.toLong())
        }
        tokens.add(0L)
        return tokens.toLongArray() to ipa
    }

    private fun addPenultimateStress(ipaWord: String): String {
        val vowels = setOf('a', 'i', 'u', 'e', 'o', 'ə', 'ɛ', 'ɔ', 'ɪ', 'ʊ')
        val vowelPositions = ipaWord.indices.filter { ipaWord[it] in vowels }
        if (vowelPositions.isEmpty()) return ipaWord
        val targetVowelIdx = if (vowelPositions.size >= 2) {
            vowelPositions[vowelPositions.size - 2]
        } else {
            vowelPositions[0]
        }
        val onsetStart = if (targetVowelIdx > 0 && ipaWord[targetVowelIdx - 1] !in vowels) {
            targetVowelIdx - 1
        } else {
            targetVowelIdx
        }
        return ipaWord.substring(0, onsetStart) + "ˈ" + ipaWord.substring(onsetStart)
    }

    private fun wordToVitsIdIpa(rawWord: String): String {
        val wClean = rawWord.replace(Regex("^[^\\p{L}\\p{N}_]+|[^\\p{L}\\p{N}_]+$"), "")
        if (wClean.isEmpty()) return rawWord
        var ipa = wordToIdIpa(wClean)
        // Map VITS e-taling to ɛ unless word-final open 'e'
        ipa = ipa.replace('e', 'ɛ')
        ipa = addPenultimateStress(ipa)
        // Replace affricate tʃ -> ç/tʃ representation and apply lexicon rules
        ipa = IndonesianLexicon.resolveIndonesianPhonemes(wClean, ipa)
        return rawWord.replace(wClean, ipa, ignoreCase = true)
    }

    fun textToVitsPhonemeIds(
        text: String,
        idMap: Map<String, Int>,
        lang: String = "id",
    ): Pair<LongArray, String> {
        val targetLang = if (lang.equals("auto", ignoreCase = true)) {
            TextNormalizer.detectLang(text)
        } else {
            lang.lowercase(Locale.ROOT)
        }
        val clean = text.trim()
        if (clean.isEmpty()) return LongArray(0) to ""

        val words = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val ipaWords = words.map { w ->
            if (targetLang.startsWith("en")) {
                val punctMatch = Regex("^([\\p{L}\\p{N}_'-]+)([.,!?;:]*)$").find(w)
                if (punctMatch != null) {
                    val base = enWordToFallbackIpa(punctMatch.groupValues[1])
                    addPenultimateStress(base) + punctMatch.groupValues[2]
                } else {
                    enWordToFallbackIpa(w)
                }
            } else {
                val punctMatch = Regex("^([\\p{L}\\p{N}_'-]+)([.,!?;:]*)$").find(w)
                if (punctMatch != null) {
                    wordToVitsIdIpa(punctMatch.groupValues[1]) + punctMatch.groupValues[2]
                } else {
                    wordToVitsIdIpa(w)
                }
            }
        }
        val rawPhon = ipaWords.joinToString(" ")
        val nfd = Normalizer.normalize(rawPhon, Normalizer.Form.NFD)

        val ids = ArrayList<Long>(nfd.length * 2 + 4)
        ids.add(BOS_ID)
        ids.add(PAD_ID)
        for (ch in nfd) {
            val pid = idMap[ch.toString()]
            if (pid != null) {
                ids.add(pid.toLong())
                ids.add(PAD_ID)
            }
        }
        ids.add(EOS_ID)
        return ids.toLongArray() to rawPhon
    }
}
