package com.example.data.model

import kotlinx.serialization.Serializable

enum class TtsTier(
    val id: String,
    val displayName: String,
    val badge: String,
    val sizeMb: Double,
    val paramsM: Double,
    val sampleRate: Int,
    val architecture: String,
    val targetPlatform: String,
    val modelFileName: String,
    val configFileName: String,
    val releaseTag: String,
    val isBundledOffline: Boolean,
    val isNative22k: Boolean,
    val defaultSpeed: Float,
    val defaultNoiseScale: Float,
    val defaultNoiseW: Float,
) {
    PARADEE_NANO(
        id = "nano",
        displayName = "Nano / Paradee-8M",
        badge = "Bundled Offline",
        sizeMb = 8.62,
        paramsM = 8.08,
        sampleRate = 24000,
        architecture = "Distilled Albert + iSTFTNet (INT8)",
        targetPlatform = "100% Offline On-Device, Edge & Mobile",
        modelFileName = "arbo_paradee_8m.onnx",
        configFileName = "vocab.json",
        releaseTag = "bundled",
        isBundledOffline = true,
        isNative22k = false,
        defaultSpeed = 1.0f,
        defaultNoiseScale = 0.667f,
        defaultNoiseW = 0.8f,
    ),
    NINA_INT8(
        id = "nina-int8",
        displayName = "Nina 22.05 kHz (INT8)",
        badge = "v2.6.0 Native ID",
        sizeMb = 18.43,
        paramsM = 23.66,
        sampleRate = 22050,
        architecture = "Native Indonesian Female VITS (INT8, UTMOS 2.94)",
        targetPlatform = "Compact CPU, Raspberry Pi & Android",
        modelFileName = "arbotts_v2_nina_int8.onnx",
        configFileName = "arbotts_v2_nina_int8.onnx.json",
        releaseTag = "v2.6.0",
        isBundledOffline = false,
        isNative22k = true,
        defaultSpeed = 1.0f,
        defaultNoiseScale = 0.45f,
        defaultNoiseW = 0.65f,
    ),
    NINA_FP32(
        id = "nina",
        displayName = "Nina 22.05 kHz (FP32)",
        badge = "v2.6.0 Studio",
        sizeMb = 60.57,
        paramsM = 23.66,
        sampleRate = 22050,
        architecture = "Native Indonesian Female VITS (FP32, val_mos 3.48)",
        targetPlatform = "Studio Voiceover & High-Fidelity CPU",
        modelFileName = "arbotts_v2_nina_fp32.onnx",
        configFileName = "arbotts_v2_nina_fp32.onnx.json",
        releaseTag = "v2.6.0",
        isBundledOffline = false,
        isNative22k = true,
        defaultSpeed = 1.0f,
        defaultNoiseScale = 0.45f,
        defaultNoiseW = 0.65f,
    ),
    OMAR_INT8(
        id = "omar-int8",
        displayName = "Omar 22.05 kHz (INT8)",
        badge = "v2.7.0 Native ID",
        sizeMb = 18.43,
        paramsM = 23.66,
        sampleRate = 22050,
        architecture = "Native Indonesian Male VITS (INT8, UTMOS 2.79)",
        targetPlatform = "Compact CPU, Edge Servers & Mobile",
        modelFileName = "arbotts_v2_omar_int8.onnx",
        configFileName = "arbotts_v2_omar_int8.onnx.json",
        releaseTag = "v2.7.0",
        isBundledOffline = false,
        isNative22k = true,
        defaultSpeed = 1.0f,
        defaultNoiseScale = 0.50f,
        defaultNoiseW = 0.70f,
    ),
    OMAR_FP32(
        id = "omar",
        displayName = "Omar 22.05 kHz (FP32)",
        badge = "v2.7.0 Studio",
        sizeMb = 60.57,
        paramsM = 23.66,
        sampleRate = 22050,
        architecture = "Native Indonesian Male VITS (FP32, val_mos 3.03)",
        targetPlatform = "Authoritative Male Voiceover & Studio",
        modelFileName = "arbotts_v2_omar_fp32.onnx",
        configFileName = "arbotts_v2_omar_fp32.onnx.json",
        releaseTag = "v2.7.0",
        isBundledOffline = false,
        isNative22k = true,
        defaultSpeed = 1.0f,
        defaultNoiseScale = 0.50f,
        defaultNoiseW = 0.70f,
    ),
    STANDARD(
        id = "standard",
        displayName = "Standard VITS",
        badge = "v2.0.0 Broadcast",
        sizeMb = 60.57,
        paramsM = 23.66,
        sampleRate = 22050,
        architecture = "Hidden 192, Filter 768, 6 Layers, ResBlock1",
        targetPlatform = "Studio Production & Multi-Persona DSP",
        modelFileName = "arbotts_v1.onnx",
        configFileName = "arbotts_v1.onnx.json",
        releaseTag = "v2.0.0",
        isBundledOffline = false,
        isNative22k = false,
        defaultSpeed = 0.85f,
        defaultNoiseScale = 0.667f,
        defaultNoiseW = 0.8f,
    ),
    SMALL(
        id = "small",
        displayName = "Small VITS",
        badge = "v2.0.0 Fast",
        sizeMb = 31.29,
        paramsM = 8.39,
        sampleRate = 22050,
        architecture = "Hidden 128, Filter 512, 4 Layers, ResBlock2",
        targetPlatform = "Fast Chatbots & Lightweight Edge Apps",
        modelFileName = "arbotts_small.onnx",
        configFileName = "arbotts_small.onnx.json",
        releaseTag = "v2.0.0",
        isBundledOffline = false,
        isNative22k = false,
        defaultSpeed = 0.85f,
        defaultNoiseScale = 0.667f,
        defaultNoiseW = 0.8f,
    );

    fun modelDownloadUrl(): String =
        "https://github.com/ARBO-TEAM/arboTTS/releases/download/$releaseTag/$modelFileName"

    fun configDownloadUrl(): String =
        "https://github.com/ARBO-TEAM/arboTTS/releases/download/$releaseTag/$configFileName"

    companion object {
        fun fromId(id: String): TtsTier =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PARADEE_NANO
    }
}

