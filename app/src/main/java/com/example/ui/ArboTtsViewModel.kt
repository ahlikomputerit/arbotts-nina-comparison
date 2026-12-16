package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.model.ArboCatalog
import com.example.data.model.ChapterProgress
import com.example.data.model.ModelAvailability
import com.example.data.model.SpeakerPersona
import com.example.data.model.SynthesisPreset
import com.example.data.model.SynthesisResult
import com.example.data.model.TtsTier
import com.example.engine.audio.AudioPlayerController
import com.example.engine.audio.PlaybackState
import com.example.engine.audio.WavCodec
import com.example.engine.frontend.Phonemizer
import com.example.engine.frontend.TextNormalizer
import com.example.engine.onnx.ModelRepository
import com.example.engine.onnx.OnnxTtsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class ReferenceAudioInfo(
    val title: String = "Kesiapan Raspberry Pi — Nina INT8 (v2.6.0)",
    val durationSec: Double = 102.32,
    val sampleRate: Int = 22050,
    val waveformBins: List<Float> = List(64) { 0.25f },
)

data class ArboUiState(
    val selectedTier: TtsTier = TtsTier.PARADEE_NANO,
    val selectedSpeaker: SpeakerPersona = ArboCatalog.defaultPersonas.first(),
    val personas: List<SpeakerPersona> = ArboCatalog.defaultPersonas,
    val presets: List<SynthesisPreset> = ArboCatalog.presets,
    val selectedLang: String = "id",
    val speed: Float = 1.0f,
    val numThreads: Int = 4,
    val inputText: String = ArboCatalog.presets.first().text,
    val showLinguisticPreview: Boolean = false,
    val normalizedPreview: String = "",
    val ipaPreview: String = "",
    val isSynthesizing: Boolean = false,
    val studioResult: SynthesisResult? = null,
    val chapterText: String = "",
    val chapterTier: TtsTier = TtsTier.PARADEE_NANO,
    val chapterMaxChars: Int = 1000,
    val chapterPauseMs: Int = 250,
    val chapterSpeed: Float = 1.0f,
    val chapterProgress: ChapterProgress = ChapterProgress(),
    val chapterResult: SynthesisResult? = null,
    val referenceInfo: ReferenceAudioInfo = ReferenceAudioInfo(),
    val modelAvailability: Map<TtsTier, ModelAvailability> = emptyMap(),
    val playbackState: PlaybackState = PlaybackState(),
    val errorMessage: String? = null,
)

class ArboTtsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ModelRepository(application)
    private val engine = OnnxTtsEngine(repository)
    private val player = AudioPlayerController(application, viewModelScope)

    private val _localState = MutableStateFlow(
        ArboUiState(
            personas = repository.loadSpeakers(),
            chapterText = repository.loadExampleChapterText(),
        ).let { initial ->
            val norm = TextNormalizer.normalizeText(initial.inputText, initial.selectedLang)
            val ipa = Phonemizer.textToParadeeIpa(initial.inputText, initial.selectedLang)
            initial.copy(normalizedPreview = norm, ipaPreview = ipa)
        }
    )

    val uiState: StateFlow<ArboUiState> = combine(
        _localState,
        repository.availability,
        player.state,
    ) { local, avail, play ->
        local.copy(
            modelAvailability = avail,
            playbackState = play,
            errorMessage = local.errorMessage ?: play.errorMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = _localState.value,
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                application.resources.openRawResource(R.raw.ref_kesiapan_raspberry_pi_nina).use { stream ->
                    val (dur, bins) = WavCodec.readWavInfo(stream, binCount = 64)
                    _localState.update {
                        it.copy(
                            referenceInfo = it.referenceInfo.copy(
                                durationSec = if (dur > 0.0) dur else 102.32,
                                waveformBins = bins,
                            )
                        )
                    }
                }
            }
        }
    }

    fun selectTier(tier: TtsTier) {
        _localState.update { state ->
            state.copy(
                selectedTier = tier,
                speed = tier.defaultSpeed,
                errorMessage = null,
            )
        }
    }

    fun selectChapterTier(tier: TtsTier) {
        _localState.update { it.copy(chapterTier = tier, errorMessage = null) }
    }

    fun selectSpeaker(persona: SpeakerPersona) {
        _localState.update { it.copy(selectedSpeaker = persona) }
    }

    fun selectLang(lang: String) {
        _localState.update { state ->
            updateLinguisticPreview(state.copy(selectedLang = lang))
        }
    }

    fun setSpeed(speed: Float) {
        val snapped = (speed * 20f).toInt() / 20f
        _localState.update { it.copy(speed = snapped.coerceIn(0.5f, 1.5f)) }
    }

    fun setNumThreads(threads: Int) {
        _localState.update { it.copy(numThreads = threads.coerceIn(1, 4)) }
    }

    fun setInputText(text: String) {
        _localState.update { state ->
            updateLinguisticPreview(state.copy(inputText = text, errorMessage = null))
        }
    }

    fun toggleLinguisticPreview() {
        _localState.update { it.copy(showLinguisticPreview = !it.showLinguisticPreview) }
    }

    fun applyPreset(preset: SynthesisPreset) {
        _localState.update { state ->
            updateLinguisticPreview(
                state.copy(
                    inputText = preset.text,
                    selectedLang = preset.lang,
                    errorMessage = null,
                )
            )
        }
    }

    private fun updateLinguisticPreview(state: ArboUiState): ArboUiState {
        val norm = TextNormalizer.normalizeText(state.inputText, state.selectedLang)
        val ipa = Phonemizer.textToParadeeIpa(state.inputText, state.selectedLang)
        return state.copy(normalizedPreview = norm, ipaPreview = ipa)
    }

    fun synthesizeStudio() {
        val state = _localState.value
        val trimmed = state.inputText.trim()
        if (trimmed.isEmpty()) {
            _localState.update { it.copy(errorMessage = "Please enter text to synthesize.") }
            return
        }
        val avail = repository.availability.value[state.selectedTier]
        if (avail !is ModelAvailability.BundledReady && avail !is ModelAvailability.Downloaded) {
            _localState.update {
                it.copy(errorMessage = "${state.selectedTier.displayName} is not downloaded yet. Tap Download first or switch to Nano / Paradee-8M.")
            }
            return
        }

        viewModelScope.launch {
            player.clearError()
            _localState.update { it.copy(isSynthesizing = true, errorMessage = null) }
            try {
                val res = engine.synthesize(
                    text = trimmed,
                    tier = state.selectedTier,
                    speaker = state.selectedSpeaker,
                    lang = state.selectedLang,
                    speed = state.speed,
                    numThreads = state.numThreads,
                )
                _localState.update { it.copy(isSynthesizing = false, studioResult = res) }
                player.toggleFile(res.wavPath)
            } catch (e: Exception) {
                _localState.update {
                    it.copy(
                        isSynthesizing = false,
                        errorMessage = "Synthesis failed: ${e.message ?: "Unknown error"}",
                    )
                }
            }
        }
    }

    fun setChapterText(text: String) {
        _localState.update { it.copy(chapterText = text, errorMessage = null) }
    }

    fun setChapterMaxChars(chars: Int) {
        _localState.update { it.copy(chapterMaxChars = chars.coerceIn(100, 2000)) }
    }

    fun setChapterPauseMs(pauseMs: Int) {
        _localState.update { it.copy(chapterPauseMs = pauseMs.coerceIn(0, 1000)) }
    }

    fun setChapterSpeed(speed: Float) {
        val snapped = (speed * 20f).toInt() / 20f
        _localState.update { it.copy(chapterSpeed = snapped.coerceIn(0.5f, 1.5f)) }
    }

    fun loadChapterFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    it.readText()
                }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) {
                    _localState.update { it.copy(chapterText = text, errorMessage = null) }
                }
            }.onFailure { err ->
                _localState.update { it.copy(errorMessage = "Could not read file: ${err.message}") }
            }
        }
    }

    fun synthesizeChapter() {
        val state = _localState.value
        val trimmed = state.chapterText.trim()
        if (trimmed.isEmpty()) {
            _localState.update { it.copy(errorMessage = "Chapter text is empty.") }
            return
        }
        val avail = repository.availability.value[state.chapterTier]
        if (avail !is ModelAvailability.BundledReady && avail !is ModelAvailability.Downloaded) {
            _localState.update {
                it.copy(errorMessage = "${state.chapterTier.displayName} is not downloaded yet. Download it in Models or use Nano / Paradee-8M.")
            }
            return
        }

        viewModelScope.launch {
            player.clearError()
            _localState.update {
                it.copy(
                    chapterProgress = ChapterProgress(isRunning = true, statusMessage = "Preparing ONNX session..."),
                    errorMessage = null,
                )
            }
            try {
                val res = engine.synthesizeChapter(
                    text = trimmed,
                    tier = state.chapterTier,
                    speaker = state.selectedSpeaker,
                    lang = "id",
                    speed = state.chapterSpeed,
                    numThreads = state.numThreads,
                    maxChars = state.chapterMaxChars,
                    pauseMs = state.chapterPauseMs,
                    onProgress = { progress ->
                        _localState.update { it.copy(chapterProgress = progress) }
                    },
                )
                _localState.update {
                    it.copy(
                        chapterProgress = ChapterProgress(isRunning = false),
                        chapterResult = res,
                    )
                }
            } catch (e: Exception) {
                _localState.update {
                    it.copy(
                        chapterProgress = ChapterProgress(isRunning = false),
                        errorMessage = "Chapter synthesis failed: ${e.message}",
                    )
                }
            }
        }
    }

    fun downloadModel(tier: TtsTier) {
        val current = repository.availability.value[tier]
        if (current is ModelAvailability.Downloading) return
        val job = viewModelScope.launch {
            repository.downloadModel(tier)
        }
        repository.registerDownloadJob(tier, job)
    }

    fun cancelDownload(tier: TtsTier) {
        repository.cancelDownload(tier)
    }

    fun deleteModel(tier: TtsTier) {
        repository.deleteModel(tier)
        if (_localState.value.selectedTier == tier) {
            selectTier(TtsTier.PARADEE_NANO)
        }
        if (_localState.value.chapterTier == tier) {
            selectChapterTier(TtsTier.PARADEE_NANO)
        }
    }

    fun togglePlayFile(path: String) {
        _localState.update { it.copy(errorMessage = null) }
        player.toggleFile(path)
    }

    fun togglePlayReference() {
        _localState.update { it.copy(errorMessage = null) }
        player.toggleRaw(R.raw.ref_kesiapan_raspberry_pi_nina, REFERENCE_SOURCE_ID)
    }

    fun seekAudio(sourceId: String, positionMs: Int) {
        player.seekTo(sourceId, positionMs)
    }

    fun createShareWavIntent(wavPath: String): Intent? {
        val file = File(wavPath)
        if (!file.exists()) return null
        val ctx = getApplication<Application>()
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun clearError() {
        player.clearError()
        _localState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        player.stop()
        engine.close()
    }

    companion object {
        const val REFERENCE_SOURCE_ID = "raw://ref_kesiapan_raspberry_pi_nina"
    }
}
