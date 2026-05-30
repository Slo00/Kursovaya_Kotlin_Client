package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.AuthSession
import com.example.musicapp.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(name: String, email: String, password: String): Result<AuthSession> =
        repository.register(name, email, password)
}
