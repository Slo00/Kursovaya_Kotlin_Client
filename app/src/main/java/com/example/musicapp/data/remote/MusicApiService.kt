package com.example.musicapp.data.remote

import com.example.musicapp.data.remote.dto.AddTrackRequest
import com.example.musicapp.data.remote.dto.AlbumDto
import com.example.musicapp.data.remote.dto.AuthResponseDto
import com.example.musicapp.data.remote.dto.CreatePlaylistRequest
import com.example.musicapp.data.remote.dto.LoginRequest
import com.example.musicapp.data.remote.dto.PlaylistDto
import com.example.musicapp.data.remote.dto.RegisterRequest
import com.example.musicapp.data.remote.dto.TrackDto
import retrofit2.http.*

interface MusicApiService {

    // Auth
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponseDto

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponseDto

    // Tracks
    @GET("api/tracks")
    suspend fun getAllTracks(): List<TrackDto>

    @GET("api/tracks/{id}")
    suspend fun getTrack(@Path("id") id: Long): TrackDto

    @GET("api/tracks/search/{query}")
    suspend fun searchTracks(@Path("query") query: String): List<TrackDto>

    // Albums
    @GET("api/albums")
    suspend fun getAllAlbums(): List<AlbumDto>

    @GET("api/albums/{id}")
    suspend fun getAlbum(@Path("id") id: Long): AlbumDto

    // Playlists
    @GET("api/playlists")
    suspend fun getPlaylists(): List<PlaylistDto>

    @POST("api/playlists")
    suspend fun createPlaylist(@Body request: CreatePlaylistRequest): PlaylistDto

    @DELETE("api/playlists/{id}")
    suspend fun deletePlaylist(@Path("id") playlistId: Long)

    @POST("api/playlists/{id}/tracks")
    suspend fun addTrackToPlaylist(@Path("id") playlistId: Long, @Body request: AddTrackRequest): PlaylistDto

    @DELETE("api/playlists/{id}/tracks/{trackId}")
    suspend fun removeTrackFromPlaylist(@Path("id") playlistId: Long, @Path("trackId") trackId: Long): PlaylistDto

    // Favorites
    @GET("api/favorites")
    suspend fun getFavorites(): List<TrackDto>

    @POST("api/favorites/{trackId}")
    suspend fun addFavorite(@Path("trackId") trackId: Long)

    @DELETE("api/favorites/{trackId}")
    suspend fun removeFavorite(@Path("trackId") trackId: Long)
}
