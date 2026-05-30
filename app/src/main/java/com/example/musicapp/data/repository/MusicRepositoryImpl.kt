package com.example.musicapp.data.repository

import com.example.musicapp.data.mapper.toDomain
import com.example.musicapp.data.remote.MusicApiService
import com.example.musicapp.data.remote.dto.AddTrackRequest
import com.example.musicapp.data.remote.dto.CreatePlaylistRequest
import com.example.musicapp.domain.model.Album
import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.repository.MusicRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    private val api: MusicApiService
) : MusicRepository {

    override suspend fun getAllTracks(): Result<List<Track>> =
        runCatching { api.getAllTracks().map { it.toDomain() } }

    override suspend fun getTrack(id: Long): Result<Track> =
        runCatching { api.getTrack(id).toDomain() }

    override suspend fun searchTracks(query: String): Result<List<Track>> =
        runCatching { api.searchTracks(query).map { it.toDomain() } }

    override suspend fun getAllAlbums(): Result<List<Album>> =
        runCatching { api.getAllAlbums().map { it.toDomain() } }

    override suspend fun getAlbum(id: Long): Result<Album> =
        runCatching { api.getAlbum(id).toDomain() }

    override suspend fun getPlaylists(): Result<List<Playlist>> =
        runCatching { api.getPlaylists().map { it.toDomain() } }

    override suspend fun createPlaylist(name: String): Result<Playlist> =
        runCatching { api.createPlaylist(CreatePlaylistRequest(name)).toDomain() }

    override suspend fun deletePlaylist(playlistId: Long): Result<Unit> =
        runCatching { api.deletePlaylist(playlistId) }

    override suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long): Result<Playlist> =
        runCatching { api.addTrackToPlaylist(playlistId, AddTrackRequest(trackId)).toDomain() }

    override suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long): Result<Playlist> =
        runCatching { api.removeTrackFromPlaylist(playlistId, trackId).toDomain() }

    override suspend fun getFavorites(): Result<List<Track>> =
        runCatching { api.getFavorites().map { it.toDomain() } }

    override suspend fun addFavorite(trackId: Long): Result<Unit> =
        runCatching { api.addFavorite(trackId) }

    override suspend fun removeFavorite(trackId: Long): Result<Unit> =
        runCatching { api.removeFavorite(trackId) }
}
