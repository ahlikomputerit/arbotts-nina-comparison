package com.example.engine.onnx

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OnnxValue
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import com.example.data.model.ChapterProgress
import com.example.data.model.SpeakerPersona
import com.example.data.model.SynthesisResult
import com.example.data.model.TtsTier
import com.example.engine.audio.StreamingWavWriter
import com.example.engine.audio.WavCodec
import com.example.engine.dsp.AudioDsp
import com.example.engine.frontend.Phonemizer
import com.example.engine.frontend.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

class OnnxTtsEngine(private val repository: ModelRepository) {

    private val env: OrtEnvironment by lazy { OrtEnvironment.getEnvironment() }
    private val sessionMutex = Mutex()
    private var cachedSession: OrtSession? = null
    private var cachedTier: TtsTier? = null
    private var cachedThreads: Int = -1
    private var paradeeVocab: Map<String, Int>? = null
    private val vitsConfigCache = mutableMapOf<TtsTier, VitsConfig>()

    private suspend fun getSession(tier: TtsTier, numThreads: Int): OrtSession = sessionMutex.withLock {
        if (cachedSession != null && cachedTier == tier && cachedThreads == numThreads) {
            return@withLock cachedSession!!
        }
        cachedSession?.close()
        cachedSession = null
        val modelFile = repository.ensureModelFile(tier)
        val opts = OrtSession.SessionOptions().apply {
            setIntraOpNumThreads(numThreads.coerceIn(1, 4))
            setInterOpNumThreads(1)
            setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
        }
        val session = env.createSession(modelFile.absolutePath, opts)
        cachedSession = session
        cachedTier = tier
        cachedThreads = numThreads
        session
    }

    private fun getVocab(): Map<String, Int> {
        val current = paradeeVocab
        if (current != null) return current
        val loaded = repository.loadParadeeVocab()
        paradeeVocab = loaded
        return loaded
    }

    private fun getVitsConfig(tier: TtsTier): VitsConfig =
        vitsConfigCache.getOrPut(tier) { repository.loadVitsConfig(tier) }

    suspend fun synthesize(
        text: String,
        tier: TtsTier,
        speaker: SpeakerPersona,
        lang: String,
        speed: Float,
        numThreads: Int,
        outputFileName: String = "arbotts_${System.currentTimeMillis()}.wav",
    ): SynthesisResult = withContext(Dispatchers.Default) {
        val t0 = System.nanoTime()
        val session = getSession(tier, numThreads)

        val resolvedLang = if (lang.equals("auto", ignoreCase = true)) {
            TextNormalizer.detectLang(text)
        } else {
            lang.lowercase()
        }
        val normalizedText = TextNormalizer.normalizeText(text, resolvedLang)

        val (samples, sampleRate, ipaPreview, segCount) = if (tier == TtsTier.PARADEE_NANO) {
            synthesizeParadee(session, text, resolvedLang, speed, speaker)
        } else {
            synthesizeVits(session, tier, text, resolvedLang, speed, speaker)
        }

        require(samples.isNotEmpty()) {
            "ONNX synthesis returned 0 audio samples. Check input text or model compatibility."
        }

        val outFile = File(repository.audioCacheDir, outputFileName)
        WavCodec.writePcm16Mono(outFile, samples, sampleRate)

        val latencyMs = (System.nanoTime() - t0) / 1_000_000.0
        val durationSec = samples.size.toDouble() / sampleRate.toDouble()
        val rtf = if (durationSec > 1e-4) (latencyMs / 1000.0) / durationSec else 0.0
        val bins = AudioDsp.computeWaveformBins(samples, binCount = 64)

        SynthesisResult(
            wavPath = outFile.absolutePath,
            sampleRate = sampleRate,
            durationSec = durationSec,
            latencyMs = latencyMs,
            rtf = rtf,
            tier = tier,
            speaker = speaker,
            lang = resolvedLang,
            normalizedText = normalizedText,
            ipaPreview = ipaPreview,
            waveformBins = bins,
            segmentCount = segCount,
        )
    }

