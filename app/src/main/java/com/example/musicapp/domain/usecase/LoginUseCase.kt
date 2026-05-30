package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.AuthSession
import com.example.musicapp.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthSession> =
        repository.login(email, password)

    val userName: String? get() = repository.userName
    val userEmail: String? get() = repository.userEmail
    val userRole: String? get() = repository.userRole
}
