package com.example.musicapp.presentation.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.usecase.AddTrackToPlaylistUseCase
import com.example.musicapp.domain.usecase.CreatePlaylistUseCase
import com.example.musicapp.domain.usecase.DeletePlaylistUseCase
import com.example.musicapp.domain.usecase.GetFavoritesUseCase
import com.example.musicapp.domain.usecase.GetPlaylistsUseCase
import com.example.musicapp.domain.usecase.GetTracksUseCase
import com.example.musicapp.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val playlists: List<Playlist> = emptyList(),
    val favorites: List<Track> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val allTracks: List<Track> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    fun tracksForPlaylist(playlist: Playlist): List<Track> =
        allTracks.filter { it.id in playlist.trackIds }
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getPlaylistsUseCase: GetPlaylistsUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val getTracksUseCase: GetTracksUseCase,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val deletePlaylistUseCase: DeletePlaylistUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val addTrackToPlaylistUseCase: AddTrackToPlaylistUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val playlistsResult = getPlaylistsUseCase()
            val favoritesResult = getFavoritesUseCase()
            val tracksResult = getTracksUseCase()

            val favorites = favoritesResult.getOrDefault(emptyList())
            _uiState.value = LibraryUiState(
                playlists = playlistsResult.getOrDefault(emptyList()),
                favorites = favorites,
                favoriteIds = favorites.map { it.id }.toSet(),
                allTracks = tracksResult.getOrDefault(emptyList()),
                isLoading = false,
                error = playlistsResult.exceptionOrNull()?.message
                    ?: favoritesResult.exceptionOrNull()?.message
            )
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            createPlaylistUseCase(name).onSuccess { loadData() }
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            deletePlaylistUseCase(playlistId)
                .onSuccess { loadData() }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        error = "Не удалось удалить плейлист: ${e.message}"
                    )
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun toggleFavorite(trackId: Long) {
        viewModelScope.launch {
            val isFavorite = trackId in _uiState.value.favoriteIds
            toggleFavoriteUseCase(trackId, isFavorite).onSuccess { loadData() }
        }
    }

    fun addTrackToPlaylist(playlistId: Long, trackId: Long) {
        viewModelScope.launch {
            addTrackToPlaylistUseCase(playlistId, trackId)
        }
    }
}
