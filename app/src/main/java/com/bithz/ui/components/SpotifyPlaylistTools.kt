package com.bithz.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bithz.data.spotify.SpotifyLibrary
import com.bithz.data.spotify.SpotifyTrack
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val ToolsSurface = Color(0xFF111119)
private val ToolsElevated = Color(0xFF1C1C26)
private val ToolsViolet = Color(0xFF9D6BFF)
private val ToolsVioletSoft = Color(0xFFC0A2FF)
private val ToolsGreen = Color(0xFF1DB954)
private val ToolsTextPrimary = Color(0xFFF5F5FA)
private val ToolsTextSecondary = Color(0xFF9B9BB0)

enum class PlaylistSortMode(val label: String) {
    RECENT("Adicionadas recentemente"),
    TITLE("Título"),
    ARTIST("Artista"),
    ALBUM("Álbum"),
}

@Composable
fun SpotifyPlaylistToolbarRow(
    filterActive: Boolean,
    selectActive: Boolean,
    onAddClick: () -> Unit,
    onFilterClick: () -> Unit,
    onSortClick: () -> Unit,
    onSelectClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToolbarPill(
            icon = Icons.Rounded.Add,
            label = "Adicionar",
            active = false,
            onClick = onAddClick,
        )
        ToolbarPill(
            icon = Icons.Rounded.FilterList,
            label = "Filtrar",
            active = filterActive,
            onClick = onFilterClick,
        )
        ToolbarPill(
            icon = Icons.Rounded.SwapVert,
            label = "Ordenar",
            active = false,
            onClick = onSortClick,
        )
        ToolbarPill(
            icon = Icons.Rounded.CheckCircle,
            label = "Selecionar",
            active = selectActive,
            onClick = onSelectClick,
        )
    }
}

@Composable
private fun ToolbarPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (active) ToolsViolet.copy(alpha = 0.28f) else ToolsElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) ToolsViolet else Color(0xFF2B2B3A),
        ),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) ToolsVioletSoft else ToolsTextPrimary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                color = if (active) ToolsVioletSoft else ToolsTextPrimary,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifySortSheet(
    current: PlaylistSortMode,
    onSelect: (PlaylistSortMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ToolsSurface,
        contentColor = ToolsTextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 18.dp),
        ) {
            Text(
                text = "Ordenar por",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ToolsTextPrimary,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            PlaylistSortMode.entries.forEach { mode ->
                val selected = mode == current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onSelect(mode)
                            onDismiss()
                        }
                        .padding(horizontal = 8.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) ToolsGreen else ToolsTextPrimary,
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = ToolsGreen,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToSpotifyPlaylistSheet(
    playlistId: String,
    playlistTitle: String,
    onAdded: (SpotifyTrack) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<SpotifyTrack>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var addedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val isLiked = playlistId == SpotifyLibrary.LIKED_ID

    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = emptyList()
            searching = false
            return@LaunchedEffect
        }
        delay(350)
        searching = true
        feedback = null
        runCatching { SpotifyLibrary.searchTracks(trimmed, limit = 20) }
            .onSuccess { results = it }
            .onFailure { err ->
                results = emptyList()
                feedback = err.message ?: "Erro ao buscar músicas no Spotify."
            }
        searching = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ToolsSurface,
        contentColor = ToolsTextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 640.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = "Adicionar a $playlistTitle",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ToolsTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("O que você quer adicionar?") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            feedback?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = ToolsVioletSoft,
                )
            }
            Spacer(Modifier.height(12.dp))
            if (searching) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = ToolsGreen, modifier = Modifier.size(28.dp))
                }
            } else if (query.trim().length < 2) {
                Text(
                    text = "Digite o nome da música ou artista para buscar direto no Spotify.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ToolsTextSecondary,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            } else if (results.isEmpty() && feedback == null) {
                Text(
                    text = "Nenhuma música encontrada para \"$query\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ToolsTextSecondary,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(results, key = { it.id }) { track ->
                        val isAdded = track.id in addedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ToolsElevated)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = track.imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF262633)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ToolsTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ToolsTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                enabled = !isAdded,
                                onClick = {
                                    scope.launch {
                                        val res = runCatching {
                                            if (isLiked) {
                                                SpotifyLibrary.setTrackLiked(track.id, liked = true)
                                            } else {
                                                SpotifyLibrary.addTracks(playlistId, listOf(track.id))
                                            }
                                        }
                                        res.onSuccess {
                                            addedIds = addedIds + track.id
                                            feedback = "\"${track.title}\" adicionada."
                                            onAdded(track)
                                        }.onFailure { err ->
                                            feedback = err.message ?: "Não foi possível adicionar a faixa."
                                        }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (isAdded) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                    contentDescription = "Adicionar",
                                    tint = if (isAdded) ToolsGreen else ToolsTextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpotifySelectionBar(
    selectedCount: Int,
    onRemoveSelected: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF191924),
        border = BorderStroke(1.dp, ToolsViolet.copy(alpha = 0.5f)),
        modifier = modifier
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Fechar seleção",
                    tint = ToolsTextPrimary,
                )
            }
            Text(
                text = if (selectedCount == 1) "1 selecionada" else "$selectedCount selecionadas",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ToolsTextPrimary,
            )
            Surface(
                shape = CircleShape,
                color = if (selectedCount > 0) ToolsViolet else Color(0xFF2D2D3D),
                modifier = Modifier.clickable(enabled = selectedCount > 0, onClick = onRemoveSelected),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = ToolsTextPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Remover",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ToolsTextPrimary,
                    )
                }
            }
        }
    }
}
