package com.example.engine.dsp

import com.example.data.model.DspRecipe
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object AudioDsp {

    const val NATIVE_22K_CLAUSE_PAUSE_SEC = 0.140f
    const val NATIVE_22K_SENTENCE_PAUSE_SEC = 0.300f
    const val NATIVE_22K_PEAK_TARGET = 0.85f

    private val sentenceSplitRegex = Regex("(?<=[.!?])\\s+|\\n+")
    private val clauseSplitRegex = Regex("(?<=[,;:])\\s+")

    fun splitChunksWithPauses(text: String, maxWords: Int = 18): List<Pair<String, Float>> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()

        val rawSentences = cleaned.split(sentenceSplitRegex).map { it.trim() }.filter { it.isNotEmpty() }
        val chunks = mutableListOf<Pair<String, Float>>()
        for (sentence in rawSentences) {
            val sWords = sentence.split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (sWords.size <= maxWords) {
                chunks.add(sentence to NATIVE_22K_SENTENCE_PAUSE_SEC)
                continue
            }
            val clauses = sentence.split(clauseSplitRegex).map { it.trim() }.filter { it.isNotEmpty() }
            clauses.forEachIndexed { cIdx, clause ->
                val endPause = if (cIdx == clauses.lastIndex) {
                    NATIVE_22K_SENTENCE_PAUSE_SEC
                } else {
                    NATIVE_22K_CLAUSE_PAUSE_SEC
                }
                val words = clause.split(Regex("\\s+")).filter { it.isNotEmpty() }
                if (words.size <= maxWords) {
                    chunks.add(clause to endPause)
                } else {
                    val slices = words.chunked(maxWords)
                    slices.forEachIndexed { sIdx, sl ->
                        val slPause = if (sIdx == slices.lastIndex) endPause else NATIVE_22K_CLAUSE_PAUSE_SEC
                        chunks.add(sl.joinToString(" ") to slPause)
                    }
                }
            }
        }
        return chunks
    }

    private fun splitLongSentence(sentence: String, maxChars: Int): List<String> {
        val words = sentence.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val pieces = mutableListOf<String>()
        var current = ""
        for (word in words) {
            if (word.length > maxChars) {
                if (current.isNotEmpty()) {
                    pieces.add(current)
                    current = ""
                }
                var i = 0
                while (i < word.length) {
                    pieces.add(word.substring(i, min(i + maxChars, word.length)))
                    i += maxChars
                }
                continue
            }
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (current.isNotEmpty() && candidate.length > maxChars) {
                pieces.add(current)
                current = word
            } else {
                current = candidate
            }
        }
        if (current.isNotEmpty()) pieces.add(current)
        return pieces
    }

    fun chunkChapterText(text: String, maxChars: Int = 1000): List<String> {
        val normalized = text.trim().replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return emptyList()
        val sentences = normalized.split(Regex("(?<=[.!?])\\s+"))
        val chunks = mutableListOf<String>()
        var current = ""
        for (sentence in sentences) {
            val pieces = if (sentence.length <= maxChars) listOf(sentence) else splitLongSentence(sentence, maxChars)
            for (piece in pieces) {
                val candidate = if (current.isEmpty()) piece else "$current $piece"
                if (current.isNotEmpty() && candidate.length > maxChars) {
                    chunks.add(current)
                    current = piece
                } else {
                    current = candidate
                }
            }
        }
        if (current.isNotEmpty()) chunks.add(current)
        return chunks
    }

    fun trimNearSilence(
        audio: FloatArray,
        sr: Int,
        thresholdDb: Float = -55.0f,
        marginMs: Float = 45.0f,
    ): FloatArray {
        if (audio.isEmpty()) return audio
        val thresh = 10.0.pow(thresholdDb / 20.0).toFloat()
        var firstActive = -1
        var lastActive = -1
        for (i in audio.indices) {
            if (abs(audio[i]) >= thresh) {
                if (firstActive == -1) firstActive = i
                lastActive = i
            }
        }
        if (firstActive == -1) return audio
        val margin = (sr * marginMs / 1000f).roundToInt()
        val start = max(0, firstActive - margin)
        val end = min(audio.size, lastActive + 1 + margin)
        return audio.copyOfRange(start, end)
    }

    fun applyCosineFade(audio: FloatArray, sr: Int, fadeMs: Float = 8.0f): FloatArray {
        val nFade = min((sr * fadeMs / 1000f).roundToInt(), audio.size / 2)
        if (nFade <= 0) return audio
        val out = audio.copyOf()
        for (i in 0 until nFade) {
            val ramp = (0.5 * (1.0 - cos(PI * (i + 1) / nFade))).toFloat()
            out[i] *= ramp
            out[out.size - 1 - i] *= ramp
        }
        return out
    }

    private data class BiquadCoeffs(
        val b0: Double,
        val b1: Double,
        val b2: Double,
        val a1: Double,
        val a2: Double,
    )

    private fun butter2Highpass(cutoffHz: Double, sr: Int): BiquadCoeffs {
        val k = tan(PI * cutoffHz / sr)
        val norm = 1.0 / (1.0 + sqrt(2.0) * k + k * k)
        return BiquadCoeffs(
            b0 = norm,
            b1 = -2.0 * norm,
            b2 = norm,
            a1 = 2.0 * (k * k - 1.0) * norm,
            a2 = (1.0 - sqrt(2.0) * k + k * k) * norm,
        )
    }

    private fun butter2Lowpass(cutoffHz: Double, sr: Int): BiquadCoeffs {
        val k = tan(PI * cutoffHz / sr)
        val norm = 1.0 / (1.0 + sqrt(2.0) * k + k * k)
        return BiquadCoeffs(
            b0 = k * k * norm,
            b1 = 2.0 * k * k * norm,
            b2 = k * k * norm,
            a1 = 2.0 * (k * k - 1.0) * norm,
            a2 = (1.0 - sqrt(2.0) * k + k * k) * norm,
        )
    }

    private fun butter1Highpass(cutoffHz: Double, sr: Int): BiquadCoeffs {
        val k = tan(PI * cutoffHz / sr)
        val norm = 1.0 / (1.0 + k)
        return BiquadCoeffs(
            b0 = norm,
            b1 = -norm,
            b2 = 0.0,
            a1 = (k - 1.0) * norm,
            a2 = 0.0,
        )
    }

    private fun filterBiquad(input: FloatArray, c: BiquadCoeffs): FloatArray {
        val out = FloatArray(input.size)
        var z1 = 0.0
        var z2 = 0.0
        for (i in input.indices) {
            val x = input[i].toDouble()
            val y = c.b0 * x + z1
            z1 = c.b1 * x - c.a1 * y + z2
            z2 = c.b2 * x - c.a2 * y
            out[i] = y.toFloat()
        }
        return out
    }

    private fun filtFiltBiquad(input: FloatArray, c: BiquadCoeffs): FloatArray {
        if (input.size <= 8) return input
        val forward = filterBiquad(input, c)
        forward.reverse()
        val backward = filterBiquad(forward, c)
        backward.reverse()
        return backward
    }

    fun cleanStudioAudio22k(audio: FloatArray, sr: Int): FloatArray {
        if (audio.isEmpty()) return audio
        val mean = audio.average().toFloat()
        var cleaned = FloatArray(audio.size) { audio[it] - mean }
        if (cleaned.size > 32) {
            val nyq = 0.5 * sr
            if (65.0 < nyq) {
                cleaned = filtFiltBiquad(cleaned, butter2Highpass(65.0, sr))
            }
            if (3500.0 < nyq) {
                val hi = filtFiltBiquad(cleaned, butter1Highpass(3500.0, sr))
                for (i in cleaned.indices) {
                    cleaned[i] += 0.10f * hi[i]
                }
            }
        }
        return peakNormalize(cleaned, NATIVE_22K_PEAK_TARGET)
    }

    fun peakNormalize(audio: FloatArray, targetPeak: Float = 0.95f): FloatArray {
        if (audio.isEmpty()) return audio
        var maxAbs = 0f
        for (s in audio) {
            val a = abs(s)
            if (a > maxAbs) maxAbs = a
        }
        if (maxAbs <= 1e-4f) return audio
        val scale = targetPeak / maxAbs
        return FloatArray(audio.size) { audio[it] * scale }
    }

    /**
     * Lightweight OLA pitch shift preserving duration for persona DSP recipes.
     */
    private fun pitchShiftSemitones(audio: FloatArray, sr: Int, semitones: Float): FloatArray {
        if (abs(semitones) <= 1e-3f || audio.size < 512) return audio
        val ratio = 2.0.pow(semitones / 12.0)
        // Resample by ratio then time-stretch back via overlap-add
        val resampledLen = max(1, (audio.size / ratio).roundToInt())
        val resampled = FloatArray(resampledLen)
        for (i in 0 until resampledLen) {
            val pos = i * ratio
            val idx0 = pos.toInt().coerceIn(0, audio.lastIndex)
            val idx1 = min(idx0 + 1, audio.lastIndex)
            val frac = (pos - idx0).toFloat()
            resampled[i] = audio[idx0] * (1f - frac) + audio[idx1] * frac
        }
        val winSize = min(1024, max(256, (sr * 0.040f).roundToInt()))
        val hopOut = winSize / 2
        val hopIn = max(1, (hopOut / ratio).roundToInt())
        val out = FloatArray(audio.size)
        val norm = FloatArray(audio.size)
        val hann = FloatArray(winSize) { i ->
            (0.5 * (1.0 - cos(2.0 * PI * i / (winSize - 1)))).toFloat()
        }
        var inPos = 0
        var outPos = 0
        while (outPos < out.size && inPos < resampled.size) {
            val avail = min(winSize, min(out.size - outPos, resampled.size - inPos))
            for (k in 0 until avail) {
                val w = hann[k]
                out[outPos + k] += resampled[inPos + k] * w
                norm[outPos + k] += w
            }
            inPos += hopIn
            outPos += hopOut
        }
        for (i in out.indices) {
            if (norm[i] > 1e-4f) out[i] /= norm[i]
        }
        return out
    }

    fun morphAudio(audio: FloatArray, sr: Int, recipe: DspRecipe): FloatArray {
        var out = audio
        if (abs(recipe.pitchShiftSemitones) > 1e-3f) {
            out = pitchShiftSemitones(out, sr, recipe.pitchShiftSemitones)
        }
        recipe.presenceBoostHz?.let { hz ->
            if (hz < sr * 0.48f) {
                val boost = filterBiquad(out, butter2Highpass(hz.toDouble(), sr))
                out = FloatArray(out.size) { out[it] + boost[it] * recipe.presenceGain }
            }
        }
        recipe.lowpassWarmthHz?.let { hz ->
            if (hz < sr * 0.48f) {
                out = filterBiquad(out, butter2Lowpass(hz.toDouble(), sr))
            }
        }
        return peakNormalize(out, 0.95f)
    }

    fun computeWaveformBins(audio: FloatArray, binCount: Int = 64): List<Float> {
        if (audio.isEmpty() || binCount <= 0) return List(binCount) { 0.08f }
        val step = max(1, audio.size / binCount)
        val bins = ArrayList<Float>(binCount)
        var maxBin = 1e-5f
        for (b in 0 until binCount) {
            val start = b * step
            if (start >= audio.size) {
                bins.add(0.05f)
                continue
            }
            val end = min(audio.size, start + step)
            var peak = 0f
            for (i in start until end) {
                val a = abs(audio[i])
                if (a > peak) peak = a
            }
            if (peak > maxBin) maxBin = peak
            bins.add(peak)
        }
        return bins.map { (it / maxBin).coerceIn(0.06f, 1f) }
    }
}
