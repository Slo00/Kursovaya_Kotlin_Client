package com.example.musicapp.data.mapper

import com.example.musicapp.data.remote.dto.AlbumDto
import com.example.musicapp.data.remote.dto.AuthResponseDto
import com.example.musicapp.data.remote.dto.PlaylistDto
import com.example.musicapp.data.remote.dto.TrackDto
import com.example.musicapp.domain.model.Album
import com.example.musicapp.domain.model.AuthSession
import com.example.musicapp.domain.model.Playlist
import com.example.musicapp.domain.model.Track

fun TrackDto.toDomain(): Track = Track(
    id = id,
    title = title,
    artist = artist,
    album = album,
    albumId = albumId,
    duration = duration,
    coverUrl = coverUrl,
    audioUrl = audioUrl,
    genre = genre
)

fun AlbumDto.toDomain(): Album = Album(
    id = id,
    title = title,
    artist = artist,
    coverUrl = coverUrl,
    year = year,
    genre = genre,
    trackIds = trackIds
)

fun PlaylistDto.toDomain(): Playlist = Playlist(
    id = id,
    name = name,
    userId = userId,
    trackIds = trackIds
)

fun AuthResponseDto.toSession(): AuthSession = AuthSession(
    userId = userId,
    name = name
)
