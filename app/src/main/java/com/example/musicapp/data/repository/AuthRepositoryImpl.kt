package com.example.musicapp.data.repository

import com.example.musicapp.data.mapper.toSession
import com.example.musicapp.data.remote.MusicApiService
import com.example.musicapp.data.remote.TokenManager
import com.example.musicapp.data.remote.dto.AuthResponseDto
import com.example.musicapp.data.remote.dto.LoginRequest
import com.example.musicapp.data.remote.dto.RegisterRequest
import com.example.musicapp.domain.model.AuthSession
import com.example.musicapp.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: MusicApiService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override val isLoggedIn: Boolean get() = tokenManager.isLoggedIn
    override val userName: String? get() = tokenManager.userName
    override val userEmail: String? get() = tokenManager.userEmail
    override val userRole: String? get() = tokenManager.userRole

    override suspend fun register(name: String, email: String, password: String): Result<AuthSession> =
        runCatching {
            val response = api.register(RegisterRequest(name, email, password))
            saveAuth(response, email)
            response.toSession()
        }

    override suspend fun login(email: String, password: String): Result<AuthSession> =
        runCatching {
            val response = api.login(LoginRequest(email, password))
            saveAuth(response, email)
            response.toSession()
        }

    override fun logout() {
        tokenManager.clear()
    }

    private fun saveAuth(response: AuthResponseDto, email: String) {
        tokenManager.token = response.token
        tokenManager.userId = response.userId
        tokenManager.userName = response.name
        tokenManager.userEmail = email
        tokenManager.userRole = response.role ?: "user"
    }
}
