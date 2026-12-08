package com.nlevel.studentplanner.features.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.nlevel.studentplanner.BuildConfig
import com.nlevel.studentplanner.core.network.SupabaseManager
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email as EmailProvider
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.security.MessageDigest
import java.util.UUID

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

    fun clearMessages() {
        _uiState.value = AuthUiState.Idle
    }

    fun signIn(emailInput: String, passwordInput: String, onSuccess: () -> Unit) {
        val trimmedEmail = emailInput.trim()
        if (!isValidEmail(trimmedEmail)) {
            _uiState.value = AuthUiState.Error("Please enter a valid email address.")
            return
        }
        if (passwordInput.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your password.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.signInWith(EmailProvider) {
                    email = trimmedEmail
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
        val trimmedName = fullName.trim()
        val trimmedEmail = emailInput.trim()
        if (trimmedName.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your full name.")
            return
        }
        if (!isValidEmail(trimmedEmail)) {
            _uiState.value = AuthUiState.Error("Please enter a valid email address.")
            return
        }
        if (passwordInput.length < 8) {
            _uiState.value = AuthUiState.Error("Password must be at least 8 characters.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.signUpWith(EmailProvider) {
                    email = trimmedEmail
                    password = passwordInput
                    data = buildJsonObject {
                        put("full_name", trimmedName)
                    }
                }
                _uiState.value = AuthUiState.NeedsVerification(trimmedEmail)
                onVerificationNeeded()
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun verifyOtp(email: String, otp: String, onSuccess: () -> Unit) {
        val trimmedEmail = email.trim()
        val trimmedOtp = otp.trim()
        if (trimmedOtp.length < 6) {
            _uiState.value = AuthUiState.Error("Please enter the 6-digit verification code.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.verifyEmailOtp(
                    type = OtpType.Email.SIGNUP,
                    email = trimmedEmail,
                    token = trimmedOtp
                )
                _uiState.value = AuthUiState.Success("Account verified successfully!")
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun forgotPassword(emailInput: String, onSent: () -> Unit) {
        val trimmedEmail = emailInput.trim()
        if (!isValidEmail(trimmedEmail)) {
            _uiState.value = AuthUiState.Error("Please enter a valid email address.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.resetPasswordForEmail(
                    email = trimmedEmail,
                    redirectUrl = "io.github.jan.supabase://auth-callback"
                )
            } catch (_: Exception) {
                // Intentionally avoid leaking whether an email is registered
            }
            _uiState.value = AuthUiState.Success("If this email is registered, we have sent password reset instructions to your inbox.")
            onSent()
        }
    }

    fun signInWithGoogle(context: Context, onSuccess: () -> Unit) {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        if (webClientId.isBlank()) {
            // Fallback to browser OAuth when GOOGLE_WEB_CLIENT_ID is not yet configured
            signInWithGoogleOAuth()
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val rawNonce = UUID.randomUUID().toString()
                val hashedNonce = sha256Hex(rawNonce)

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .setNonce(hashedNonce)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(context)
                val result = credentialManager.getCredential(
                    context = context,
                    request = request
                )

                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    SupabaseManager.client.auth.signInWith(IDToken) {
                        provider = Google
                        idToken = googleIdTokenCredential.idToken
                        nonce = rawNonce
                    }
                    _uiState.value = AuthUiState.Success("Signed in with Google!")
                    onSuccess()
                } else {
                    _uiState.value = AuthUiState.Error("Unexpected Google credential type.")
                }
            } catch (_: GetCredentialCancellationException) {
                _uiState.value = AuthUiState.Idle
            } catch (_: NoCredentialException) {
                // No Google account found in Credential Manager or client ID mismatch; fall back to OAuth
                signInWithGoogleOAuth()
            } catch (e: GetCredentialException) {
                _uiState.value = AuthUiState.Error(e.errorMessage?.toString() ?: "Google Sign-In failed.")
            } catch (e: GoogleIdTokenParsingException) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    private fun signInWithGoogleOAuth() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                SupabaseManager.client.auth.signInWith(Google)
                _uiState.value = AuthUiState.Success("Complete Google Sign-In in your browser to continue.")
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(formatErrorMessage(e))
            }
        }
    }

    private fun isValidEmail(email: String): Boolean =
        EMAIL_REGEX.matches(email)

    private fun sha256Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun formatErrorMessage(e: Exception): String {
        val msg = e.localizedMessage ?: e.message ?: "Unknown error occurred"
        return when {
            msg.contains("already registered", ignoreCase = true) ||
                msg.contains("email_exists", ignoreCase = true) ||
                msg.contains("user_already_exists", ignoreCase = true) ->
                "An account with this email already exists. Please sign in instead."
            msg.contains("email_not_confirmed", ignoreCase = true) ->
                "Email not confirmed. Please check your inbox or enter your verification code."
            msg.contains("Invalid login credentials", ignoreCase = true) ||
                msg.contains("invalid_credentials", ignoreCase = true) ->
                "Invalid email or password. Please check your credentials."
            msg.contains("otp_expired", ignoreCase = true) ||
                msg.contains("Token has expired", ignoreCase = true) ->
                "Verification code is invalid or has expired."
            msg.contains("HTTP request", ignoreCase = true) ||
                msg.contains("Unable to resolve host", ignoreCase = true) ->
                "Network connection error. Please check your internet."
            else -> msg.substringBefore("\n").take(120)
        }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
