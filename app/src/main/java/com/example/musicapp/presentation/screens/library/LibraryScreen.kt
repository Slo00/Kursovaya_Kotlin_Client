package com.example.musicapp.presentation.screens.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.model.Track
import com.example.musicapp.presentation.components.TrackItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    libraryViewModel: LibraryViewModel,
    currentTrackId: Long?,
    onTrackClick: (Track, List<Track>) -> Unit,
    onFavoriteClick: (Long) -> Unit
) {
    val uiState by libraryViewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }

    // Выбранный плейлист для bottom sheet
    var selectedPlaylist by remember { mutableStateOf<Playlist?>(null) }

    // Плейлист, ожидающий подтверждения удаления
    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        libraryViewModel.loadData()
    }

    // Показываем ошибки (например, неудачное удаление) и сбрасываем
    LaunchedEffect(uiState.error) {
        uiState.error?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            libraryViewModel.clearError()
        }
    }

    // Bottom sheet плейлиста
    selectedPlaylist?.let { playlist ->
        val tracks = uiState.tracksForPlaylist(playlist)
        ModalBottomSheet(
            onDismissRequest = { selectedPlaylist = null }
        ) {
            PlaylistDetailSheet(
                playlist = playlist,
                tracks = tracks,
                currentTrackId = currentTrackId,
                onPlayAll = {
                    if (tracks.isNotEmpty()) {
                        onTrackClick(tracks.first(), tracks)
                        selectedPlaylist = null
                    }
                },
                onTrackClick = { track ->
                    onTrackClick(track, tracks)
                    selectedPlaylist = null
                },
                onFavoriteClick = onFavoriteClick,
                favoriteIds = uiState.favoriteIds,
                onDelete = {
                    playlistToDelete = playlist
                    selectedPlaylist = null
                }
            )
        }
    }

    // Диалог подтверждения удаления плейлиста
    playlistToDelete?.let { playlist ->
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            title = { Text("Удалить плейлист?") },
            text = { Text("Плейлист «${playlist.name}» будет удалён без возможности восстановления.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        libraryViewModel.deletePlaylist(playlist.id)
                        playlistToDelete = null
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToDelete = null }) { Text("Отмена") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Библиотека",
                style = MaterialTheme.typography.headlineMedium
            )
            if (selectedTab == 0) {
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Создать плейлист")
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Плейлисты", modifier = Modifier.padding(16.dp))
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Избранное", modifier = Modifier.padding(16.dp))
            }
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            when (selectedTab) {
                0 -> PlaylistsTab(
                    playlists = uiState.playlists,
                    onPlaylistClick = { selectedPlaylist = it },
                    onDeletePlaylist = { playlistToDelete = it }
                )
                1 -> FavoritesTab(
                    favorites = uiState.favorites,
                    currentTrackId = currentTrackId,
                    onTrackClick = onTrackClick,
                    onFavoriteClick = onFavoriteClick
                )
            }
        }
    }

    if (showCreateDialog) {
        var playlistName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Новый плейлист") },
            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (playlistName.isNotBlank()) {
                            libraryViewModel.createPlaylist(playlistName)
                            showCreateDialog = false
                        }
                    }
                ) { Text("Создать") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun PlaylistsTab(
    playlists: List<Playlist>,
    onPlaylistClick: (Playlist) -> Unit,
    onDeletePlaylist: (Playlist) -> Unit
) {
    if (playlists.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.QueueMusic,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Нет плейлистов",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
            items(playlists) { playlist ->
                ListItem(
                    headlineContent = { Text(playlist.name) },
                    supportingContent = { Text("${playlist.trackIds.size} треков") },
                    leadingContent = {
                        Icon(
                            Icons.Default.QueueMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingContent = {
                        IconButton(onClick = { onDeletePlaylist(playlist) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Удалить плейлист",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlaylistClick(playlist) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun PlaylistDetailSheet(
    playlist: Playlist,
    tracks: List<Track>,
    currentTrackId: Long?,
    favoriteIds: Set<Long>,
    onPlayAll: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    onDelete: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Заголовок и кнопка «Играть всё»
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${tracks.size} треков",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить плейлист",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                if (tracks.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledIconButton(onClick = onPlayAll) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Играть всё")
                    }
                }
            }
        }

        HorizontalDivider()

        if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "В плейлисте нет треков",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(tracks) { track ->
                    TrackItem(
                        track = track,
                        isPlaying = track.id == currentTrackId,
                        isFavorite = track.id in favoriteIds,
                        onTrackClick = { onTrackClick(track) },
                        onFavoriteClick = { onFavoriteClick(track.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritesTab(
    favorites: List<Track>,
    currentTrackId: Long?,
    onTrackClick: (Track, List<Track>) -> Unit,
    onFavoriteClick: (Long) -> Unit
) {
    if (favorites.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Нет избранных треков",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
            items(favorites) { track ->
                TrackItem(
                    track = track,
                    isPlaying = track.id == currentTrackId,
                    isFavorite = true,
                    onTrackClick = { onTrackClick(track, favorites) },
                    onFavoriteClick = { onFavoriteClick(track.id) }
                )
            }
        }
    }
}
