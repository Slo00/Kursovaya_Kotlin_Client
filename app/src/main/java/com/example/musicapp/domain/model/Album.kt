package com.example.musicapp.domain.model

data class Album(
    val id: Long = 0,
    val title: String = "",
    val artist: String = "",
    val coverUrl: String = "",
    val year: Int = 0,
    val genre: String = "",
    val trackIds: List<Long> = emptyList()
)
