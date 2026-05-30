package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.Album
import com.example.musicapp.domain.repository.MusicRepository
import javax.inject.Inject

class GetAlbumUseCase @Inject constructor(
    private val repository: MusicRepository
) {
    suspend operator fun invoke(albumId: Long): Result<Album> = repository.getAlbum(albumId)
}
