package com.example.engine.onnx

import android.content.Context
import com.example.data.model.ArboCatalog
import com.example.data.model.DspRecipe
import com.example.data.model.ModelAvailability
import com.example.data.model.SpeakerPersona
import com.example.data.model.TtsTier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class VitsConfig(
    val sampleRate: Int,
    val espeakVoice: String,
    val phonemeIdMap: Map<String, Int>,
)

class ModelRepository(private val context: Context) {

    private val modelsDir = File(context.filesDir, "arbotts_models").apply { mkdirs() }
    val audioCacheDir = File(context.cacheDir, "audio").apply { mkdirs() }
    val chaptersDir = File(context.filesDir, "chapters").apply { mkdirs() }

    private val _availability = MutableStateFlow<Map<TtsTier, ModelAvailability>>(emptyMap())
    val availability: StateFlow<Map<TtsTier, ModelAvailability>> = _availability.asStateFlow()

    private val downloadJobs = mutableMapOf<TtsTier, Job>()

    init {
        refreshAvailability()
    }

    fun refreshAvailability() {
        val map = TtsTier.entries.associateWith { tier ->
            when {
                tier.isBundledOffline -> ModelAvailability.BundledReady
                else -> {
                    val modelFile = File(modelsDir, tier.modelFileName)
                    val cfgFile = resolveConfigFile(tier)
                    if (modelFile.isFile && modelFile.length() > 100_000L && cfgFile != null) {
                        ModelAvailability.Downloaded(modelFile.length())
                    } else {
                        ModelAvailability.NotDownloaded
                    }
                }
            }
        }
        _availability.value = map
    }

    private fun resolveConfigFile(tier: TtsTier): File? {
        val downloaded = File(modelsDir, tier.configFileName)
        if (downloaded.isFile && downloaded.length() > 100L) return downloaded
        // Check bundled fallback configs in assets/configs/
        val bundledName = when (tier) {
            TtsTier.STANDARD, TtsTier.SMALL -> "phoneme_map.json"
            else -> tier.configFileName
        }
        val existsInAssets = runCatching {
            context.assets.open("configs/$bundledName").use { true }
        }.getOrDefault(false)
        return if (existsInAssets) File("assets://configs/$bundledName") else null
    }

    suspend fun ensureModelFile(tier: TtsTier): File = withContext(Dispatchers.IO) {
        if (tier.isBundledOffline) {
            val outFile = File(modelsDir, tier.modelFileName)
            if (!outFile.isFile || outFile.length() < 100_000L) {
                val tmp = File(modelsDir, "${tier.modelFileName}.tmp")
                context.assets.open("models/${tier.modelFileName}").use { input ->
                    FileOutputStream(tmp).use { output ->
                        input.copyTo(output, bufferSize = 65_536)
                    }
                }
                tmp.renameTo(outFile)
            }
            return@withContext outFile
        }
        val modelFile = File(modelsDir, tier.modelFileName)
        if (!modelFile.isFile || modelFile.length() < 100_000L) {
            throw IllegalStateException("Model ${tier.displayName} is not downloaded yet.")
        }
        modelFile
    }

