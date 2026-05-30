package com.example.musicapp.presentation.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.musicapp.domain.model.Track
import com.example.musicapp.presentation.components.AlbumCard
import com.example.musicapp.presentation.components.TrackItem

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    favoriteIds: Set<Long>,
    currentTrackId: Long?,
    onTrackClick: (Track, List<Track>) -> Unit,
    onAlbumClick: (Long) -> Unit,
    onFavoriteClick: (Long) -> Unit
) {
    val uiState by homeViewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (uiState.error != null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Ошибка загрузки: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { homeViewModel.loadData() }) {
                    Text("Повторить")
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text(
                text = "MusicApp",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Albums section
        item {
            Text(
                text = "Альбомы",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                items(uiState.albums) { album ->
                    AlbumCard(
                        album = album,
                        onClick = { onAlbumClick(album.id) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Popular tracks section
        item {
            Text(
                text = "Популярные треки",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(uiState.tracks) { track ->
            TrackItem(
                track = track,
                isPlaying = track.id == currentTrackId,
                isFavorite = track.id in favoriteIds,
                onTrackClick = { onTrackClick(track, uiState.tracks) },
                onFavoriteClick = { onFavoriteClick(track.id) }
            )
        }
    }
}
