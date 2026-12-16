package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ModelAvailability
import com.example.data.model.TtsTier
import com.example.engine.dsp.AudioDsp
import com.example.ui.ArboTtsViewModel
import com.example.ui.ArboUiState
import com.example.ui.components.MetricBadge
import com.example.ui.components.WaveformAudioPlayerCard
import com.example.ui.theme.AcousticCyan
import com.example.ui.theme.AcousticEmerald
import com.example.ui.theme.WarmAmber
import java.util.Locale

@Composable
fun ChapterCompareScreen(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
    isExpandedWidth: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val openTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.loadChapterFromUri(uri)
        }
    }

    val plannedChunks = remember(state.chapterText, state.chapterMaxChars) {
        AudioDsp.chunkChapterText(state.chapterText, state.chapterMaxChars)
    }

    val onShare: (String) -> Unit = { path ->
        viewModel.createShareWavIntent(path)?.let { intent ->
            context.startActivity(Intent.createChooser(intent, "Share Chapter WAV"))
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (isExpandedWidth && maxWidth >= 820.dp) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ChapterScriptCard(
                        state = state,
                        plannedSegmentCount = plannedChunks.size,
                        onOpenTxt = { openTxtLauncher.launch(arrayOf("text/plain", "text/*")) },
                        viewModel = viewModel,
                    )
                    ChapterParametersCard(state = state, viewModel = viewModel)
                }
                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ReferenceBaselineCard(state = state, viewModel = viewModel)
                    ChapterOutputComparisonCard(state = state, viewModel = viewModel, onShare = onShare)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ReferenceBaselineCard(state = state, viewModel = viewModel)
                ChapterScriptCard(
                    state = state,
                    plannedSegmentCount = plannedChunks.size,
                    onOpenTxt = { openTxtLauncher.launch(arrayOf("text/plain", "text/*")) },
                    viewModel = viewModel,
                )
                ChapterParametersCard(state = state, viewModel = viewModel)
                ChapterOutputComparisonCard(state = state, viewModel = viewModel, onShare = onShare)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ReferenceBaselineCard(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CompareArrows,
                    contentDescription = null,
                    tint = WarmAmber,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Nina INT8 Reference Baseline",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = "Bundled reference WAV from README-PERBANDINGAN-ID (nina-int8 v2.6.0, speed 1.0, max 1000 chars/seg, 250 ms pause, 22,050 Hz PCM16).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            WaveformAudioPlayerCard(
                title = state.referenceInfo.title,
                subtitle = String.format(
                    Locale.US,
                    "Reference WAV • %.2f s • %d Hz",
                    state.referenceInfo.durationSec,
                    state.referenceInfo.sampleRate,
                ),
                sourceId = ArboTtsViewModel.REFERENCE_SOURCE_ID,
                waveformBins = state.referenceInfo.waveformBins,
                durationSec = state.referenceInfo.durationSec,
                playbackState = state.playbackState,
                accentColor = WarmAmber,
                onTogglePlay = { viewModel.togglePlayReference() },
                onSeek = { viewModel.seekAudio(ArboTtsViewModel.REFERENCE_SOURCE_ID, it) },
                playButtonTestTag = "play_reference_button",
            )
        }
    }
}

@Composable
private fun ChapterScriptCard(
    state: ArboUiState,
    plannedSegmentCount: Int,
    onOpenTxt: () -> Unit,
    viewModel: ArboTtsViewModel,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CHAPTER INPUT SCRIPT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onOpenTxt,
                        modifier = Modifier.testTag("open_chapter_txt_button"),
                    ) {
                        Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Load .txt")
                    }
                    TextButton(
                        onClick = {
                            val app = viewModel.getApplication<android.app.Application>()
                            val text = runCatching {
                                app.assets.open("example/kesiapan_raspberry_pi.txt").bufferedReader().use { it.readText() }
                            }.getOrDefault("")
                            if (text.isNotEmpty()) viewModel.setChapterText(text)
                        },
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset")
                    }
                }
            }

            OutlinedTextField(
                value = state.chapterText,
                onValueChange = { viewModel.setChapterText(it) },
                minLines = 5,
                maxLines = 9,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_text_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${state.chapterText.length} characters",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$plannedSegmentCount chunk(s) @ max ${state.chapterMaxChars} chars",
                    style = MaterialTheme.typography.labelMedium,
                    color = AcousticCyan,
                )
            }
        }
    }
}