    suspend fun synthesizeChapter(
        text: String,
        tier: TtsTier,
        speaker: SpeakerPersona,
        lang: String,
        speed: Float,
        numThreads: Int,
        maxChars: Int,
        pauseMs: Int,
        onProgress: (ChapterProgress) -> Unit,
    ): SynthesisResult = withContext(Dispatchers.Default) {
        val chunks = AudioDsp.chunkChapterText(text, maxChars = maxChars.coerceAtLeast(100))
        require(chunks.isNotEmpty()) { "Chapter text is empty." }

        val session = getSession(tier, numThreads)
        val resolvedLang = if (lang.equals("auto", ignoreCase = true)) {
            TextNormalizer.detectLang(text)
        } else {
            lang.lowercase()
        }
        val sr = tier.sampleRate
        val outFile = File(repository.chaptersDir, "chapter_${tier.id}_${System.currentTimeMillis()}.wav")
        val startedNs = System.nanoTime()
        var totalSamples = 0L
        val previewIpa = StringBuilder()
        val previewBinAccumulator = mutableListOf<Float>()

        StreamingWavWriter(outFile, sr).use { writer ->
            chunks.forEachIndexed { idx, chunk ->
                onProgress(
                    ChapterProgress(
                        isRunning = true,
                        currentSegment = idx + 1,
                        totalSegments = chunks.size,
                        currentSegmentChars = chunk.length,
                        statusMessage = "Synthesizing segment ${idx + 1}/${chunks.size} (${chunk.length} chars)...",
                    )
                )
                val (chunkAudio, _, chunkIpa, _) = if (tier == TtsTier.PARADEE_NANO) {
                    synthesizeParadee(session, chunk, resolvedLang, speed, speaker)
                } else {
                    synthesizeVits(session, tier, chunk, resolvedLang, speed, speaker)
                }
                if (idx == 0) previewIpa.append(chunkIpa)
                writer.writeSamples(chunkAudio)
                totalSamples += chunkAudio.size
                // Sample a small envelope slice per segment for waveform preview
                previewBinAccumulator.addAll(AudioDsp.computeWaveformBins(chunkAudio, binCount = 16))

                if (idx < chunks.lastIndex && pauseMs > 0) {
                    writer.writeSilence(pauseMs)
                    totalSamples += ((sr * pauseMs) / 1000.0).toLong()
                }
            }
        }

        if (totalSamples <= 0L) {
            outFile.delete()
            throw IllegalStateException("ONNX chapter synthesis returned 0 audio samples.")
        }

        val latencyMs = (System.nanoTime() - startedNs) / 1_000_000.0
        val durationSec = totalSamples.toDouble() / sr.toDouble()
        val rtf = if (durationSec > 1e-4) (latencyMs / 1000.0) / durationSec else 0.0
        val finalBins = AudioDsp.computeWaveformBins(previewBinAccumulator.toFloatArray(), binCount = 64)

        SynthesisResult(
            wavPath = outFile.absolutePath,
            sampleRate = sr,
            durationSec = durationSec,
            latencyMs = latencyMs,
            rtf = rtf,
            tier = tier,
            speaker = speaker,
            lang = resolvedLang,
            normalizedText = TextNormalizer.normalizeText(chunks.first(), resolvedLang),
            ipaPreview = previewIpa.toString(),
            waveformBins = finalBins,
            segmentCount = chunks.size,
        )
    }

    private data class RawSynthOutput(
        val samples: FloatArray,
        val sampleRate: Int,
        val ipaPreview: String,
        val chunkCount: Int,
    )

    private fun synthesizeParadee(
        session: OrtSession,
        text: String,
        lang: String,
        speed: Float,
        speaker: SpeakerPersona,
    ): RawSynthOutput {
        val vocab = getVocab()
        val chunkPairs = AudioDsp.splitChunksWithPauses(text, maxWords = 24)
            .ifEmpty { listOf(text to AudioDsp.NATIVE_22K_SENTENCE_PAUSE_SEC) }
        val processedChunks = mutableListOf<FloatArray>()
        val ipaParts = mutableListOf<String>()

        for ((chunk, _) in chunkPairs) {
            val (ids, ipa) = Phonemizer.textToParadeeTokens(chunk, vocab, lang)
            ipaParts.add(ipa)
            if (ids.size <= 2) continue

            val inputTensor = OnnxTensor.createTensor(env, arrayOf(ids))
            val speedTensor = OnnxTensor.createTensor(env, floatArrayOf(speed.coerceIn(0.4f, 2.0f)))
            try {
                session.run(
                    mapOf(
                        "input_ids" to inputTensor,
                        "speed" to speedTensor,
                    )
                ).use { result ->
                    val raw = extractWaveformFloats(result[0])
                    val trimmed = AudioDsp.trimNearSilence(raw, 24000, thresholdDb = -50f, marginMs = 35f)
                    processedChunks.add(AudioDsp.applyCosineFade(trimmed, 24000, fadeMs = 6f))
                }
            } finally {
                inputTensor.close()
                speedTensor.close()
            }
        }

        val stitched = stitchChunks(processedChunks, chunkPairs, 24000)
        val finalAudio = if (speaker.key != "arbo" && speaker.dspRecipe.pitchShiftSemitones != 0f) {
            AudioDsp.morphAudio(stitched, 24000, speaker.dspRecipe)
        } else {
            AudioDsp.peakNormalize(stitched, 0.90f)
        }
        return RawSynthOutput(
            samples = finalAudio,
            sampleRate = 24000,
            ipaPreview = ipaParts.joinToString(" "),
            chunkCount = chunkPairs.size,
        )
    }

