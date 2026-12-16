package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ModelAvailability
import com.example.data.model.SpeakerPersona
import com.example.data.model.TtsTier
import com.example.ui.ArboTtsViewModel
import com.example.ui.ArboUiState
import com.example.ui.components.MetricBadge
import com.example.ui.components.WaveformAudioPlayerCard
import com.example.ui.theme.AcousticCyan
import com.example.ui.theme.AcousticEmerald
import com.example.ui.theme.WarmAmber
import java.util.Locale

@Composable
fun StudioScreen(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
    isExpandedWidth: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val onShare: (String) -> Unit = { path ->
        viewModel.createShareWavIntent(path)?.let { intent ->
            context.startActivity(Intent.createChooser(intent, "Share WAV Audio"))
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
                        .weight(1.15f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    StudioHeroHeader(state = state, viewModel = viewModel)
                    PresetsAndInputCard(state = state, viewModel = viewModel)
                    TierAndPersonaCard(state = state, viewModel = viewModel)
                    ProsodyControlsCard(state = state, viewModel = viewModel)
                }
                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SynthesizeActionArea(state = state, viewModel = viewModel)
                    StudioOutputArea(state = state, viewModel = viewModel, onShare = onShare)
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
                StudioHeroHeader(state = state, viewModel = viewModel)
                PresetsAndInputCard(state = state, viewModel = viewModel)
                TierAndPersonaCard(state = state, viewModel = viewModel)
                ProsodyControlsCard(state = state, viewModel = viewModel)
                SynthesizeActionArea(state = state, viewModel = viewModel)
                StudioOutputArea(state = state, viewModel = viewModel, onShare = onShare)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StudioHeroHeader(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_studio_banner),
                contentDescription = stringResource(R.string.cd_studio_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEE0D1117),
                                Color(0xCC0D1117),
                                Color(0x660D1117),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "ArboTTS Studio",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "v2.7 ONNX",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "On-device Indonesian & English TTS Engine",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val langs = listOf("id" to "🇮🇩 ID", "en" to "🇬🇧 EN")
                    SingleChoiceSegmentedButtonRow {
                        langs.forEachIndexed { idx, (code, label) ->
                            SegmentedButton(
                                selected = state.selectedLang == code,
                                onClick = { viewModel.selectLang(code) },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = langs.size),
                                modifier = Modifier.testTag("lang_toggle_$code"),
                            ) {
                                Text(label, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${state.selectedTier.sampleRate / 1000.0} kHz",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetsAndInputCard(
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
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "QUICK PRESETS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.presets.forEach { preset ->
                    FilterChip(
                        selected = state.inputText == preset.text,
                        onClick = { viewModel.applyPreset(preset) },
                        label = {
                            Text(
                                text = "${preset.lang.uppercase(Locale.ROOT)} • ${preset.label}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("preset_${preset.id}"),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = state.inputText,
                onValueChange = { viewModel.setInputText(it) },
                label = { Text("Speech Text (${state.selectedLang.uppercase(Locale.ROOT)})") },
                placeholder = { Text("Type Indonesian or English text to synthesize...") },
                minLines = 3,
                maxLines = 6,
                trailingIcon = {
                    if (state.inputText.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.setInputText("") },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear text")
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_text_input"),
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val wordCount = state.inputText.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
                Text(
                    text = "${state.inputText.length} chars • $wordCount words",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                TextButton(
                    onClick = { viewModel.toggleLinguisticPreview() },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("toggle_g2p_preview"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("G2P & Normalizer", style = MaterialTheme.typography.labelMedium)
                    Icon(
                        imageVector = if (state.showLinguisticPreview) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AnimatedVisibility(visible = state.showLinguisticPreview) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Normalized Text:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = state.normalizedPreview.ifBlank { "—" },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "IPA Phonemes (Pepet /ə/ vs Taling /e/):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = state.ipaPreview.ifBlank { "—" },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TierAndPersonaCard(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
) {
    val selectedAvail = state.modelAvailability[state.selectedTier] ?: ModelAvailability.NotDownloaded

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "ENGINE TIER",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TtsTier.entries.forEach { tier ->
                    val avail = state.modelAvailability[tier] ?: ModelAvailability.NotDownloaded
                    val isReady = avail is ModelAvailability.BundledReady || avail is ModelAvailability.Downloaded
                    val isSelected = state.selectedTier == tier
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectTier(tier) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isReady -> AcousticEmerald
                                            avail is ModelAvailability.Downloading -> AcousticCyan
                                            else -> MaterialTheme.colorScheme.outline
                                        }
                                    )
                            )
                        },
                        label = {
                            Text(
                                text = "${tier.displayName} (${String.format(Locale.US, "%.1f", tier.sizeMb)} MB)",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("tier_chip_${tier.id}"),
                    )
                }
            }

            // Inline download banner if selected tier needs download
            when (selectedAvail) {
                is ModelAvailability.NotDownloaded -> {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AcousticCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${state.selectedTier.displayName} weights not cached",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Download ${state.selectedTier.sizeMb} MB from official GitHub Release ${state.selectedTier.releaseTag}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.downloadModel(state.selectedTier) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("inline_download_button"),
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Download")
                            }
                        }
                    }
                }
                is ModelAvailability.Downloading -> {
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Downloading ${state.selectedTier.displayName}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AcousticCyan,
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f / %.1f MB", selectedAvail.downloadedMb, selectedAvail.totalMb),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { selectedAvail.progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                is ModelAvailability.Error -> {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = selectedAvail.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(onClick = { viewModel.downloadModel(state.selectedTier) }) {
                            Text("Retry")
                        }
                    }
                }
                else -> Unit
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "VOICE PERSONA (${state.personas.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.selectedTier.isNative22k) {
                    Text(
                        text = "Native 22kHz timbre active",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmber,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.personas.forEach { persona ->
                    PersonaPill(
                        persona = persona,
                        selected = state.selectedSpeaker.key == persona.key,
                        onClick = { viewModel.selectSpeaker(persona) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonaPill(
    persona: SpeakerPersona,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("persona_${persona.key}"),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.RecordVoiceOver,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Column {
                Text(
                    text = persona.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (persona.gender == "male") "Male" else "Female",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProsodyControlsCard(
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
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SPEECH TEMPO (SPEED)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = String.format(Locale.US, "%.2fx", state.speed),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = state.speed,
                onValueChange = { viewModel.setSpeed(it) },
                valueRange = 0.50f..1.50f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("speed_slider"),
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CPU THREADS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..4).forEach { count ->
                        FilterChip(
                            selected = state.numThreads == count,
                            onClick = { viewModel.setNumThreads(count) },
                            label = { Text("${count}T", style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("threads_$count"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SynthesizeActionArea(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
            onClick = { viewModel.synthesizeStudio() },
            enabled = !state.isSynthesizing,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AcousticEmerald,
                contentColor = Color(0xFF06160D),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .minimumInteractiveComponentSize()
                .testTag("synthesize_button"),
        ) {
            if (state.isSynthesizing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = Color(0xFF06160D),
                )
                Spacer(Modifier.width(10.dp))
                Text("Synthesizing on CPU (${state.numThreads}T)...", style = MaterialTheme.typography.labelLarge)
            } else {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Synthesize Speech", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun StudioOutputArea(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
    onShare: (String) -> Unit,
) {
    val result = state.studioResult
    if (result == null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_waveform),
                    contentDescription = stringResource(R.string.cd_empty_waveform),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = AcousticCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Ready for On-Device Inference",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Paradee-8M Nano (24 kHz) is bundled offline. Tap Synthesize Speech to generate and inspect the WAV waveform.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WaveformAudioPlayerCard(
                title = "${result.tier.displayName} • ${result.speaker.displayName}",
                subtitle = "${result.sampleRate} Hz PCM16 • ${result.lang.uppercase(Locale.ROOT)} • ${result.segmentCount} seg",
                sourceId = result.wavPath,
                waveformBins = result.waveformBins,
                durationSec = result.durationSec,
                playbackState = state.playbackState,
                accentColor = AcousticCyan,
                onTogglePlay = { viewModel.togglePlayFile(result.wavPath) },
                onSeek = { viewModel.seekAudio(result.wavPath, it) },
                onShare = { onShare(result.wavPath) },
                playButtonTestTag = "studio_play_button",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricBadge(
                    label = "LATENCY",
                    value = String.format(Locale.US, "%.0f ms", result.latencyMs),
                    valueColor = AcousticCyan,
                    modifier = Modifier.weight(1f),
                )
                MetricBadge(
                    label = "DURATION",
                    value = String.format(Locale.US, "%.2f s", result.durationSec),
                    valueColor = AcousticEmerald,
                    modifier = Modifier.weight(1f),
                )
                MetricBadge(
                    label = "RTF",
                    value = String.format(Locale.US, "%.3fx", result.rtf),
                    valueColor = WarmAmber,
                    modifier = Modifier.weight(1f),
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = AcousticEmerald,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "IPA: ${result.ipaPreview}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
