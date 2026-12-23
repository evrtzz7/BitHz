package com.bithz.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.bithz.R
import com.bithz.data.settings.AppSettings
import com.bithz.data.spotify.SpotifyCoverEncoder
import com.bithz.data.spotify.SpotifyLibrary
import com.bithz.data.spotify.SpotifyLocalCoverStore
import com.bithz.data.spotify.SpotifyPlaylist
import com.bithz.sharedui.resources.Res
import com.bithz.sharedui.resources.spotify_logo
import com.bithz.ui.components.instantPressClickable
import com.bithz.ui.icons.SfIcons
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private val SpotifyGreen = Color(0xFF1DB954)
private val BitHzViolet = Color(0xFF9D6BFF)
private val BitHzVioletSoft = Color(0xFFC0A2FF)
private val BitHzSurface = Color(0xFF111119)
private val BitHzElevated = Color(0xFF1C1C26)

/**
 * Playlists da conta Spotify conectada, com destaque para Musicas Curtidas,
 * criacao/edicao de playlists, capas locais persistentes no aparelho e upload
 * opcional para o Spotify (sem vidro/blur pesado).
 */
@Composable
fun SpotifyLibraryScreen(
    onOpenPlaylist: (SpotifyPlaylist) -> Unit,
    onOpenLogin: () -> Unit,
    onOpenTokenSetup: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cookie by AppSettings.spotifySpdcToken.collectAsStateWithLifecycle()
    val localCovers by SpotifyLocalCoverStore.covers.collectAsStateWithLifecycle()
    var playlists by remember { mutableStateOf(SpotifyLibrary.cachedPlaylists().orEmpty()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPlaylist by remember { mutableStateOf<SpotifyPlaylist?>(null) }

    fun refreshPlaylists(force: Boolean = true) {
        if (cookie.isBlank()) return
        scope.launch {
            loading = true
            error = null
            runCatching { SpotifyLibrary.playlists(forceRefresh = force) }
                .onSuccess { playlists = it }
                .onFailure { if (playlists.isEmpty()) error = it.message }
            loading = false
        }
    }

    LaunchedEffect(cookie) {
        if (cookie.isBlank()) {
            SpotifyLibrary.clearCache()
            playlists = emptyList()
            error = null
            statusBanner = null
            return@LaunchedEffect
        }
        loading = playlists.isEmpty()
        error = null
        runCatching { SpotifyLibrary.playlists() }
            .onSuccess { playlists = it }
            .onFailure { if (playlists.isEmpty()) error = it.message }
        loading = false
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val topGlow = SpotifyGreen.copy(alpha = if (isDark) 0.28f else 0.14f)
    val liked = remember(playlists) { playlists.firstOrNull { it.id == SpotifyLibrary.LIKED_ID } }
    val rest = remember(playlists) { playlists.filter { it.id != SpotifyLibrary.LIKED_ID } }
    val rows = remember(rest) { rest.chunked(2) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to topGlow,
                        0.32f to Color.Transparent,
                    ),
                ),
            ),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 16.dp, top = 8.dp, bottom = 14.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.spotify_logo),
                        contentDescription = null,
                        tint = SpotifyGreen,
                        modifier = Modifier.size(36.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.spotify),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    if (cookie.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = BitHzViolet.copy(alpha = 0.2f),
                            modifier = Modifier.size(42.dp),
                        ) {
                            IconButton(onClick = { showCreateDialog = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.spotify_create_playlist),
                                    tint = BitHzVioletSoft,
                                )
                            }
                        }
                    }
                }
            }

            if (cookie.isBlank()) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = stringResource(R.string.spotify_connect_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onOpenLogin,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpotifyGreen,
                                contentColor = Color.Black,
                            ),
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.spotify_sign_in),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onOpenTokenSetup,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Text(stringResource(R.string.spotify_use_spdc_token))
                        }
                    }
                }
            } else {
                statusBanner?.let { msg ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BitHzElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 12.dp)
                                .clickable { statusBanner = null },
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = BitHzVioletSoft,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
                if (loading) {
                    item {
                        Box(
                            Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = SpotifyGreen)
                        }
                    }
                }
                error?.let { message ->
                    item {
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        )
                    }
                }
                if (!loading && error == null && playlists.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.spotify_empty_playlists),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                        )
                    }
                }
                if (liked != null) {
                    item(key = liked.id) {
                        LikedFeaturedCard(
                            playlist = liked,
                            onClick = { onOpenPlaylist(liked) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 16.dp),
                        )
                    }
                }
                items(rows, key = { pair -> pair.joinToString("-") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PlaylistTile(
                            playlist = pair[0],
                            localCoverPath = localCovers[pair[0].id] ?: SpotifyLocalCoverStore.coverPathFor(pair[0].id),
                            onClick = { onOpenPlaylist(pair[0]) },
                            onEdit = { editingPlaylist = pair[0] },
                            modifier = Modifier.weight(1f),
                        )
                        if (pair.size > 1) {
                            PlaylistTile(
                                playlist = pair[1],
                                localCoverPath = localCovers[pair[1].id] ?: SpotifyLocalCoverStore.coverPathFor(pair[1].id),
                                onClick = { onOpenPlaylist(pair[1]) },
                                onEdit = { editingPlaylist = pair[1] },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateEditSpotifyPlaylistDialog(
            title = stringResource(R.string.spotify_create_playlist),
            initialName = "",
            initialDescription = "",
            initialPublic = false,
            currentCoverModel = null,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, description, isPublic, coverUri ->
                showCreateDialog = false
                scope.launch {
                    runCatching {
                        SpotifyLibrary.createPlaylist(
                            name = name,
                            description = description,
                            public = isPublic,
                        )
                    }.onSuccess { created ->
                        if (coverUri != null) {
                            SpotifyLocalCoverStore.saveFromUri(context, created.id, coverUri)
                            val remoteOk = SpotifyCoverEncoder.encodeFromUri(context, coverUri)
                                .fold(
                                    onSuccess = { b64 ->
                                        runCatching { SpotifyLibrary.uploadPlaylistCover(created.id, b64) }.isSuccess
                                    },
                                    onFailure = { false },
                                )
                            statusBanner = if (remoteOk) {
                                "Playlist criada com capa no aparelho e no Spotify."
                            } else {
                                "Playlist criada. Capa salva no seu aparelho (o Spotify recusou o envio pela sessao web)."
                            }
                        } else {
                            statusBanner = "Playlist criada no Spotify."
                        }
                        refreshPlaylists(force = true)
                    }.onFailure { err ->
                        statusBanner = err.message ?: "Nao foi possivel criar a playlist pela sessao atual."
                    }
                }
            },
        )
    }

    editingPlaylist?.let { target ->
        val existingCover = localCovers[target.id] ?: SpotifyLocalCoverStore.coverPathFor(target.id) ?: target.imageUrl
        CreateEditSpotifyPlaylistDialog(
            title = stringResource(R.string.spotify_edit_playlist),
            initialName = target.name,
            initialDescription = "",
            initialPublic = false,
            currentCoverModel = existingCover,
            onDismiss = { editingPlaylist = null },
            onConfirm = { name, description, isPublic, coverUri ->
                editingPlaylist = null
                scope.launch {
                    var coverSavedLocally = false
                    var coverUploaded = false
                    if (coverUri != null) {
                        coverSavedLocally = SpotifyLocalCoverStore.saveFromUri(context, target.id, coverUri).isSuccess
                        coverUploaded = SpotifyCoverEncoder.encodeFromUri(context, coverUri)
                            .fold(
                                onSuccess = { b64 ->
                                    runCatching { SpotifyLibrary.uploadPlaylistCover(target.id, b64) }.isSuccess
                                },
                                onFailure = { false },
                            )
                    }
                    val metaResult = runCatching {
                        SpotifyLibrary.updatePlaylist(
                            playlistId = target.id,
                            name = name.takeIf { it.isNotBlank() && it != target.name },
                            description = description.takeIf { it.isNotBlank() },
                            public = isPublic,
                        )
                    }
                    statusBanner = when {
                        metaResult.isSuccess && coverUri != null && coverUploaded ->
                            "Playlist e capa atualizadas no aparelho e no Spotify."
                        metaResult.isSuccess && coverSavedLocally ->
                            "Playlist atualizada. Capa salva localmente no aparelho."
                        metaResult.isSuccess ->
                            "Playlist atualizada no Spotify."
                        coverSavedLocally ->
                            "Capa salva localmente no aparelho (edicao remota recusada pelo Spotify)."
                        else ->
                            metaResult.exceptionOrNull()?.message ?: "Nao foi possivel editar esta playlist."
                    }
                    if (metaResult.isSuccess) refreshPlaylists(force = true)
                }
            },
        )
    }
}

@Composable
private fun LikedFeaturedCard(
    playlist: SpotifyPlaylist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .instantPressClickable(shape = shape, onClick = onClick)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF450AF5),
                            Color(0xFF8E8AE6),
                            Color(0xFFC4EFD9),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SfIcons.HeartFill,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            playlist.owner?.takeIf { it.isNotBlank() }?.let { owner ->
                Text(
                    text = owner,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFF1DB954)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SfIcons.ChevronRight,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun PlaylistTile(
    playlist: SpotifyPlaylist,
    localCoverPath: String?,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val coverModel: Any? = localCoverPath?.substringBefore("?t=")?.let { java.io.File(it) } ?: playlist.imageUrl
    Column(
        modifier = modifier.instantPressClickable(shape = shape, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            AsyncImage(
                model = coverModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Surface(
                shape = CircleShape,
                color = Color(0xCC0A0A0D),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(30.dp)
                    .clickable(onClick = onEdit),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.spotify_edit_playlist),
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = playlist.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        playlist.owner?.takeIf { it.isNotBlank() }?.let { owner ->
            Text(
                text = owner,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CreateEditSpotifyPlaylistDialog(
    title: String,
    initialName: String,
    initialDescription: String,
    initialPublic: Boolean,
    currentCoverModel: String?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, description: String, isPublic: Boolean, coverUri: Uri?) -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var description by remember(initialDescription) { mutableStateOf(initialDescription) }
    var isPublic by remember(initialPublic) { mutableStateOf(initialPublic) }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) pickedCoverUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BitHzSurface,
        titleContentColor = Color(0xFFF5F5FA),
        textContentColor = Color(0xFFF5F5FA),
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val previewModel: Any? = pickedCoverUri
                        ?: currentCoverModel?.substringBefore("?t=")?.let {
                            if (it.startsWith("/")) java.io.File(it) else it
                        }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BitHzElevated)
                            .border(1.dp, BitHzViolet.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .clickable {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (previewModel != null) {
                            AsyncImage(
                                model = previewModel,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                tint = BitHzVioletSoft,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("Escolher capa")
                        }
                        Text(
                            text = "Salva no aparelho e tenta enviar ao Spotify.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9B9BB0),
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.spotify_playlist_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.spotify_playlist_desc_hint)) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.spotify_playlist_public_label),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFF5F5FA),
                            checkedTrackColor = BitHzViolet,
                            uncheckedTrackColor = BitHzElevated,
                        ),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.trim(), description.trim(), isPublic, pickedCoverUri) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BitHzViolet,
                    contentColor = Color(0xFFF5F5FA),
                ),
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = Color(0xFF9B9BB0))
            }
        },
    )
}
