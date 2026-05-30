package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.repository.MusicRepository
import javax.inject.Inject

class CreatePlaylistUseCase @Inject constructor(
    private val repository: MusicRepository
) {
    suspend operator fun invoke(name: String): Result<Playlist> = repository.createPlaylist(name)
}
