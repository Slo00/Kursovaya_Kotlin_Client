package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.repository.MusicRepository
import javax.inject.Inject

class RemoveTrackFromPlaylistUseCase @Inject constructor(
    private val repository: MusicRepository
) {
    suspend operator fun invoke(playlistId: Long, trackId: Long): Result<Playlist> =
        repository.removeTrackFromPlaylist(playlistId, trackId)
}
