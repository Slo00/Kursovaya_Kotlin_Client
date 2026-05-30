package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.repository.MusicRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: MusicRepository
) {
    suspend operator fun invoke(trackId: Long, isCurrentlyFavorite: Boolean): Result<Unit> =
        if (isCurrentlyFavorite) repository.removeFavorite(trackId)
        else repository.addFavorite(trackId)
}
