package com.example.musicapp.domain.model

data class Playlist(
    val id: Long = 0,
    val name: String = "",
    val userId: Long = 0,
    val trackIds: List<Long> = emptyList()
)
