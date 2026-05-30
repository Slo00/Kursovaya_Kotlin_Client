package com.example.musicapp.fake

import com.example.musicapp.domain.model.Album
import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.repository.MusicRepository

class FakeMusicRepository : MusicRepository {

    val tracks = mutableListOf<Track>()
    val albums = mutableListOf<Album>()
    val playlists = mutableListOf<Playlist>()
    val favoriteIds = mutableSetOf<Long>()

    var shouldFail = false

    private fun <T> fail(): Result<T> = Result.failure(RuntimeException("network error"))

    override suspend fun getAllTracks(): Result<List<Track>> =
        if (shouldFail) fail() else Result.success(tracks.toList())

    override suspend fun getTrack(id: Long): Result<Track> =
        tracks.find { it.id == id }?.let { Result.success(it) } ?: fail()

    override suspend fun searchTracks(query: String): Result<List<Track>> =
        if (shouldFail) fail()
        else Result.success(tracks.filter { it.title.contains(query, ignoreCase = true) })

    override suspend fun getAllAlbums(): Result<List<Album>> =
        if (shouldFail) fail() else Result.success(albums.toList())

    override suspend fun getAlbum(id: Long): Result<Album> =
        albums.find { it.id == id }?.let { Result.success(it) } ?: fail()

    override suspend fun getPlaylists(): Result<List<Playlist>> =
        if (shouldFail) fail() else Result.success(playlists.toList())

    override suspend fun createPlaylist(name: String): Result<Playlist> {
        val playlist = Playlist(id = (playlists.size + 1).toLong(), name = name)
        playlists.add(playlist)
        return Result.success(playlist)
    }

    override suspend fun deletePlaylist(playlistId: Long): Result<Unit> {
        if (shouldFail) return fail()
        playlists.removeAll { it.id == playlistId }
        return Result.success(Unit)
    }

    override suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long): Result<Playlist> =
        playlists.find { it.id == playlistId }?.let { Result.success(it) } ?: fail()

    override suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long): Result<Playlist> =
        playlists.find { it.id == playlistId }?.let { Result.success(it) } ?: fail()

    override suspend fun getFavorites(): Result<List<Track>> =
        if (shouldFail) fail() else Result.success(tracks.filter { it.id in favoriteIds })

    override suspend fun addFavorite(trackId: Long): Result<Unit> {
        favoriteIds.add(trackId)
        return Result.success(Unit)
    }

    override suspend fun removeFavorite(trackId: Long): Result<Unit> {
        favoriteIds.remove(trackId)
        return Result.success(Unit)
    }
}
