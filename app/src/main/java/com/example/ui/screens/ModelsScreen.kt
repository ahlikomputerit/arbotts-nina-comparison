package com.example.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ModelAvailability
import com.example.data.model.SpeakerPersona
import com.example.data.model.TtsTier
import com.example.ui.ArboTtsViewModel
import com.example.ui.ArboUiState
import com.example.ui.theme.AcousticCyan
import com.example.ui.theme.AcousticEmerald
import com.example.ui.theme.WarmAmber
import java.util.Locale

@Composable
fun ModelsScreen(
    state: ArboUiState,
    viewModel: ArboTtsViewModel,
    onSelectTierAndOpenStudio: (TtsTier) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "ONNX Model Tiers",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Paradee-8M Nano (8.6 MB) is bundled offline. Download Nina & Omar v2.6/v2.7 weights directly from GitHub Releases.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            TtsTier.entries.forEach { tier ->
                val avail = state.modelAvailability[tier] ?: ModelAvailability.NotDownloaded
                TierManagerCard(
                    tier = tier,
                    availability = avail,
                    isActive = state.selectedTier == tier,
                    onDownload = { viewModel.downloadModel(tier) },
                    onCancel = { viewModel.cancelDownload(tier) },
                    onDelete = { viewModel.deleteModel(tier) },
                    onUse = { onSelectTierAndOpenStudio(tier) },
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Studio Voice Personas (7)",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Calibrated DSP acoustic profiles from configs/speakers.json applied on Standard/Small/Paradee synthesis.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            state.personas.forEach { persona ->
                PersonaDirectoryCard(persona = persona, isSelected = state.selectedSpeaker.key == persona.key)
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TierManagerCard(
    tier: TtsTier,
    availability: ModelAvailability,
    isActive: Boolean,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onUse: () -> Unit,
) {
    val isReady = availability is ModelAvailability.BundledReady || availability is ModelAvailability.Downloaded
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isActive) AcousticCyan else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp),
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = if (isReady) AcousticEmerald else AcousticCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = tier.displayName,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isReady) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = tier.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isReady) AcousticEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = tier.architecture,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "${String.format(Locale.US, "%.2f", tier.sizeMb)} MB • ${String.format(Locale.US, "%.2f", tier.paramsM)}M params • ${tier.sampleRate} Hz",
                style = MaterialTheme.typography.labelMedium,
                color = AcousticCyan,
            )

            when (availability) {
                is ModelAvailability.BundledReady -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AcousticEmerald, modifier = Modifier.size(16.dp))
                            Text("Ready Offline (Bundled)", style = MaterialTheme.typography.bodyMedium, color = AcousticEmerald)
                        }
                        OutlinedButton(
                            onClick = onUse,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(if (isActive) "Active" else "Use in Studio")
                        }
                    }
                }
                is ModelAvailability.Downloaded -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AcousticEmerald, modifier = Modifier.size(16.dp))
                            val mb = availability.sizeBytes / (1024.0 * 1024.0)
                            Text(String.format(Locale.US, "Cached (%.1f MB)", mb), style = MaterialTheme.typography.bodyMedium, color = AcousticEmerald)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_model),
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                            OutlinedButton(
                                onClick = onUse,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(if (isActive) "Active" else "Use in Studio")
                            }
                        }
                    }
                }
                is ModelAvailability.Downloading -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = String.format(Locale.US, "Downloading %.1f / %.1f MB", availability.downloadedMb, availability.totalMb),
                                style = MaterialTheme.typography.labelMedium,
                                color = AcousticCyan,
                            )
                            IconButton(onClick = onCancel, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel download")
                            }
                        }
                        LinearProgressIndicator(
                            progress = { availability.progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                is ModelAvailability.NotDownloaded -> {
                    Button(
                        onClick = onDownload,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("download_tier_${tier.id}"),
                    ) {
                        Icon(
                            Icons.Filled.CloudDownload,
                            contentDescription = stringResource(R.string.cd_download_model),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Download ${tier.modelFileName} (${String.format(Locale.US, "%.1f", tier.sizeMb)} MB)")
                    }
                }
                is ModelAvailability.Error -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = availability.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(onClick = onDownload, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonaDirectoryCard(
    persona: SpeakerPersona,
    isSelected: Boolean,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isSelected) AcousticCyan else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            ),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = null,
                        tint = AcousticCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${persona.displayName} — ${persona.role}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Text(
                    text = persona.gender.uppercase(Locale.ROOT),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmAmber,
                )
            }
            Text(
                text = persona.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val recipe = persona.dspRecipe
            val dspSummary = buildList {
                if (recipe.pitchShiftSemitones != 0f) add("pitch ${recipe.pitchShiftSemitones} st")
                recipe.presenceBoostHz?.let { add("presence +${(recipe.presenceGain * 100).toInt()}% @ ${it.toInt()} Hz") }
                recipe.lowpassWarmthHz?.let { add("warmth LP ${it.toInt()} Hz") }
            }.ifEmpty { listOf("unmodified native broadcast timbre") }.joinToString(" • ")

            Text(
                text = "DSP: $dspSummary",
                style = MaterialTheme.typography.labelMedium,
                color = AcousticEmerald,
            )
        }
    }
}