@Serializable
data class DspRecipe(
    val pitchShiftSemitones: Float = 0f,
    val presenceBoostHz: Float? = null,
    val presenceGain: Float = 0.25f,
    val lowpassWarmthHz: Float? = null,
    val targetLufs: Float = -20f,
)

data class SpeakerPersona(
    val key: String,
    val id: Int,
    val displayName: String,
    val gender: String,
    val role: String,
    val description: String,
    val dspRecipe: DspRecipe,
)

data class SynthesisPreset(
    val id: String,
    val label: String,
    val lang: String,
    val text: String,
)

data class SynthesisResult(
    val wavPath: String,
    val sampleRate: Int,
    val durationSec: Double,
    val latencyMs: Double,
    val rtf: Double,
    val tier: TtsTier,
    val speaker: SpeakerPersona,
    val lang: String,
    val normalizedText: String,
    val ipaPreview: String,
    val waveformBins: List<Float>,
    val segmentCount: Int = 1,
)

data class ChapterProgress(
    val isRunning: Boolean = false,
    val currentSegment: Int = 0,
    val totalSegments: Int = 0,
    val currentSegmentChars: Int = 0,
    val statusMessage: String = "",
)

sealed interface ModelAvailability {
    data object BundledReady : ModelAvailability
    data class Downloaded(val sizeBytes: Long) : ModelAvailability
    data class Downloading(val progress: Float, val downloadedMb: Double, val totalMb: Double) : ModelAvailability
    data object NotDownloaded : ModelAvailability
    data class Error(val message: String) : ModelAvailability
}

