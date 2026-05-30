package com.example.musicapp.domain.repository

import com.example.musicapp.domain.model.AuthSession

interface AuthRepository {
    val isLoggedIn: Boolean
    val userName: String?
    val userEmail: String?
    val userRole: String?
    suspend fun register(name: String, email: String, password: String): Result<AuthSession>
    suspend fun login(email: String, password: String): Result<AuthSession>
    fun logout()
}
