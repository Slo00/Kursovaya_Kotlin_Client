package com.example.musicapp.presentation.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.usecase.AddToSearchHistoryUseCase
import com.example.musicapp.domain.usecase.ClearSearchHistoryUseCase
import com.example.musicapp.domain.usecase.GetSearchHistoryUseCase
import com.example.musicapp.domain.usecase.SearchTracksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val results: List<Track> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val isError: Boolean = false,
    val history: List<String> = emptyList()
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchTracksUseCase: SearchTracksUseCase,
    private val getSearchHistoryUseCase: GetSearchHistoryUseCase,
    private val addToSearchHistoryUseCase: AddToSearchHistoryUseCase,
    private val clearSearchHistoryUseCase: ClearSearchHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(history = getSearchHistoryUseCase())
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                results = emptyList(),
                hasSearched = false,
                isError = false
            )
            return
        }
        searchJob = viewModelScope.launch {
            delay(300) // debounce
            performSearch(query)
        }
    }

    /** Повторная отправка последнего запроса (кнопка «Обновить»). */
    fun retry() {
        val query = _uiState.value.query
        if (query.isBlank()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { performSearch(query) }
    }

    private suspend fun performSearch(query: String) {
        _uiState.value = _uiState.value.copy(isLoading = true, isError = false)
        searchTracksUseCase(query)
            .onSuccess { tracks ->
                _uiState.value = _uiState.value.copy(
                    results = tracks,
                    isLoading = false,
                    hasSearched = true,
                    isError = false
                )
            }
            .onFailure {
                _uiState.value = _uiState.value.copy(
                    results = emptyList(),
                    isLoading = false,
                    hasSearched = true,
                    isError = true
                )
            }
    }

    /** Клик по треку в результатах — добавляем его в историю поиска. */
    fun onResultSelected(track: Track) {
        addToSearchHistoryUseCase(track.title)
        _uiState.value = _uiState.value.copy(history = getSearchHistoryUseCase())
    }

    /** Клик по элементу истории — повторяем поиск по нему. */
    fun onHistorySelected(item: String) {
        onQueryChange(item)
    }

    fun clearHistory() {
        clearSearchHistoryUseCase()
        _uiState.value = _uiState.value.copy(history = emptyList())
    }
}