object ArboCatalog {
    val defaultPersonas: List<SpeakerPersona> = listOf(
        SpeakerPersona(
            key = "arbo",
            id = 0,
            displayName = "Arbo",
            gender = "male",
            role = "Formal Broadcast Announcer",
            description = "Mature, authoritative, crisp consonants and balanced resonance.",
            dspRecipe = DspRecipe(),
        ),
        SpeakerPersona(
            key = "bimo",
            id = 4,
            displayName = "Bimo",
            gender = "male",
            role = "Deep Baritone & Authority",
            description = "Heavy resonance, mature, authoritative cadence for documentaries & corporate VO.",
            dspRecipe = DspRecipe(pitchShiftSemitones = -1.5f, lowpassWarmthHz = 5500f),
        ),
        SpeakerPersona(
            key = "dimas",
            id = 5,
            displayName = "Dimas",
            gender = "male",
            role = "Young & Energetic Casual",
            description = "Dynamic, friendly conversational tempo with crisp velar articulation.",
            dspRecipe = DspRecipe(pitchShiftSemitones = 1.0f),
        ),
        SpeakerPersona(
            key = "danu",
            id = 6,
            displayName = "Danu",
            gender = "male",
            role = "Calm Storyteller & Narrator",
            description = "Warm, gentle cadence for storytelling, documentaries, and audiobooks.",
            dspRecipe = DspRecipe(pitchShiftSemitones = -0.7f, lowpassWarmthHz = 6000f),
        ),
        SpeakerPersona(
            key = "arba",
            id = 1,
            displayName = "Arba",
            gender = "female",
            role = "Professional News Presenter",
            description = "Clear, assertive, polite, warm mid-range articulation.",
            dspRecipe = DspRecipe(
                pitchShiftSemitones = -0.8f,
                presenceBoostHz = 3500f,
                presenceGain = 0.25f,
            ),
        ),
        SpeakerPersona(
            key = "sita",
            id = 2,
            displayName = "Sita",
            gender = "female",
            role = "Smart Interactive Assistant",
            description = "Bright, cheerful, engaging conversational tempo.",
            dspRecipe = DspRecipe(
                pitchShiftSemitones = 1.2f,
                presenceBoostHz = 3500f,
                presenceGain = 0.25f,
            ),
        ),
        SpeakerPersona(
            key = "maya",
            id = 3,
            displayName = "Maya",
            gender = "female",
            role = "Calm Storyteller & Narration",
            description = "Gentle, relaxed, velvety warmth with soft cadence.",
            dspRecipe = DspRecipe(pitchShiftSemitones = -1.4f, lowpassWarmthHz = 5500f),
        ),
    )

    val presets: List<SynthesisPreset> = listOf(
        SynthesisPreset(
            id = "id_sapaan",
            label = "Sapaan Pagi",
            lang = "id",
            text = "Halo, selamat pagi, Indonesia. Awali hari Seninmu dengan penuh ceria!",
        ),
        SynthesisPreset(
            id = "id_berita",
            label = "Berita Pasar",
            lang = "id",
            text = "Harga beras medium di pasar tradisional mencapai Rp 14.000 per kilogram hari ini.",
        ),
        SynthesisPreset(
            id = "id_pepet",
            label = "Uji Pepet & Taling",
            lang = "id",
            text = "Ibu membeli sate ayam dan tempe bacem di tepi jalan sore hari.",
        ),
        SynthesisPreset(
            id = "id_normalizer",
            label = "Uji Normalisasi v2.7",
            lang = "id",
            text = "Hubungi admin di 0812-3456-7890 pukul 09:30 WIB. Paket basic Rp 50.000 di arbo.com!",
        ),
        SynthesisPreset(
            id = "en_welcome",
            label = "English Welcome",
            lang = "en",
            text = "Good morning, and welcome to ArboTTS. Have a wonderful and productive day!",
        ),
        SynthesisPreset(
            id = "en_news",
            label = "Broadcast News",
            lang = "en",
            text = "Breaking news: global tech markets showed positive momentum today following the latest report.",
        ),
        SynthesisPreset(
            id = "en_narration",
            label = "Calm Narration",
            lang = "en",
            text = "The old oak tree stood quietly at the edge of the forest, watching generations pass by.",
        ),
    )
}
