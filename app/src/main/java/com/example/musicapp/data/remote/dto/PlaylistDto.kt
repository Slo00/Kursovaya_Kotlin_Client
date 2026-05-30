package com.example.musicapp.data.remote.dto

data class PlaylistDto(
    val id: Long = 0,
    val name: String = "",
    val userId: Long = 0,
    val trackIds: List<Long> = emptyList()
)
