package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.repository.SearchHistoryRepository
import javax.inject.Inject

class ClearSearchHistoryUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    operator fun invoke() = repository.clear()
}
