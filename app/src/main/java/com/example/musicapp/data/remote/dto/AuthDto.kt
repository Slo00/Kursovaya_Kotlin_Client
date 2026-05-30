package com.example.musicapp.data.remote.dto

data class RegisterRequest(val name: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class AuthResponseDto(
    val token: String = "",
    val userId: Long = 0,
    val name: String = "",
    val role: String? = null
)
data class CreatePlaylistRequest(val name: String)
data class AddTrackRequest(val trackId: Long)
