package com.example.musicapp.data.remote.dto

data class AlbumDto(
    val id: Long = 0,
    val title: String = "",
    val artist: String = "",
    val coverUrl: String = "",
    val year: Int = 0,
    val genre: String = "",
    val trackIds: List<Long> = emptyList()
)
