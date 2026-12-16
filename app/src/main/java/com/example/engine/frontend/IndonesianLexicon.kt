package com.example.engine.frontend

import java.util.Locale

object IndonesianLexicon {

    val openEExceptions: Set<String> = setOf(
        "sate", "tempe", "sore", "kafe", "jahe", "lele", "tante", "kue", "kode",
        "mode", "ide", "tape", "toge", "onde", "bemo", "sate-sate", "tempe-tempe",
    )

    val englishSilentEWords: Set<String> = setOf(
        "website", "invoice", "code", "commerce", "e-commerce",
        "update", "upgrade", "template", "feature", "release",
        "service", "mobile", "online", "offline", "workspace",
        "cache", "share", "slide", "file", "page", "type",
        "drive", "scale", "safe",
    )

    val knownTaling: Set<String> = setOf(
        "bebek", "meja", "sore", "capek", "sate", "tempe", "lele", "tante",
        "nenek", "kakek", "kolega", "model", "modern", "konser", "paket", "tiket",
        "presiden", "hotel", "kafe", "periode", "tema", "teks", "pesta", "desa",
        "daerah", "merah", "lewat", "pena", "belok", "tenda", "level", "elemen",
        "kue", "kode", "mode", "ide", "tape", "toge", "onde", "bemo", "sepeda",
    )