    fun loadParadeeVocab(): Map<String, Int> {
        val jsonStr = context.assets.open("models/vocab.json").bufferedReader().use { it.readText() }
        val obj = JSONObject(jsonStr)
        val map = HashMap<String, Int>(obj.length())
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            map[k] = obj.getInt(k)
        }
        return map
    }

    fun loadVitsConfig(tier: TtsTier): VitsConfig {
        val downloaded = File(modelsDir, tier.configFileName)
        val jsonStr = if (downloaded.isFile && downloaded.length() > 100L) {
            downloaded.readText()
        } else {
            val assetName = when (tier) {
                TtsTier.STANDARD, TtsTier.SMALL -> "phoneme_map.json"
                else -> tier.configFileName
            }
            context.assets.open("configs/$assetName").bufferedReader().use { it.readText() }
        }
        val root = JSONObject(jsonStr)
        val sampleRate = root.optJSONObject("audio")?.optInt("sample_rate", 22050) ?: 22050
        val espeakVoice = root.optJSONObject("espeak")?.optString("voice", "id") ?: "id"
        val rawMap = root.getJSONObject("phoneme_id_map")
        val idMap = HashMap<String, Int>(rawMap.length())
        val keys = rawMap.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val arr = rawMap.optJSONArray(k)
            if (arr != null && arr.length() > 0) {
                idMap[k] = arr.getInt(0)
            }
        }
        return VitsConfig(sampleRate = sampleRate, espeakVoice = espeakVoice, phonemeIdMap = idMap)
    }

    fun loadSpeakers(): List<SpeakerPersona> {
        return runCatching {
            val jsonStr = context.assets.open("configs/speakers.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonStr)
            val speakersObj = root.getJSONObject("speakers")
            val orderedKeys = listOf("arbo", "bimo", "dimas", "danu", "arba", "sita", "maya")
            orderedKeys.mapNotNull { key ->
                val obj = speakersObj.optJSONObject(key) ?: return@mapNotNull null
                val recipeObj = obj.optJSONObject("dsp_recipe")
                val recipe = DspRecipe(
                    pitchShiftSemitones = recipeObj?.optDouble("pitch_shift_semitones", 0.0)?.toFloat() ?: 0f,
                    presenceBoostHz = if (recipeObj?.has("presence_boost_hz") == true) {
                        recipeObj.getDouble("presence_boost_hz").toFloat()
                    } else null,
                    presenceGain = recipeObj?.optDouble("presence_gain", 0.25)?.toFloat() ?: 0.25f,
                    lowpassWarmthHz = if (recipeObj?.has("lowpass_warmth_hz") == true) {
                        recipeObj.getDouble("lowpass_warmth_hz").toFloat()
                    } else null,
                    targetLufs = recipeObj?.optDouble("target_lufs", -20.0)?.toFloat() ?: -20f,
                )
                SpeakerPersona(
                    key = key,
                    id = obj.getInt("id"),
                    displayName = key.replaceFirstChar { it.uppercaseChar() },
                    gender = obj.getString("gender"),
                    role = obj.getString("persona"),
                    description = obj.getString("description"),
                    dspRecipe = recipe,
                )
            }
        }.getOrElse { ArboCatalog.defaultPersonas }
    }

    fun loadExampleChapterText(): String =
        runCatching {
            context.assets.open("example/kesiapan_raspberry_pi.txt")
                .bufferedReader()
                .use { it.readText() }
        }.getOrDefault("")

    fun registerDownloadJob(tier: TtsTier, job: Job) {
        downloadJobs[tier] = job
    }

    fun cancelDownload(tier: TtsTier) {
        downloadJobs.remove(tier)?.cancel()
        File(modelsDir, "${tier.modelFileName}.tmp").delete()
        File(modelsDir, "${tier.configFileName}.tmp").delete()
        refreshAvailability()
    }

    fun deleteModel(tier: TtsTier) {
        if (tier.isBundledOffline) return
        downloadJobs.remove(tier)?.cancel()
        File(modelsDir, tier.modelFileName).delete()
        File(modelsDir, tier.configFileName).delete()
        refreshAvailability()
    }

    suspend fun downloadModel(tier: TtsTier) = withContext(Dispatchers.IO) {
        if (tier.isBundledOffline) return@withContext
        val tmpModel = File(modelsDir, "${tier.modelFileName}.tmp")
        val tmpConfig = File(modelsDir, "${tier.configFileName}.tmp")
        val dstModel = File(modelsDir, tier.modelFileName)
        val dstConfig = File(modelsDir, tier.configFileName)

        try {
            _availability.update {
                it + (tier to ModelAvailability.Downloading(0f, 0.0, tier.sizeMb))
            }
            // Download config JSON first (tiny)
            downloadFileWithRedirects(tier.configDownloadUrl(), tmpConfig) { _, _ -> }
            tmpConfig.renameTo(dstConfig)

            // Download ONNX weights
            downloadFileWithRedirects(tier.modelDownloadUrl(), tmpModel) { downloaded, total ->
                val expectedBytes = if (total > 0L) total else (tier.sizeMb * 1024.0 * 1024.0).toLong()
                val progress = (downloaded.toFloat() / expectedBytes.toFloat()).coerceIn(0f, 0.99f)
                val dlMb = downloaded / (1024.0 * 1024.0)
                val totMb = expectedBytes / (1024.0 * 1024.0)
                _availability.update {
                    it + (tier to ModelAvailability.Downloading(progress, dlMb, totMb))
                }
            }
            tmpModel.renameTo(dstModel)
            refreshAvailability()
        } catch (ce: CancellationException) {
            tmpModel.delete()
            tmpConfig.delete()
            refreshAvailability()
            throw ce
        } catch (e: Exception) {
            tmpModel.delete()
            tmpConfig.delete()
            _availability.update {
                it + (tier to ModelAvailability.Error(e.message ?: "Download failed"))
            }
        } finally {
            downloadJobs.remove(tier)
        }
    }

    private fun downloadFileWithRedirects(
        urlStr: String,
        target: File,
        onProgress: (Long, Long) -> Unit,
    ) {
        var currentUrl = urlStr
        var redirects = 0
        var conn: HttpURLConnection? = null
        while (redirects < 6) {
            val url = URL(currentUrl)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "ArboTTS-Android/2.7")
            }
            val code = connection.responseCode
            if (code in 300..399) {
                val loc = connection.getHeaderField("Location")
                connection.disconnect()
                if (loc.isNullOrBlank()) throw IllegalStateException("Redirect missing Location header")
                currentUrl = URL(url, loc).toString()
                redirects++
            } else if (code in 200..299) {
                conn = connection
                break
            } else {
                connection.disconnect()
                throw IllegalStateException("HTTP $code downloading $currentUrl")
            }
        }
        val activeConn = conn ?: throw IllegalStateException("Too many redirects for $urlStr")
        try {
            val total = activeConn.contentLengthLong
            activeConn.inputStream.use { input ->
                FileOutputStream(target).use { output ->
                    val buf = ByteArray(32_768)
                    var downloaded = 0L
                    var lastEmit = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read == -1) break
                        output.write(buf, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmit > 120L) {
                            onProgress(downloaded, total)
                            lastEmit = now
                        }
                    }
                    onProgress(downloaded, total)
                }
            }
        } finally {
            activeConn.disconnect()
        }
    }
}