@Composable
private fun ChapterParametersCard(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "STREAMING CHAPTER SETTINGS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(TtsTier.PARADEE_NANO, TtsTier.NINA_INT8, TtsTier.OMAR_INT8, TtsTier.NINA_FP32).forEach { tier ->
                    val avail = state.modelAvailability[tier]
                    val ready = avail is ModelAvailability.BundledReady || avail is ModelAvailability.Downloaded
                    FilterChip(
                        selected = state.chapterTier == tier,
                        onClick = { viewModel.selectChapterTier(tier) },
                        label = {
                            Text(
                                text = if (ready) tier.displayName else "${tier.displayName} (DL)",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Max Chars / Segment", style = MaterialTheme.typography.bodyMedium)
                    Text("${state.chapterMaxChars} chars", style = MaterialTheme.typography.labelMedium, color = AcousticCyan)
                }
                Slider(
                    value = state.chapterMaxChars.toFloat(),
                    onValueChange = { viewModel.setChapterMaxChars((it / 50f).toInt() * 50) },
                    valueRange = 200f..1500f,
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Inter-Segment Pause", style = MaterialTheme.typography.bodyMedium)
                    Text("${state.chapterPauseMs} ms", style = MaterialTheme.typography.labelMedium, color = AcousticCyan)
                }
                Slider(
                    value = state.chapterPauseMs.toFloat(),
                    onValueChange = { viewModel.setChapterPauseMs((it / 50f).toInt() * 50) },
                    valueRange = 0f..600f,
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Chapter Speed", style = MaterialTheme.typography.bodyMedium)
                    Text(String.format(Locale.US, "%.2fx", state.chapterSpeed), style = MaterialTheme.typography.labelMedium, color = AcousticCyan)
                }
                Slider(
                    value = state.chapterSpeed,
                    onValueChange = { viewModel.setChapterSpeed(it) },
                    valueRange = 0.75f..1.25f,
                )
            }

            if (state.chapterProgress.isRunning) {
                val total = state.chapterProgress.totalSegments.coerceAtLeast(1)
                val curr = state.chapterProgress.currentSegment.coerceIn(0, total)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = state.chapterProgress.statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AcousticCyan,
                    )
                    LinearProgressIndicator(
                        progress = { curr.toFloat() / total.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            state.errorMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { viewModel.clearError() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss error")
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.synthesizeChapter() },
                enabled = !state.chapterProgress.isRunning,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AcousticEmerald,
                    contentColor = Color(0xFF06160D),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("synthesize_chapter_button"),
            ) {
                Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Synthesize Chapter WAV", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ChapterOutputComparisonCard(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
    onShare: (String) -> Unit,
) {
    val result = state.chapterResult ?: return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WaveformAudioPlayerCard(
            title = "Your Chapter Synthesis (${result.tier.displayName})",
            subtitle = "${result.segmentCount} segments • ${result.sampleRate} Hz PCM16",
            sourceId = result.wavPath,
            waveformBins = result.waveformBins,
            durationSec = result.durationSec,
            playbackState = state.playbackState,
            accentColor = AcousticEmerald,
            onTogglePlay = { viewModel.togglePlayFile(result.wavPath) },
            onSeek = { viewModel.seekAudio(result.wavPath, it) },
            onShare = { onShare(result.wavPath) },
            playButtonTestTag = "play_chapter_button",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricBadge(
                label = "SYNTH DUR",
                value = String.format(Locale.US, "%.2f s", result.durationSec),
                valueColor = AcousticEmerald,
                modifier = Modifier.weight(1f),
            )
            MetricBadge(
                label = "REF NINA",
                value = String.format(Locale.US, "%.2f s", state.referenceInfo.durationSec),
                valueColor = WarmAmber,
                modifier = Modifier.weight(1f),
            )
            MetricBadge(
                label = "RTF",
                value = String.format(Locale.US, "%.3fx", result.rtf),
                valueColor = AcousticCyan,
                modifier = Modifier.weight(1f),
            )
        }

        OutlinedButton(
            onClick = { onShare(result.wavPath) },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize(),
        ) {
            Text("Export Chapter WAV for Side-by-Side Analysis")
        }
    }
}
