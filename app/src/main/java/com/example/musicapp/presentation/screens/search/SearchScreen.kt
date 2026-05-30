package com.example.musicapp.presentation.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.musicapp.domain.model.Track
import com.example.musicapp.presentation.components.TrackItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel,
    favoriteIds: Set<Long>,
    currentTrackId: Long?,
    onTrackClick: (Track, List<Track>) -> Unit,
    onFavoriteClick: (Long) -> Unit
) {
    val uiState by searchViewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = { searchViewModel.onQueryChange(it) },
            placeholder = { Text("Поиск треков, исполнителей...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.query.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            searchViewModel.onQueryChange("")
                            focusManager.clearFocus() // прячем клавиатуру
                        }
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "Очистить")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .onFocusChanged { isFocused = it.isFocused }
        )

        val showHistory = isFocused && uiState.query.isBlank() && uiState.history.isNotEmpty()

        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            uiState.isError -> {
                ErrorPlaceholder(onRetry = { searchViewModel.retry() })
            }

            showHistory -> {
                SearchHistoryList(
                    history = uiState.history,
                    onItemClick = {
                        searchViewModel.onHistorySelected(it)
                        focusManager.clearFocus()
                    },
                    onClearHistory = { searchViewModel.clearHistory() }
                )
            }

            uiState.hasSearched && uiState.results.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Ничего не найдено",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyColumn {
                    items(uiState.results) { track ->
                        TrackItem(
                            track = track,
                            isPlaying = track.id == currentTrackId,
                            isFavorite = track.id in favoriteIds,
                            onTrackClick = {
                                searchViewModel.onResultSelected(track)
                                onTrackClick(track, uiState.results)
                            },
                            onFavoriteClick = { onFavoriteClick(track.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorPlaceholder(onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Не удалось выполнить поиск",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onRetry) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Обновить")
            }
        }
    }
}

@Composable
private fun SearchHistoryList(
    history: List<String>,
    onItemClick: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "История поиска",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onClearHistory) {
                    Text("Очистить историю")
                }
            }
        }
        items(history) { item ->
            ListItem(
                headlineContent = { Text(item) },
                leadingContent = { Icon(Icons.Default.History, contentDescription = null) },
                modifier = Modifier.clickable { onItemClick(item) }
            )
        }
    }
}
