package com.example.musicapp.presentation.library

import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.usecase.AddTrackToPlaylistUseCase
import com.example.musicapp.domain.usecase.CreatePlaylistUseCase
import com.example.musicapp.domain.usecase.DeletePlaylistUseCase
import com.example.musicapp.domain.usecase.GetFavoritesUseCase
import com.example.musicapp.domain.usecase.GetPlaylistsUseCase
import com.example.musicapp.domain.usecase.GetTracksUseCase
import com.example.musicapp.domain.usecase.ToggleFavoriteUseCase
import com.example.musicapp.fake.FakeMusicRepository
import com.example.musicapp.presentation.screens.library.LibraryViewModel
import com.example.musicapp.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LibraryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeMusicRepository
    private lateinit var viewModel: LibraryViewModel

    @Before
    fun setUp() {
        repository = FakeMusicRepository().apply {
            tracks.add(Track(id = 1, title = "Sunrise"))
            tracks.add(Track(id = 2, title = "Sunset"))
            favoriteIds.add(1)
        }
        viewModel = LibraryViewModel(
            getPlaylistsUseCase = GetPlaylistsUseCase(repository),
            getFavoritesUseCase = GetFavoritesUseCase(repository),
            getTracksUseCase = GetTracksUseCase(repository),
            createPlaylistUseCase = CreatePlaylistUseCase(repository),
            deletePlaylistUseCase = DeletePlaylistUseCase(repository),
            toggleFavoriteUseCase = ToggleFavoriteUseCase(repository),
            addTrackToPlaylistUseCase = AddTrackToPlaylistUseCase(repository)
        )
    }

    @Test
    fun `loadData populates favorites`() = runTest {
        viewModel.loadData()
        val state = viewModel.uiState.value
        assertEquals(setOf(1L), state.favoriteIds)
        assertEquals(1, state.favorites.size)
        assertFalse(state.isLoading)
    }

    @Test
    fun `toggleFavorite removes an existing favorite`() = runTest {
        viewModel.loadData()
        viewModel.toggleFavorite(1)
        assertFalse(1L in viewModel.uiState.value.favoriteIds)
    }

    @Test
    fun `toggleFavorite adds a new favorite`() = runTest {
        viewModel.loadData()
        viewModel.toggleFavorite(2)
        assertTrue(2L in viewModel.uiState.value.favoriteIds)
    }

    @Test
    fun `createPlaylist adds a playlist`() = runTest {
        viewModel.loadData()
        viewModel.createPlaylist("Chill")
        assertTrue(viewModel.uiState.value.playlists.any { it.name == "Chill" })
    }
}
