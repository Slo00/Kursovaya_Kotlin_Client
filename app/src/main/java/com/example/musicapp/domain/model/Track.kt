package com.example.musicapp.domain.model

data class Track(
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
