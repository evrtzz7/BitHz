package com.bithz.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.bithz.data.model.Song
import com.bithz.playback.smart.MixEffectMode
import com.bithz.playback.smart.MixEqMode
import com.bithz.playback.smart.MixStyle
import com.bithz.playback.smart.MixVolumeCurve
import com.bithz.playback.smart.PlaylistMixConfig
import com.bithz.playback.smart.TrackTransitionConfig
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

private val MxBg = Color(0xFF0A0A0E)
private val MxSurface = Color(0xFF14141C)
private val MxPillBg = Color(0xFF1B1B26)
private val MxBorder = Color(0xFF282838)
private val MxGreen = Color(0xFF1DB954)
private val MxViolet = Color(0xFF9D6BFF)
private val MxVioletSoft = Color(0xFFC0A2FF)
private val MxTextPrimary = Color(0xFFF5F5FA)
private val MxTextSecondary = Color(0xFF9494AA)

private val CAMELOT_KEYS = listOf(
    "1A" to Color(0xFF2EC4B6),
    "2A" to Color(0xFF3A86FF),
    "3A" to Color(0xFF7AE582),
    "4A" to Color(0xFFF4A261),
    "5A" to Color(0xFFE76F51),
    "6A" to Color(0xFFE63946),
    "7A" to Color(0xFF9B5DE5),
    "8B" to Color(0xFFFF4D8D),
    "9B" to Color(0xFF7B61FF),
    "10A" to Color(0xFF38B6FF),
    "11B" to Color(0xFF00C2D1),
    "12B" to Color(0xFF52B788),
)

private fun estimateTrackMeta(song: Song): Pair<Int, Pair<String, Color>> {
    val seed = abs((song.videoId + song.title).hashCode())
    val bpm = 92 + (seed % 74) // Realistic 92..165 bpm range
    val key = CAMELOT_KEYS[seed % CAMELOT_KEYS.size]
    return bpm to key
}

/**
 * Full-screen Spotify-style Mix editor for any playlist:
 * 1) Overview list with BPM + Camelot Key badges and tappable `[Auto >]` pills between tracks.
 * 2) Visual Track A -> Track B transition editor with dual stacked waveforms, live volume
 *    envelope curve, center preview play button, bar selector (`2/4/8/16`),
 *    `Volume | EQ | Efeito` columns, and bottom `Auto | Fade | Rise | Blend` presets.
 */
