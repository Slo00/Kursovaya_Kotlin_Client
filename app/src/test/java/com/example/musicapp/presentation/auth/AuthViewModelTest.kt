package com.example.musicapp.presentation.auth

import com.example.musicapp.domain.usecase.IsLoggedInUseCase
import com.example.musicapp.domain.usecase.LoginUseCase
import com.example.musicapp.domain.usecase.LogoutUseCase
import com.example.musicapp.domain.usecase.RegisterUseCase
import com.example.musicapp.fake.FakeAuthRepository
import com.example.musicapp.presentation.screens.auth.AuthViewModel
import com.example.musicapp.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        repository = FakeAuthRepository()
        viewModel = AuthViewModel(
            loginUseCase = LoginUseCase(repository),
            registerUseCase = RegisterUseCase(repository),
            logoutUseCase = LogoutUseCase(repository),
            isLoggedInUseCase = IsLoggedInUseCase(repository)
        )
    }

    @Test
    fun `register then login succeeds`() = runTest {
        viewModel.register("Bob", "bob@example.com", "secret")
        assertTrue(viewModel.uiState.value.isSuccess)
        assertTrue(viewModel.isLoggedIn)
    }

    @Test
    fun `login with wrong password sets error`() = runTest {
        viewModel.register("Bob", "bob@example.com", "secret")
        viewModel.logout()
        viewModel.login("bob@example.com", "wrong")
        val state = viewModel.uiState.value
        assertFalse(state.isSuccess)
        assertNotNull(state.error)
    }

    @Test
    fun `logout clears state`() = runTest {
        viewModel.register("Bob", "bob@example.com", "secret")
        viewModel.logout()
        assertFalse(viewModel.isLoggedIn)
        assertEquals(false, viewModel.uiState.value.isSuccess)
    }
}