    private fun synthesizeVits(
        session: OrtSession,
        tier: TtsTier,
        text: String,
        lang: String,
        speed: Float,
        speaker: SpeakerPersona,
    ): RawSynthOutput {
        val cfg = getVitsConfig(tier)
        val hasSid = "sid" in session.inputNames
        val scales = floatArrayOf(
            tier.defaultNoiseScale,
            1.0f / max(speed, 0.1f),
            tier.defaultNoiseW,
        )

        fun runVitsChunk(chunkText: String): Pair<FloatArray, String> {
            val (ids, ipa) = Phonemizer.textToVitsPhonemeIds(chunkText, cfg.phonemeIdMap, lang)
            if (ids.isEmpty()) return FloatArray(0) to ipa
            val inputTensor = OnnxTensor.createTensor(env, arrayOf(ids))
            val lenTensor = OnnxTensor.createTensor(env, longArrayOf(ids.size.toLong()))
            val scalesTensor = OnnxTensor.createTensor(env, scales)
            val sidTensor = if (hasSid) OnnxTensor.createTensor(env, longArrayOf(speaker.id.toLong())) else null
            try {
                val feeds = buildMap {
                    put("input", inputTensor)
                    put("input_lengths", lenTensor)
                    put("scales", scalesTensor)
                    if (sidTensor != null) put("sid", sidTensor)
                }
                session.run(feeds).use { result ->
                    return extractWaveformFloats(result[0]) to ipa
                }
            } finally {
                inputTensor.close()
                lenTensor.close()
                scalesTensor.close()
                sidTensor?.close()
            }
        }

        if (tier.isNative22k) {
            val synthText = TextNormalizer.normalizeText(text, lang)
            val chunkPairs = AudioDsp.splitChunksWithPauses(synthText, maxWords = 18)
                .ifEmpty { listOf(synthText to AudioDsp.NATIVE_22K_SENTENCE_PAUSE_SEC) }
            val processed = mutableListOf<FloatArray>()
            val ipaParts = mutableListOf<String>()
            for ((chunk, _) in chunkPairs) {
                val (raw, ipa) = runVitsChunk(chunk)
                ipaParts.add(ipa)
                val trimmed = AudioDsp.trimNearSilence(raw, cfg.sampleRate, thresholdDb = -55f, marginMs = 45f)
                processed.add(AudioDsp.applyCosineFade(trimmed, cfg.sampleRate, fadeMs = 8f))
            }
            val stitched = stitchChunks(processed, chunkPairs, cfg.sampleRate)
            val mastered = AudioDsp.cleanStudioAudio22k(stitched, cfg.sampleRate)
            return RawSynthOutput(
                samples = mastered,
                sampleRate = cfg.sampleRate,
                ipaPreview = ipaParts.joinToString(" "),
                chunkCount = chunkPairs.size,
            )
        } else {
            val normalized = TextNormalizer.normalizeText(text, lang)
            val (raw, ipa) = runVitsChunk(normalized)
            val morphed = AudioDsp.morphAudio(raw, cfg.sampleRate, speaker.dspRecipe)
            return RawSynthOutput(
                samples = morphed,
                sampleRate = cfg.sampleRate,
                ipaPreview = ipa,
                chunkCount = 1,
            )
        }
    }

    private fun stitchChunks(
        processed: List<FloatArray>,
        chunkPairs: List<Pair<String, Float>>,
        sr: Int,
    ): FloatArray {
        if (processed.isEmpty()) return FloatArray(0)
        if (processed.size == 1) return processed[0]
        var totalLen = processed.sumOf { it.size }
        for (i in 0 until processed.lastIndex) {
            totalLen += (sr * chunkPairs[i].second).roundToInt()
        }
        val out = FloatArray(totalLen)
        var cursor = 0
        for (i in processed.indices) {
            val arr = processed[i]
            arr.copyInto(out, destinationOffset = cursor)
            cursor += arr.size
            if (i < processed.lastIndex) {
                cursor += (sr * chunkPairs[i].second).roundToInt()
            }
        }
        return out
    }

    private fun extractWaveformFloats(onnxValue: OnnxValue?): FloatArray {
        if (onnxValue is OnnxTensor) {
            val fb = onnxValue.floatBuffer
            if (fb != null) {
                val count = fb.remaining()
                if (count > 0) {
                    val arr = FloatArray(count)
                    fb.get(arr)
                    return arr
                }
            }
        }
        return unwrapFloatArray(onnxValue?.value)
    }

    private fun unwrapFloatArray(value: Any?): FloatArray {
        return when (value) {
            is FloatArray -> value
            is Array<*> -> value.firstOrNull()?.let { unwrapFloatArray(it) } ?: FloatArray(0)
            else -> FloatArray(0)
        }
    }

    fun close() {
        cachedSession?.close()
        cachedSession = null
    }
}
