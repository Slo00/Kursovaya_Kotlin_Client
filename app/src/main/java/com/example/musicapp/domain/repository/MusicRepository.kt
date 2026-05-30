package com.example.musicapp.domain.repository

import com.example.musicapp.domain.model.Album
import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.model.Track

interface MusicRepository {
    suspend fun getAllTracks(): Result<List<Track>>
    suspend fun getTrack(id: Long): Result<Track>
    suspend fun searchTracks(query: String): Result<List<Track>>
    suspend fun getAllAlbums(): Result<List<Album>>
    suspend fun getAlbum(id: Long): Result<Album>
    suspend fun getPlaylists(): Result<List<Playlist>>
    suspend fun createPlaylist(name: String): Result<Playlist>
    suspend fun deletePlaylist(playlistId: Long): Result<Unit>
    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long): Result<Playlist>
    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long): Result<Playlist>
    suspend fun getFavorites(): Result<List<Track>>
    suspend fun addFavorite(trackId: Long): Result<Unit>
    suspend fun removeFavorite(trackId: Long): Result<Unit>
}
