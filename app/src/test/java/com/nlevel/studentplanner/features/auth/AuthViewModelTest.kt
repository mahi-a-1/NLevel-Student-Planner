package com.nlevel.studentplanner.features.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthViewModelTest {
    @Test
    fun signIn_withInvalidEmail_setsErrorState() {
        val viewModel = AuthViewModel()
        viewModel.signIn("not-an-email", "password123") {}

        val state = viewModel.uiState.value
        assertTrue(state is AuthUiState.Error)
        assertEquals("Please enter a valid email address.", (state as AuthUiState.Error).message)
    }

    @Test
    fun signIn_withBlankPassword_setsErrorState() {
        val viewModel = AuthViewModel()
        viewModel.signIn("student@example.com", "   ") {}

        val state = viewModel.uiState.value
        assertTrue(state is AuthUiState.Error)
        assertEquals("Please enter your password.", (state as AuthUiState.Error).message)
    }

    @Test
    fun signUp_withShortPassword_setsErrorState() {
        val viewModel = AuthViewModel()
        viewModel.signUp("Alex Student", "student@example.com", "12345") {}

        val state = viewModel.uiState.value
        assertTrue(state is AuthUiState.Error)
        assertEquals("Password must be at least 8 characters.", (state as AuthUiState.Error).message)
    }

    @Test
    fun clearMessages_resetsStateToIdle() {
        val viewModel = AuthViewModel()
        viewModel.signIn("bad-email", "pass") {}
        assertTrue(viewModel.uiState.value is AuthUiState.Error)

        viewModel.clearMessages()
        assertEquals(AuthUiState.Idle, viewModel.uiState.value)
    }
}