    val pepetRoots: Set<String> = setOf(
        "dengan", "penuh", "beli", "membeli", "dibeli", "pembeli", "pembelian",
        "beri", "memberi", "diberi", "pemberian", "temu", "bertemu", "menemui",
        "kenal", "mengenal", "dikenal", "terkenal", "pegang", "memegang", "dipegang",
        "tekan", "menekan", "ditekan", "tekanan", "renang", "berenang", "perenang",
        "senin", "selasa", "kemarin", "sebentar", "sekarang", "selamat", "semoga",
        "selalu", "semua", "seperti", "sedang", "sendiri", "sembilan", "sepuluh",
        "sebelas", "seratus", "seribu", "sedikit", "tersebut", "pemerintah", "negeri",
        "beras", "kera", "tepi", "teman", "lezat", "dekat", "besar", "cepat",
        "tepat", "berat", "lebat", "tebal", "gelap", "terang", "tenang", "senang",
        "selat", "tepuk", "remuk", "belut", "semut", "leher", "lemah", "kering",
        "keluar", "kembali", "kertas", "kepala", "kelapa", "keluarga", "belum",
        "benar", "benci", "benda", "bengkok", "bentak", "bentang", "bentuk",
        "berani", "berapa", "berkas", "berkat", "bersih", "betul", "cegah",
        "cekik", "celaka", "celana", "cemburu", "cemas", "cengkeram", "cerah",
        "cerita", "cermat", "cermin", "derajat", "deras", "derita", "dermaga",
        "gedung", "geli", "gempa", "gemetar", "gerak", "geram", "gerbang", "gereja",
        "gertak", "hela", "hembus", "hening", "hentak", "henti", "jelajah",
        "jelas", "jelita", "jemput", "jemur", "jendela", "jenderal", "jengkal",
        "jengkel", "jerapah", "jerat", "jerit", "jeruk", "kelabu", "kelasi",
        "kelelawar", "keledai", "kelinci", "kelompok", "keluh", "kemari", "kemarau",
        "kemas", "kembang", "kembar", "kempa", "kempis", "kemudi", "kendali",
        "kendaraan", "kendur", "kental", "kentang", "kentut", "kenyal", "kenyang",
        "kepada", "kepal", "keping", "kepiting", "kepul", "kerak", "keramas",
        "keranjang", "kerbau", "kerikil", "keringat", "keripik", "keris", "keriting",
        "kerudung", "kerumun", "kesal", "kesan", "kesatria", "ketam", "ketat",
        "ketemu", "ketik", "ketika", "ketua", "ketuk", "ketupat", "lebah", "lebam",
        "lebar", "lebih", "lecut", "ledak", "lega", "legam", "lekat", "lekuk", "lelah",
        "lelaki", "leluasa", "lemak", "lemari", "lembab", "lembar", "lembut",
        "lempeng", "lencana", "lengah", "lengan", "lengkap", "lengkung", "lenyap",
        "lepas", "lereng", "lesu", "letak", "letup", "letus", "medan", "megah",
        "melati", "melarat", "menara", "mendarat", "menit", "mentah", "menteri",
        "merak", "merang", "merpati", "mesin", "meski", "mesra", "mewah",
        "neraka", "pedang", "pedas", "pedati", "peduli", "pegawai", "pekan",
        "pelan", "pelangi", "pelat", "pelatuk", "pelopor", "peluit", "peluk", "peluru",
        "pematang", "pemeo", "penat", "pendek", "pendekar", "pendeta", "pengantin",
        "penjara", "perahu", "perak", "perang", "perangkap", "perban", "perca",
        "percaya", "percik", "perdana", "perempuan", "pergi", "perih", "periksa",
        "perintah", "peristiwa", "perkara", "perkasa", "perlahan", "perlu",
        "permaisuri", "pernah", "perosot", "persen", "persis", "pertama", "pertiwi",
        "perut", "pesan", "pesantren", "pesat", "pesona", "petak", "petang", "petani",
        "peti", "petik", "petir", "petualang", "petunjuk", "rebah", "rebung", "rebus",
        "reda", "redam", "redup", "regan", "regang", "regu", "rehat", "rejam", "rekat",
        "rela", "relung", "remang", "remas", "remeh", "rempah", "rencana",
        "rendah", "rendam", "rendang", "renggut", "renik", "rentan", "rentang",
        "renten", "renung", "repot", "resah", "resap", "resmi", "rezeki", "sebab",
        "sebal", "sebat", "sebelah", "seberang", "sebut", "sedap", "sedih", "sedot",
        "seduh", "segala", "segan", "segar", "segel", "segera", "segi", "seharga",
        "sehat", "sejak", "sejarah", "sejati", "sejengkal", "sejuk", "sekali",
        "sekat", "sekedar", "sekeliling", "sekejap", "sekolah", "sekoteng", "sekrup",
        "sela", "selada", "selam", "selang", "selaput", "selatan", "selempang",
        "selendang", "selenggara", "selesai", "selidik", "selimut", "selip",
        "selisih", "selokan", "selongsong", "seloroh", "seluler", "selundup", "seluruh",
        "semak", "semalam", "semangat", "semangka", "semarak", "semat", "sembah",
        "sembelih", "sembelit", "semberani", "semboyan", "sembuh", "sembunyi",
        "sembur", "semen", "semena", "semenanjung", "sementara", "semerbak", "semesta",
        "semi", "semir", "semprot", "sempurna", "semrawut", "senam", "senapan",
        "senat", "senda", "sendang", "sendu", "sengaja", "sengat", "senggol",
        "sengit", "sengketa", "seni", "seniman", "senja", "senjata", "sentak",
        "sentil", "sentimen", "sentosa", "sentra", "sentuh", "senyap", "senyum",
        "sepak", "sepakat", "sepanjang", "sepantun", "separuh", "sepat", "sepatu",
        "sepi", "sepoi", "seragam", "serah", "serai", "serak", "seram", "serambi",
        "serang", "serap", "serat", "serba", "serbak", "serban", "serbuan", "serbuk",
        "serdadu", "serentak", "sergap", "seri", "serikat", "sering", "serius",
        "serpih", "serta", "seru", "seruling", "sesak", "sesal", "sesap", "sesar",
        "sesat", "setan", "setara", "setia", "setiap", "setir", "setrika", "setrum",
        "setuju", "tebak", "tebang", "tebas", "tebat", "tebing", "tebu", "tebus",
        "teduh", "tegah", "tegar", "tegun", "tegur", "teka", "tekad", "tekat",
        "tekik", "teko", "tekuk", "tekur", "telaah", "teladan", "telaga", "telah",
        "telanjang", "telanjur", "telantar", "telap", "telapak", "telaten", "teliti",
        "telor", "teluk", "telungkup", "telunjuk", "telur", "tembaga", "tembak",
        "tembakau", "tembam", "tembelang", "tembereh", "tembereng", "tembesu",
        "tembiang", "tembikar", "tembilang", "tembuni", "tembus", "tempa", "tempat",
        "tempawan", "tempayan", "tempeh", "tempel", "temperamen", "tempias",
        "tempik", "tempo", "tempuh", "tempur", "tempurung", "tenaga", "tengadah",
        "tengger", "tengik", "tengkar", "tengking", "tengkorak", "tengku",
        "tengkulak", "tengkuk", "tengkurap", "tengok", "tengsin", "tengu", "tenis",
        "tentamen", "tentang", "tentara", "tenteng", "tenteram", "tentu", "tenun",
        "tenung", "tepak", "tepam", "tepas", "tepaut", "tepekur", "tepis", "tepung",
        "teraju", "terak", "teral", "terali", "teram", "teran", "terap", "terapung",
        "teras", "terasi", "teratai", "terawang", "terba", "terbis", "terbus", "teri",
        "teriak", "terik", "terka", "terkam", "terkapar", "terkup", "terlak",
        "terlanjur", "terlentang", "terma", "terman", "termangu", "termas", "terpa",
        "terpas", "terpaan", "terpekur", "terpencil", "terpelanting", "terpeluk",
        "terpening", "terperanjat", "terperosok", "terpesona", "terpincut", "terpuk",
        "terputus", "tersangka", "tersaput", "terselip", "tersengal", "tersenyum",
        "terserah", "tersesat", "tersiksa", "tersinggung", "tersungkur", "tertata",
        "terung", "teruntum", "terup", "terus", "tetak", "tetal", "tetampah",
        "tetamu", "tetangga", "tetap", "tetapi", "tetas", "tetes", "tetiba", "tetirah",
    )

