package com.example.musicapp.data.remote.dto

data class TrackDto(
    val id: Long = 0,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val albumId: Long = 0,
    val duration: Int = 0,
    val coverUrl: String = "",
    val audioUrl: String = "",
    val genre: String = ""
)
