package com.example.musicapp.presentation.screens.album

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.musicapp.domain.model.Track
import com.example.musicapp.presentation.components.CoverImage
import com.example.musicapp.presentation.components.TrackItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(
    viewModel: AlbumDetailViewModel,
    favoriteIds: Set<Long>,
    currentTrackId: Long?,
    onTrackClick: (Track, List<Track>) -> Unit,
    onFavoriteClick: (Long) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val album = uiState.album
    val tracks = uiState.tracks

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(album?.title ?: "Альбом") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (album == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Альбом не найден", color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CoverImage(
                            coverUrl = album.coverUrl,
                            modifier = Modifier.size(200.dp),
                            shape = MaterialTheme.shapes.medium,
                            iconSize = 80.dp,
                            fallbackIcon = Icons.Default.Album
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = album.title,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${album.artist} • ${album.year} • ${album.genre}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                items(tracks) { track ->
                    TrackItem(
                        track = track,
                        isPlaying = track.id == currentTrackId,
                        isFavorite = track.id in favoriteIds,
                        onTrackClick = { onTrackClick(track, tracks) },
                        onFavoriteClick = { onFavoriteClick(track.id) }
                    )
                }
            }
        }
    }
}