    private val pepetPrefixes = listOf(
        "meng", "meny", "peng", "peny", "mem", "men", "pem", "pen",
        "ber", "ter", "per", "bel", "pel", "me", "pe", "se", "ke", "di",
    )

    private val paradeePrefixes = listOf(
        "ber", "bel", "be", "men", "mem", "meng", "me",
        "per", "pel", "pe", "ter", "te", "se", "ke",
    )

    private val clitics = listOf("-nya", "-ku", "-mu", "-lah", "-kah", "-pun", "-tah")

    fun resolvePepet(word: String): String {
        val wLower = word.lowercase(Locale.ROOT)
        if (wLower in knownTaling) return wLower

        if (wLower in pepetRoots) {
            val chars = wLower.toCharArray()
            val vowelIndices = chars.indices.filter { chars[it] in "aeiou" }
            if (vowelIndices.size >= 2) {
                val penultIdx = vowelIndices[vowelIndices.size - 2]
                if (chars[penultIdx] == 'e') chars[penultIdx] = 'ə'
            } else if (vowelIndices.size == 1 && chars[vowelIndices[0]] == 'e') {
                chars[vowelIndices[0]] = 'ə'
            }
            return String(chars)
        }

        for (pfx in paradeePrefixes) {
            if (wLower.startsWith(pfx) && wLower.length > pfx.length + 2) {
                val root = wLower.substring(pfx.length)
                val pfxPepet = pfx.replace('e', 'ə')
                return pfxPepet + resolvePepet(root)
            }
        }

        val chars = wLower.toCharArray()
        val vowelIndices = chars.indices.filter { chars[it] in "aeiou" }
        if (vowelIndices.size >= 2) {
            val penult = vowelIndices[vowelIndices.size - 2]
            if (chars[penult] == 'e') chars[penult] = 'ə'
        }
        return String(chars)
    }

    private fun getCandidates(word: String): List<String> {
        var w = word.lowercase(Locale.ROOT).trim()
            .replace(Regex("^[^\\p{L}\\p{N}_]+|[^\\p{L}\\p{N}_]+$"), "")
        if (w.isEmpty()) return emptyList()

        val candidates = mutableListOf(w)
        for (cl in clitics) {
            if (w.endsWith(cl)) {
                val baseW = w.dropLast(cl.length)
                candidates += baseW
                w = baseW
                break
            }
        }
        if ('-' in w) {
            val parts = w.split('-')
            candidates += parts
            w = parts[0]
        }
        for (pref in pepetPrefixes) {
            if (w.startsWith(pref) && w.length > pref.length + 2) {
                val rem = w.substring(pref.length)
                candidates += rem
                when (pref) {
                    "meng", "peng" -> candidates += "k$rem"
                    "mem", "pem" -> candidates += "p$rem"
                    "men", "pen" -> candidates += "t$rem"
                    "meny", "peny" -> candidates += "s$rem"
                    "ber" -> if (rem.startsWith("e")) candidates += "r${rem.substring(1)}"
                }
                break
            }
        }
        return candidates
    }

    fun resolveIndonesianPhonemes(word: String, phoneme: String): String {
        val wClean = word.replace(Regex("^[^\\p{L}\\p{N}_]+|[^\\p{L}\\p{N}_]+$"), "")
            .lowercase(Locale.ROOT)
        var p = phoneme
        if (wClean !in englishSilentEWords &&
            ((wClean != "ke" && wClean.endsWith("e") && wClean.length >= 3) || wClean in openEExceptions)
        ) {
            p = p.replace(Regex("ə([.,!?;:'\"\\)\\]]*)$"), "e$1")
        }
        val candidates = getCandidates(word)
        if (candidates.any { it in pepetRoots }) {
            p = p.replace('ɛ', 'ə')
        }
        return p
    }
}
