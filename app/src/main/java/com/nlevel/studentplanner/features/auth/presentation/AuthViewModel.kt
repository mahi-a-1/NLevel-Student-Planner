
package com.nlevel.studentplanner.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlevel.studentplanner.features.auth.data.AuthRepository
import com.nlevel.studentplanner.features.auth.data.EmailLoginResult
import com.nlevel.studentplanner.features.auth.data.EmailRegistrationResult
import com.nlevel.studentplanner.features.auth.data.LinkPasswordResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.nlevel.studentplanner.features.auth.data.PasswordResetResult

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val isPasswordLinked: Boolean = false,
    val isResetEmailSent: Boolean = false,
    val errorMessage: String? = null,
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun register(email: String, password: String) {

        if (email.isBlank()) {
            _uiState.value = AuthUiState(
                errorMessage = "Email is required."
            )
            return
        }

        if (password.isBlank()) {
            _uiState.value = AuthUiState(
                errorMessage = "Password is required."
            )
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = AuthUiState(
                errorMessage = "Please enter a valid email address."
            )
            return
        }

        if (password.length < 6) {
            _uiState.value = AuthUiState(
                errorMessage = "Password must contain at least 6 characters."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            when (
                val result = authRepository.registerWithEmail(
                    email.trim(),
                    password
                )
            ) {
                is EmailRegistrationResult.Success -> {
                    _uiState.value = AuthUiState(isSuccess = true)
                }

                is EmailRegistrationResult.Error -> {
                    _uiState.value = AuthUiState(
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {

        if (email.isBlank()) {
            _uiState.value = AuthUiState(
                errorMessage = "Email is required."
            )
            return
        }

        if (password.isBlank()) {
            _uiState.value = AuthUiState(
                errorMessage = "Password is required."
            )
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = AuthUiState(
                errorMessage = "Please enter a valid email address."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            when (
                val result = authRepository.loginWithEmail(
                    email.trim(),
                    password
                )
            ) {
                is EmailLoginResult.Success -> {
                    _uiState.value = AuthUiState(isSuccess = true)
                }

                is EmailLoginResult.Error -> {
                    _uiState.value = AuthUiState(
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun linkPassword(password: String) {

        if (password.length < 6) {
            _uiState.value = AuthUiState(
                errorMessage = "Password must contain at least 6 characters."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            when (
                val result = authRepository.linkPasswordToGoogleAccount(
                    password
                )
            ) {
                is LinkPasswordResult.Success -> {
                    _uiState.value = AuthUiState(
                        isPasswordLinked = true
                    )
                }

                is LinkPasswordResult.Error -> {
                    _uiState.value = AuthUiState(
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun sendPasswordResetEmail(email: String) {
        if (email.isBlank()) {
            _uiState.value = AuthUiState(
                errorMessage = "Email is required."
            )
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState(
                errorMessage = "Please enter a valid email address."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            when (val result = authRepository.sendPasswordResetEmail(email.trim())) {
                is PasswordResetResult.Success -> {
                    _uiState.value = AuthUiState(
                        isResetEmailSent = true
                    )
                }

                is PasswordResetResult.Error -> {
                    _uiState.value = AuthUiState(
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            isSuccess = false,
            isPasswordLinked = false,
            isResetEmailSent = false
        )
    }
}
