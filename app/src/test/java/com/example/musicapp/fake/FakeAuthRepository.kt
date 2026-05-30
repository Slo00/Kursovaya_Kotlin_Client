package com.example.musicapp.fake

import com.example.musicapp.domain.model.AuthSession
import com.example.musicapp.domain.repository.AuthRepository

class FakeAuthRepository : AuthRepository {

    private data class Account(val name: String, val password: String)

    private val accounts = mutableMapOf<String, Account>()
    private var loggedInName: String? = null
    private var loggedInEmail: String? = null
    private var loggedInRole: String? = null

    override val isLoggedIn: Boolean get() = loggedInName != null
    override val userName: String? get() = loggedInName
    override val userEmail: String? get() = loggedInEmail
    override val userRole: String? get() = loggedInRole

    override suspend fun register(name: String, email: String, password: String): Result<AuthSession> {
        if (accounts.containsKey(email)) {
            return Result.failure(RuntimeException("Email already registered"))
        }
        accounts[email] = Account(name, password)
        loggedInName = name
        loggedInEmail = email
        loggedInRole = "user"
        return Result.success(AuthSession(userId = accounts.size.toLong(), name = name))
    }

    override suspend fun login(email: String, password: String): Result<AuthSession> {
        val account = accounts[email] ?: return Result.failure(RuntimeException("Invalid credentials"))
        if (account.password != password) {
            return Result.failure(RuntimeException("Invalid credentials"))
        }
        loggedInName = account.name
        loggedInEmail = email
        loggedInRole = "user"
        return Result.success(AuthSession(userId = 1L, name = account.name))
    }

    override fun logout() {
        loggedInName = null
        loggedInEmail = null
        loggedInRole = null
    }
}
