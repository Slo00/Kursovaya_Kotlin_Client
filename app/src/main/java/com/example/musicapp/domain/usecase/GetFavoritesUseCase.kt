package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.repository.MusicRepository
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: MusicRepository
) {
    suspend operator fun invoke(): Result<List<Track>> = repository.getFavorites()
}
