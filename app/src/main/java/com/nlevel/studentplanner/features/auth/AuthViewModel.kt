package com.nlevel.studentplanner.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlevel.studentplanner.core.network.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email as EmailProvider
import io.github.jan.supabase.auth.providers.Google
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
    data class NeedsVerification(val email: String) : AuthUiState
}

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(emailInput: String, passwordInput: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.signInWith(EmailProvider) {
                    email = emailInput
                    password = passwordInput
                }
                _uiState.value = AuthUiState.Success("Signed in successfully!")
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun signUp(fullName: String, emailInput: String, passwordInput: String, onVerificationNeeded: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.signUpWith(EmailProvider) {
                    email = emailInput
                    password = passwordInput
                    data = buildJsonObject {
                        put("full_name", fullName)
                    }
                }
                _uiState.value = AuthUiState.NeedsVerification(emailInput)
                onVerificationNeeded()
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun verifyOtp(email: String, otp: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.verifyEmailOtp(
                    type = io.github.jan.supabase.auth.OtpType.Email.SIGNUP,
                    email = email,
                    token = otp
                )
                _uiState.value = AuthUiState.Success("Account verified successfully!")
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun forgotPassword(emailInput: String, onSent: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.resetPasswordForEmail(
                    email = emailInput,
                    redirectUrl = "io.github.jan.supabase://auth-callback"
                )
                _uiState.value = AuthUiState.Success("Password reset email sent! Check your inbox.")
                onSent()
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun signInWithGoogle(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.signInWith(Google)
                _uiState.value = AuthUiState.Success("Google Sign-In initiated")
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    private fun formatErrorMessage(e: Exception): String {
        val msg = e.localizedMessage ?: e.message ?: "Unknown error occurred"
        return when {
            msg.contains("email_not_confirmed", ignoreCase = true) ->
                "Email not confirmed. Please check your inbox or enter OTP."
            msg.contains("Invalid login credentials", ignoreCase = true) ->
                "Invalid email or password. Please check your credentials."
            msg.contains("User already registered", ignoreCase = true) ->
                "An account with this email already exists. Try signing in."
            else -> {
                if (msg.contains("HTTP request", ignoreCase = true)) {
                    "Network connection error. Please check your internet."
                } else {
                    msg.substringBefore("\n").take(120)
                }
            }
        }
    }
}
