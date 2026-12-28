package com.bithz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bithz.data.settings.PlaylistMixConfig
import com.bithz.data.settings.PlaylistMixEnergy
import com.bithz.data.settings.PlaylistMixSettings
import com.bithz.data.settings.PlaylistMixStyle
import kotlin.math.roundToInt

/**
 * Painel inferior para ativar e personalizar o Mix / AutoMix de uma playlist específica.
 * Leve (sem blur pesado), 100% em português.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlaylistMixSheet(
    playlistId: String,
    playlistName: String,
    onDismiss: () -> Unit,
    onSaved: (PlaylistMixConfig) -> Unit = {},
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var config by remember(playlistId) { mutableStateOf(PlaylistMixSettings.get(playlistId)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Mix da playlist",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.W700,
            )
            Text(
                text = playlistName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ativar Mix nesta playlist",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.W600,
                    )
                    Text(
                        text = if (config.enabled) "Substitui o crossfade global enquanto esta playlist toca"
                        else "Seguindo a configuração global de reprodução",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = config.enabled,
                    onCheckedChange = { config = config.copy(enabled = it) },
                )
            }

            if (config.enabled) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Estilo de transição",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.W600,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PlaylistMixStyle.entries.forEach { style ->
                            FilterChip(
                                selected = config.style == style,
                                onClick = { config = config.copy(style = style) },
                                label = { Text(style.labelPtBr) },
                            )
                        }
                    }
                    Text(
                        text = config.style.descriptionPtBr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Duração da sobreposição",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.W600,
                        )
                        Text(
                            text = "${config.overlapSeconds}s",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.W700,
                        )
                    }
                    Slider(
                        value = config.overlapSeconds.toFloat(),
                        onValueChange = { config = config.copy(overlapSeconds = it.roundToInt()) },
                        valueRange = 2f..12f,
                        steps = 9,
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Ponto de transição (antes do fim)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.W600,
                        )
                        Text(
                            text = if (config.transitionPointSeconds == 0) "Automático"
                            else "${config.transitionPointSeconds}s",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.W700,
                        )
                    }
                    Slider(
                        value = config.transitionPointSeconds.toFloat(),
                        onValueChange = { config = config.copy(transitionPointSeconds = it.roundToInt()) },
                        valueRange = 0f..30f,
                        steps = 29,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Energia / EQ da mistura",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.W600,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PlaylistMixEnergy.entries.forEach { energy ->
                            FilterChip(
                                selected = config.energy == energy,
                                onClick = { config = config.copy(energy = energy) },
                                label = { Text(energy.labelPtBr) },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        PlaylistMixSettings.clear(playlistId)
                        onSaved(PlaylistMixConfig())
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Redefinir")
                }
                Button(
                    onClick = {
                        PlaylistMixSettings.set(playlistId, config)
                        onSaved(config)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Salvar")
                }
            }
        }
    }
}