@Composable
fun PlaylistMixSheet(
    playlistTitle: String,
    initialConfig: PlaylistMixConfig?,
    onSave: (PlaylistMixConfig) -> Unit,
    onDismiss: () -> Unit,
    songs: List<Song> = emptyList(),
) {
    var enabled by remember(initialConfig) { mutableStateOf(initialConfig?.enabled ?: true) }
    var defaultStyle by remember(initialConfig) { mutableStateOf(initialConfig?.style ?: MixStyle.AUTO) }
    var transitions by remember(initialConfig) { mutableStateOf(initialConfig?.transitions ?: emptyMap()) }
    var editingPairIndex by remember { mutableStateOf<Int?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MxBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val pairIdx = editingPairIndex
            if (pairIdx != null && pairIdx + 1 < songs.size) {
                val trackA = songs[pairIdx]
                val trackB = songs[pairIdx + 1]
                val key = "${trackA.videoId}->${trackB.videoId}"
                val initialTransition = transitions[key] ?: TrackTransitionConfig(
                    style = defaultStyle,
                    barsLength = if (defaultStyle.defaultBars > 0) defaultStyle.defaultBars else 4,
                    volumeCurve = initialConfig?.volumeCurve ?: MixVolumeCurve.SMOOTH,
                )
                TransitionEditorScreen(
                    trackA = trackA,
                    trackB = trackB,
                    initial = initialTransition,
                    onCancel = { editingPairIndex = null },
                    onSave = { updated ->
                        transitions = transitions.toMutableMap().apply { put(key, updated) }
                        enabled = true
                        editingPairIndex = null
                    },
                )
            } else {
                MixOverviewScreen(
                    playlistTitle = playlistTitle,
                    songs = songs,
                    enabled = enabled,
                    defaultStyle = defaultStyle,
                    transitions = transitions,
                    onToggleEnabled = { enabled = it },
                    onOpenTransition = { idx -> editingPairIndex = idx },
                    onClose = onDismiss,
                    onSaveAll = {
                        val base = initialConfig ?: PlaylistMixConfig()
                        val firstCustom = transitions.values.firstOrNull()
                        val resolvedStyle = firstCustom?.style ?: defaultStyle
                        onSave(
                            base.copy(
                                enabled = enabled,
                                style = resolvedStyle,
                                barsLength = firstCustom?.barsLength ?: resolvedStyle.defaultBars,
                                durationSeconds = firstCustom?.durationSeconds ?: resolvedStyle.defaultDurationSeconds,
                                volumeCurve = firstCustom?.volumeCurve ?: base.volumeCurve,
                                bassSwap = (firstCustom?.eqMode ?: MixEqMode.BASS_SWAP) != MixEqMode.NONE,
                                filterSweep = (firstCustom?.effectMode ?: MixEffectMode.LOW_PASS) != MixEffectMode.NONE,
                                transitions = transitions,
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun MixOverviewScreen(
    playlistTitle: String,
    songs: List<Song>,
    enabled: Boolean,
    defaultStyle: MixStyle,
    transitions: Map<String, TrackTransitionConfig>,
    onToggleEnabled: (Boolean) -> Unit,
    onOpenTransition: (Int) -> Unit,
    onClose: () -> Unit,
    onSaveAll: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Top bar matching Spotify's Edit playlist Mix screen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Fechar",
                    tint = MxTextPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mix",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MxTextPrimary,
                )
                Text(
                    text = playlistTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MxTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "Salvar",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (enabled) MxGreen else MxVioletSoft,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onSaveAll)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }

        // Compact enable strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MxSurface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mix ativo nesta playlist",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MxTextPrimary,
                )
                Text(
                    text = "Toque em Auto entre duas faixas para editar a transição.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MxTextSecondary,
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggleEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MxViolet,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = Color(0xFFB8B8CC),
                    uncheckedTrackColor = Color(0xFF232333),
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        }

        Spacer(Modifier.height(8.dp))

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Adicione músicas na playlist para editar as transições.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MxTextSecondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            ) {
                itemsIndexed(songs, key = { idx, s -> "${idx}_${s.videoId}" }) { idx, song ->
                    MixTrackRow(song = song, showHandle = true)
                    if (idx < songs.lastIndex) {
                        val next = songs[idx + 1]
                        val key = "${song.videoId}->${next.videoId}"
                        val cfg = transitions[key]
                        val label = cfg?.style?.displayName ?: defaultStyle.displayName
                        val isCustom = cfg != null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isCustom) MxViolet.copy(alpha = 0.24f) else MxGreen.copy(alpha = 0.16f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isCustom) MxViolet else MxGreen.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier.clickable { onOpenTransition(idx) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (isCustom) MxVioletSoft else MxGreen,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isCustom) MxVioletSoft else MxGreen,
                                    )
                                    if (cfg != null && cfg.barsLength > 0) {
                                        Text(
                                            text = "· ${cfg.barsLength}c",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MxVioletSoft.copy(alpha = 0.8f),
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = if (isCustom) MxVioletSoft else MxGreen,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MixTrackRow(
    song: Song,
    showHandle: Boolean,
) {
    val (bpm, keyPair) = remember(song.videoId, song.title) { estimateTrackMeta(song) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MxSurface),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MxTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MxTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$bpm bpm",
                style = MaterialTheme.typography.labelSmall,
                color = MxTextPrimary,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(keyPair.second)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = keyPair.first,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                    )
                }
                song.durationText?.takeIf { it.isNotBlank() }?.let { dur ->
                    Text(
                        text = dur,
                        style = MaterialTheme.typography.labelSmall,
                        color = MxTextSecondary,
                    )
                }
            }
        }
        if (showHandle) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.DragHandle,
                contentDescription = null,
                tint = MxTextSecondary.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun TransitionEditorScreen(
    trackA: Song,
    trackB: Song,
    initial: TrackTransitionConfig,
    onCancel: () -> Unit,
    onSave: (TrackTransitionConfig) -> Unit,
) {
    var style by remember(initial) { mutableStateOf(initial.style) }
    var barsLength by remember(initial) { mutableStateOf(initial.barsLength.takeIf { it > 0 } ?: 4) }
    var volumeCurve by remember(initial) { mutableStateOf(initial.volumeCurve) }
    var eqMode by remember(initial) { mutableStateOf(initial.eqMode) }
    var effectMode by remember(initial) { mutableStateOf(initial.effectMode) }
    var barsMenuOpen by remember { mutableStateOf(false) }
    var previewing by remember { mutableStateOf(false) }
    var playhead by remember { mutableFloatStateOf(0.5f) }

    LaunchedEffect(previewing) {
        if (previewing) {
            playhead = 0.35f
            while (previewing) {
                delay(40)
                playhead += 0.015f
                if (playhead >= 1f) playhead = 0.35f
            }
        } else {
            playhead = 0.5f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Top bar: Cancelar | Mix Beta | Salvar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Cancelar",
                style = MaterialTheme.typography.bodyMedium,
                color = MxTextPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MxGreen)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "Mix",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                )
            }
            Text(
                text = "Salvar",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MxGreen,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        onSave(
                            TrackTransitionConfig(
                                style = style,
                                barsLength = if (style == MixStyle.GAPLESS) 0 else barsLength,
                                volumeCurve = volumeCurve,
                                eqMode = eqMode,
                                effectMode = effectMode,
                            ),
                        )
                    }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            )
        }

        Spacer(Modifier.height(10.dp))

        // Track A (outgoing)
        MixTrackRow(song = trackA, showHandle = false)

        Spacer(Modifier.height(12.dp))

        // Dual stacked waveform with live overlap curve + centered play button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0F0F16)),
            contentAlignment = Alignment.Center,
        ) {
            DualWaveformCanvas(
                seedA = trackA.videoId.hashCode(),
                seedB = trackB.videoId.hashCode(),
                barsLength = barsLength,
                volumeCurve = volumeCurve,
                playhead = playhead,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 18.dp),
            )
            // Center play / stop preview circle (matching screenshot)
            Surface(
                shape = CircleShape,
                color = Color(0xFF0B0B10),
                border = BorderStroke(1.5.dp, Color(0xFF2E2E40)),
                modifier = Modifier
                    .size(46.dp)
                    .clickable { previewing = !previewing },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (previewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (previewing) "Parar prévia" else "Prévia da transição",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Bars selector pill centered below waveform (`2 compassos v`)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MxPillBg,
                    border = BorderStroke(1.dp, MxBorder),
                    modifier = Modifier.clickable { barsMenuOpen = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "$barsLength compassos",
                            style = MaterialTheme.typography.labelLarge,
                            color = MxTextPrimary,
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MxTextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                DropdownMenu(
                    expanded = barsMenuOpen,
                    onDismissRequest = { barsMenuOpen = false },
                ) {
                    listOf(2, 4, 8, 16).forEach { bars ->
                        DropdownMenuItem(
                            text = { Text("$bars compassos") },
                            onClick = {
                                barsLength = bars
                                barsMenuOpen = false
                            },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Track B (incoming)
        MixTrackRow(song = trackB, showHandle = false)

        Spacer(Modifier.height(14.dp))

        // 3-column selector tabs: Volume | EQ | Efeito (exact layout of Spotify Mix)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MxSurface)
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            ParamColumn(
                title = "Volume",
                value = volumeCurve.displayName,
                accent = MxVioletSoft,
                onClick = {
                    val vals = MixVolumeCurve.entries
                    volumeCurve = vals[(vals.indexOf(volumeCurve) + 1) % vals.size]
                },
                modifier = Modifier.weight(1f),
            )
            ParamColumn(
                title = "EQ",
                value = eqMode.displayName,
                accent = MxTextPrimary,
                onClick = {
                    val vals = MixEqMode.entries
                    eqMode = vals[(vals.indexOf(eqMode) + 1) % vals.size]
                },
                modifier = Modifier.weight(1f),
            )
            ParamColumn(
                title = "Efeito",
                value = effectMode.displayName,
                accent = MxTextPrimary,
                onClick = {
                    val vals = MixEffectMode.entries
                    effectMode = vals[(vals.indexOf(effectMode) + 1) % vals.size]
                },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(12.dp))

        // Bottom preset row: Auto | Fade | Rise | Blend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val presets = listOf(
                MixStyle.AUTO to "Auto",
                MixStyle.FADE to "Fade",
                MixStyle.RISE to "Rise",
                MixStyle.CLUB_BLEND to "Blend",
            )
            presets.forEach { (preset, label) ->
                val selected = style == preset
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) Color.White else MxPillBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clickable {
                            style = preset
                            barsLength = preset.defaultBars.takeIf { it > 0 } ?: 4
                            volumeCurve = when (preset) {
                                MixStyle.RISE -> MixVolumeCurve.RISE
                                MixStyle.FADE -> MixVolumeCurve.CUT
                                else -> MixVolumeCurve.SMOOTH
                            }
                            eqMode = when (preset) {
                                MixStyle.CLUB_BLEND -> MixEqMode.BASS_SWAP
                                else -> MixEqMode.NONE
                            }
                            effectMode = when (preset) {
                                MixStyle.RISE -> MixEffectMode.LOW_PASS
                                MixStyle.CLUB_BLEND -> MixEffectMode.HIGH_PASS
                                else -> MixEffectMode.LOW_PASS
                            }
                        },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        if (preset == MixStyle.AUTO) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (selected) Color.Black else MxTextPrimary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.Black else MxTextPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParamColumn(
    title: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "$value ⌄",
            style = MaterialTheme.typography.labelSmall,
            color = MxTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DualWaveformCanvas(
    seedA: Int,
    seedB: Int,
    barsLength: Int,
    volumeCurve: MixVolumeCurve,
    playhead: Float,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val barCount = 56
        val barGap = 2.dp.toPx()
        val barWidth = ((size.width - barGap * (barCount - 1)) / barCount).coerceAtLeast(2f)
        val halfH = size.height * 0.44f
        val topCenterY = size.height * 0.24f
        val botCenterY = size.height * 0.76f

        val overlapFraction = when (barsLength) {
            2 -> 0.24f
            4 -> 0.36f
            8 -> 0.50f
            16 -> 0.68f
            else -> 0.36f
        }
        val overlapStart = size.width * (0.5f - overlapFraction / 2f)
        val overlapEnd = size.width * (0.5f + overlapFraction / 2f)

        // Highlight overlap window
        drawRect(
            color = MxViolet.copy(alpha = 0.08f),
            topLeft = Offset(overlapStart, 0f),
            size = Size(overlapEnd - overlapStart, size.height),
        )

        // Outgoing Track A waveform (top)
        for (i in 0 until barCount) {
            val x = i * (barWidth + barGap)
            val norm = abs(sin((i + abs(seedA % 17)) * 0.47)).toFloat()
            val amp = (0.22f + 0.75f * norm) * halfH
            val faded = x > overlapStart
            drawRoundRect(
                color = if (faded) MxTextSecondary.copy(alpha = 0.45f) else MxTextPrimary.copy(alpha = 0.85f),
                topLeft = Offset(x, topCenterY - amp / 2f),
                size = Size(barWidth, amp),
                cornerRadius = CornerRadius(2f, 2f),
            )
        }

        // Incoming Track B waveform (bottom)
        for (i in 0 until barCount) {
            val x = i * (barWidth + barGap)
            val norm = abs(sin((i + abs(seedB % 23)) * 0.53)).toFloat()
            val amp = (0.22f + 0.75f * norm) * halfH
            val active = x >= overlapStart
            drawRoundRect(
                color = if (active) MxTextPrimary.copy(alpha = 0.82f) else MxTextSecondary.copy(alpha = 0.35f),
                topLeft = Offset(x, botCenterY - amp / 2f),
                size = Size(barWidth, amp),
                cornerRadius = CornerRadius(2f, 2f),
            )
        }

        // Volume curve line for Track A (fading out)
        val pathA = Path().apply {
            moveTo(0f, topCenterY - halfH * 0.38f)
            lineTo(overlapStart, topCenterY - halfH * 0.38f)
            when (volumeCurve) {
                MixVolumeCurve.CUT -> {
                    lineTo(overlapStart + (overlapEnd - overlapStart) * 0.8f, topCenterY - halfH * 0.38f)
                    lineTo(overlapEnd, topCenterY + halfH * 0.42f)
                }
                MixVolumeCurve.RISE -> {
                    quadraticBezierTo(
                        overlapStart + (overlapEnd - overlapStart) * 0.35f,
                        topCenterY - halfH * 0.32f,
                        overlapEnd,
                        topCenterY + halfH * 0.42f,
                    )
                }
                MixVolumeCurve.SMOOTH -> {
                    cubicTo(
                        overlapStart + (overlapEnd - overlapStart) * 0.4f,
                        topCenterY - halfH * 0.38f,
                        overlapStart + (overlapEnd - overlapStart) * 0.6f,
                        topCenterY + halfH * 0.42f,
                        overlapEnd,
                        topCenterY + halfH * 0.42f,
                    )
                }
            }
            lineTo(size.width, topCenterY + halfH * 0.42f)
        }
        drawPath(pathA, color = MxVioletSoft, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

        // Volume curve line for Track B (fading in)
        val pathB = Path().apply {
            moveTo(0f, botCenterY + halfH * 0.42f)
            lineTo(overlapStart, botCenterY + halfH * 0.42f)
            when (volumeCurve) {
                MixVolumeCurve.CUT -> {
                    lineTo(overlapStart + (overlapEnd - overlapStart) * 0.2f, botCenterY - halfH * 0.38f)
                    lineTo(overlapEnd, botCenterY - halfH * 0.38f)
                }
                MixVolumeCurve.RISE -> {
                    quadraticBezierTo(
                        overlapStart + (overlapEnd - overlapStart) * 0.65f,
                        botCenterY + halfH * 0.32f,
                        overlapEnd,
                        botCenterY - halfH * 0.38f,
                    )
                }
                MixVolumeCurve.SMOOTH -> {
                    cubicTo(
                        overlapStart + (overlapEnd - overlapStart) * 0.4f,
                        botCenterY + halfH * 0.42f,
                        overlapStart + (overlapEnd - overlapStart) * 0.6f,
                        botCenterY - halfH * 0.38f,
                        overlapEnd,
                        botCenterY - halfH * 0.38f,
                    )
                }
            }
            lineTo(size.width, botCenterY - halfH * 0.38f)
        }
        drawPath(pathB, color = MxGreen, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

        // Center divider & vertical playhead
        val headX = size.width * playhead.coerceIn(0f, 1f)
        drawLine(
            color = Color.White,
            start = Offset(headX, 0f),
            end = Offset(headX, size.height),
            strokeWidth = 2.dp.toPx(),
        )
    }
}
