package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.Album
import com.example.musicapp.domain.repository.MusicRepository
import javax.inject.Inject

class GetAlbumsUseCase @Inject constructor(
    private val repository: MusicRepository
) {
    suspend operator fun invoke(): Result<List<Album>> = repository.getAllAlbums()
}
