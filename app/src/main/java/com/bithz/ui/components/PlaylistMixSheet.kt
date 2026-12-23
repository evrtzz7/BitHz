package com.bithz.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bithz.R
import com.bithz.playback.smart.MixStyle
import com.bithz.playback.smart.MixVolumeCurve
import com.bithz.playback.smart.PlaylistMixConfig
import kotlin.math.roundToInt

private val MixObsidianSurface = Color(0xFF111119)
private val MixObsidianElevated = Color(0xFF1C1C26)
private val MixViolet = Color(0xFF9D6BFF)
private val MixVioletSoft = Color(0xFFC0A2FF)
private val MixTextPrimary = Color(0xFFF5F5FA)
private val MixTextSecondary = Color(0xFF9B9BB0)

/**
 * Per-playlist Mix customizer modal (Obsidian Violet, zero heavy blur).
 * Mirrors Spotify's Mix controls: Auto vs Custom presets (Fade, Rise, Club Blend,
 * Filter Sweep, Gapless), bar length (2/4/8/16), fine overlap duration (0-12s),
 * volume curve, EQ bass swap, BPM sync, Camelot key awareness, and filter sweep.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlaylistMixSheet(
    playlistTitle: String,
    initialConfig: PlaylistMixConfig?,
    onSave: (PlaylistMixConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var enabled by remember(initialConfig) { mutableStateOf(initialConfig?.enabled ?: false) }
    var style by remember(initialConfig) { mutableStateOf(initialConfig?.style ?: MixStyle.AUTO) }
    var durationSeconds by remember(initialConfig) {
        mutableIntStateOf(initialConfig?.durationSeconds ?: style.defaultDurationSeconds)
    }
    var barsLength by remember(initialConfig) {
        mutableIntStateOf(initialConfig?.barsLength ?: style.defaultBars)
    }
    var volumeCurve by remember(initialConfig) {
        mutableStateOf(initialConfig?.volumeCurve ?: MixVolumeCurve.SMOOTH)
    }
    var bassSwap by remember(initialConfig) { mutableStateOf(initialConfig?.bassSwap ?: true) }
    var beatMatch by remember(initialConfig) { mutableStateOf(initialConfig?.beatMatch ?: true) }
    var keyMatch by remember(initialConfig) { mutableStateOf(initialConfig?.keyMatch ?: true) }
    var filterSweep by remember(initialConfig) { mutableStateOf(initialConfig?.filterSweep ?: true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MixObsidianSurface,
        contentColor = MixTextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.playlist_mix_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MixTextPrimary,
                    )
                    Text(
                        text = playlistTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MixTextSecondary,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MixTextPrimary,
                        checkedTrackColor = MixViolet,
                        uncheckedTrackColor = MixObsidianElevated,
                    ),
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.playlist_mix_style_label),
                style = MaterialTheme.typography.labelLarge,
                color = MixTextSecondary,
            )
            Spacer(Modifier.height(8.dp))

            val styleLabels = listOf(
                MixStyle.AUTO to stringResource(R.string.mix_style_auto),
                MixStyle.FADE to "Fade",
                MixStyle.RISE to "Rise",
                MixStyle.CLUB_BLEND to stringResource(R.string.mix_style_club_blend),
                MixStyle.FILTER_SWEEP to stringResource(R.string.mix_style_filter_sweep),
                MixStyle.GAPLESS to stringResource(R.string.mix_style_gapless),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for ((candidate, labelText) in styleLabels) {
                    val selected = style == candidate
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MixViolet.copy(alpha = 0.22f) else MixObsidianElevated,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) MixViolet else Color(0xFF2B2B3A),
                        ),
                        modifier = Modifier.clickable(enabled = enabled) {
                            style = candidate
                            durationSeconds = candidate.defaultDurationSeconds
                            barsLength = candidate.defaultBars
                            volumeCurve = when (candidate) {
                                MixStyle.RISE -> MixVolumeCurve.RISE
                                MixStyle.FILTER_SWEEP -> MixVolumeCurve.CUT
                                else -> MixVolumeCurve.SMOOTH
                            }
                        },
                    ) {
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MixVioletSoft else MixTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Compassos (BPM)",
                style = MaterialTheme.typography.labelLarge,
                color = MixTextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val barOptions = listOf(2, 4, 8, 16)
                for (bars in barOptions) {
                    val selected = barsLength == bars && style != MixStyle.GAPLESS
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MixViolet.copy(alpha = 0.22f) else MixObsidianElevated,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) MixViolet else Color(0xFF2B2B3A),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = enabled && style != MixStyle.GAPLESS) {
                                barsLength = bars
                                durationSeconds = when (bars) {
                                    2 -> 4
                                    4 -> 6
                                    8 -> 8
                                    else -> 12
                                }
                            },
                    ) {
                        Text(
                            text = "${bars}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MixVioletSoft else MixTextSecondary,
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Curva de volume",
                style = MaterialTheme.typography.labelLarge,
                color = MixTextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val curveOptions = listOf(
                    MixVolumeCurve.SMOOTH to "Suave",
                    MixVolumeCurve.CUT to "Corte",
                    MixVolumeCurve.RISE to "Subida",
                )
                for ((curve, label) in curveOptions) {
                    val selected = volumeCurve == curve
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MixViolet.copy(alpha = 0.22f) else MixObsidianElevated,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) MixViolet else Color(0xFF2B2B3A),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = enabled && style != MixStyle.GAPLESS) {
                                volumeCurve = curve
                            },
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MixVioletSoft else MixTextSecondary,
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.playlist_mix_duration_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MixTextPrimary,
                )
                Text(
                    text = if (style == MixStyle.GAPLESS || durationSeconds == 0) {
                        stringResource(R.string.off)
                    } else {
                        "${durationSeconds}s"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MixVioletSoft,
                )
            }
            Slider(
                value = if (style == MixStyle.GAPLESS) 0f else durationSeconds.toFloat(),
                onValueChange = { durationSeconds = it.roundToInt().coerceIn(0, 12) },
                valueRange = 0f..12f,
                steps = 11,
                enabled = enabled && style != MixStyle.GAPLESS,
                colors = SliderDefaults.colors(
                    thumbColor = MixVioletSoft,
                    activeTrackColor = MixViolet,
                    inactiveTrackColor = MixObsidianElevated,
                ),
            )

            Spacer(Modifier.height(6.dp))

            MixToggleRow(
                label = stringResource(R.string.playlist_mix_bass_swap),
                checked = bassSwap,
                enabled = enabled && style != MixStyle.GAPLESS,
                onCheckedChange = { bassSwap = it },
            )
            MixToggleRow(
                label = stringResource(R.string.playlist_mix_beat_match),
                checked = beatMatch,
                enabled = enabled && style != MixStyle.GAPLESS,
                onCheckedChange = { beatMatch = it },
            )
            MixToggleRow(
                label = "Compatibilidade de tom (Camelot)",
                checked = keyMatch,
                enabled = enabled && style != MixStyle.GAPLESS,
                onCheckedChange = { keyMatch = it },
            )
            MixToggleRow(
                label = stringResource(R.string.playlist_mix_filter_sweep),
                checked = filterSweep,
                enabled = enabled && style != MixStyle.GAPLESS,
                onCheckedChange = { filterSweep = it },
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = MixTextSecondary,
                    )
                }
                Button(
                    onClick = {
                        onSave(
                            PlaylistMixConfig(
                                enabled = enabled,
                                style = style,
                                durationSeconds = if (style == MixStyle.GAPLESS) 0 else durationSeconds,
                                barsLength = if (style == MixStyle.GAPLESS) 0 else barsLength,
                                volumeCurve = volumeCurve,
                                bassSwap = bassSwap,
                                beatMatch = beatMatch,
                                keyMatch = keyMatch,
                                filterSweep = filterSweep,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MixViolet,
                        contentColor = MixTextPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MixToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) MixTextPrimary else MixTextSecondary,
        )
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MixTextPrimary,
                checkedTrackColor = MixViolet,
                uncheckedTrackColor = MixObsidianElevated,
            ),
        )
    }
}
