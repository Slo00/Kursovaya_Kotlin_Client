package com.example.musicapp.ui.search

import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.usecase.AddToSearchHistoryUseCase
import com.example.musicapp.domain.usecase.ClearSearchHistoryUseCase
import com.example.musicapp.domain.usecase.GetSearchHistoryUseCase
import com.example.musicapp.domain.usecase.SearchTracksUseCase
import com.example.musicapp.fake.FakeMusicRepository
import com.example.musicapp.fake.FakeSearchHistoryRepository
import com.example.musicapp.presentation.screens.search.SearchViewModel
import com.example.musicapp.util.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var musicRepository: FakeMusicRepository
    private lateinit var historyRepository: FakeSearchHistoryRepository
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        musicRepository = FakeMusicRepository().apply {
            tracks.add(Track(id = 1, title = "Sunrise", artist = "Demo"))
            tracks.add(Track(id = 2, title = "Sunset", artist = "Demo"))
        }
        historyRepository = FakeSearchHistoryRepository()
        viewModel = SearchViewModel(
            searchTracksUseCase = SearchTracksUseCase(musicRepository),
            getSearchHistoryUseCase = GetSearchHistoryUseCase(historyRepository),
            addToSearchHistoryUseCase = AddToSearchHistoryUseCase(historyRepository),
            clearSearchHistoryUseCase = ClearSearchHistoryUseCase(historyRepository)
        )
    }

    @Test
    fun `query returns matching tracks`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.onQueryChange("sun")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(2, state.results.size)
        assertFalse(state.isLoading)
        assertFalse(state.isError)
    }

    @Test
    fun `failed search sets error state`() = runTest(mainDispatcherRule.testDispatcher) {
        musicRepository.shouldFail = true
        viewModel.onQueryChange("sun")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isError)
    }

    @Test
    fun `retry re-runs last query and recovers`() = runTest(mainDispatcherRule.testDispatcher) {
        musicRepository.shouldFail = true
        viewModel.onQueryChange("sun")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isError)

        musicRepository.shouldFail = false
        viewModel.retry()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isError)
        assertEquals(2, viewModel.uiState.value.results.size)
    }

    @Test
    fun `selecting a result adds it to history newest first`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.onResultSelected(Track(id = 1, title = "Sunrise"))
        viewModel.onResultSelected(Track(id = 2, title = "Sunset"))
        assertEquals(listOf("Sunset", "Sunrise"), viewModel.uiState.value.history)
    }

    @Test
    fun `clearHistory empties the history`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.onResultSelected(Track(id = 1, title = "Sunrise"))
        viewModel.clearHistory()
        assertTrue(viewModel.uiState.value.history.isEmpty())
    }
}
