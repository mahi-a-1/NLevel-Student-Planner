package com.nlevel.studentplanner.features.settings.presentation

import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.nlevel.studentplanner.features.auth.data.AuthRepository
import com.nlevel.studentplanner.features.auth.data.PasswordUpdateResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest

data class SettingsUiState(
    val selectedAvatar: String = "👩‍🎓",
    val userName: String = "",
    val userEmail: String = "",
    val userId: String = "",
    val providerId: String = "Email/Password",
    val isEmailVerified: Boolean = false,
    val isLocalPinSet: Boolean = false,
    val isLoadingPassword: Boolean = false,
    val passwordMessage: String? = null,
    val isPasswordSuccess: Boolean = false,
    val localPinMessage: String? = null,
    val isLocalPinSuccess: Boolean = false
)

class SettingsViewModel(
    private val authRepository: AuthRepository,
    context: Context
) : ViewModel() {

    private val applicationContext = context.applicationContext
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val currentUser = firebaseAuth.currentUser

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    fun loadUserData() {
        val uid = currentUser?.uid ?: "guest"
        val prefs = applicationContext.getSharedPreferences("nlevel_profiles", Context.MODE_PRIVATE)

        val avatar = prefs.getString("avatar_$uid", "👩‍🎓") ?: "👩‍🎓"
        val savedName = prefs.getString("name_$uid", null)
        val email = currentUser?.email ?: "student@nlevel.com"

        val displayName: String = when {
            !savedName.isNullOrBlank() -> savedName
            !currentUser?.displayName.isNullOrBlank() -> currentUser.displayName.orEmpty()
            else -> email.substringBefore("@")
                .replace(".", " ")
                .replace("-", " ")
                .replace("_", " ")
                .split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { word ->
                    word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }
                .ifBlank { "Student User" }
        }

        val provider = currentUser?.providerData?.firstOrNull()?.providerId ?: "Firebase"
        val pinStr = prefs.getString("local_app_pin_$uid", null)
        val hasLocalPin = !pinStr.isNullOrEmpty()

        _uiState.value = SettingsUiState(
            selectedAvatar = avatar,
            userName = displayName,
            userEmail = email,
            userId = currentUser?.uid ?: "Not Authenticated",
            providerId = if (provider.contains("google")) "Google Account" else "Email & Password",
            isEmailVerified = currentUser?.isEmailVerified ?: false,
            isLocalPinSet = hasLocalPin
        )
    }

    fun selectAvatar(avatar: String) {
        val uid = currentUser?.uid ?: "guest"
        applicationContext.getSharedPreferences("nlevel_profiles", Context.MODE_PRIVATE).edit {
            putString("avatar_$uid", avatar)
        }
        _uiState.value = _uiState.value.copy(selectedAvatar = avatar)
    }

    fun updateUserName(name: String) {
        if (name.isBlank()) return
        val trimmedName = name.trim()
        val uid = currentUser?.uid ?: "guest"

        applicationContext.getSharedPreferences("nlevel_profiles", Context.MODE_PRIVATE).edit {
            putString("name_$uid", trimmedName)
        }

        if (currentUser != null) {
            val profileUpdates = userProfileChangeRequest {
                displayName = trimmedName
            }
            currentUser.updateProfile(profileUpdates)
        }

        _uiState.value = _uiState.value.copy(userName = trimmedName)
    }

    fun updateAccountPassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        if (newPassword.length < 6) {
            _uiState.value = _uiState.value.copy(
                passwordMessage = "New password must be at least 6 characters long.",
                isPasswordSuccess = false
            )
            return
        }

        if (newPassword != confirmPassword) {
            _uiState.value = _uiState.value.copy(
                passwordMessage = "New passwords do not match.",
                isPasswordSuccess = false
            )
            return
        }

        _uiState.value = _uiState.value.copy(isLoadingPassword = true, passwordMessage = null)

        viewModelScope.launch {
            val result = authRepository.updatePassword(
                currentPassword = currentPassword.ifBlank { null },
                newPassword = newPassword
            )

            when (result) {
                is PasswordUpdateResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoadingPassword = false,
                        passwordMessage = "Account password updated successfully!",
                        isPasswordSuccess = true
                    )
                }
                is PasswordUpdateResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoadingPassword = false,
                        passwordMessage = result.message,
                        isPasswordSuccess = false
                    )
                }
            }
        }
    }

    fun createLocalPin(pin: String, confirmPin: String) {
        if (pin.length !in 4..6 || !pin.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(
                localPinMessage = "PIN must be between 4 and 6 digits.",
                isLocalPinSuccess = false
            )
            return
        }

        if (pin != confirmPin) {
            _uiState.value = _uiState.value.copy(
                localPinMessage = "PIN confirmation does not match.",
                isLocalPinSuccess = false
            )
            return
        }

        val uid = currentUser?.uid ?: "guest"
        val hashed = hashPin(pin)
        applicationContext.getSharedPreferences("nlevel_profiles", Context.MODE_PRIVATE).edit {
            putString("local_app_pin_$uid", hashed)
        }

        _uiState.value = _uiState.value.copy(
            isLocalPinSet = true,
            localPinMessage = "Local app PIN created successfully!",
            isLocalPinSuccess = true
        )
    }

    fun changeLocalPin(currentPin: String, newPin: String, confirmPin: String) {
        val uid = currentUser?.uid ?: "guest"
        val prefs = applicationContext.getSharedPreferences("nlevel_profiles", Context.MODE_PRIVATE)
        val savedHash = prefs.getString("local_app_pin_$uid", null)

        if (savedHash.isNullOrEmpty() || hashPin(currentPin) != savedHash) {
            _uiState.value = _uiState.value.copy(
                localPinMessage = "Current PIN is incorrect.",
                isLocalPinSuccess = false
            )
            return
        }

        if (newPin.length !in 4..6 || !newPin.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(
                localPinMessage = "New PIN must be between 4 and 6 digits.",
                isLocalPinSuccess = false
            )
            return
        }

        if (newPin != confirmPin) {
            _uiState.value = _uiState.value.copy(
                localPinMessage = "New PIN confirmation does not match.",
                isLocalPinSuccess = false
            )
            return
        }

        val newHashed = hashPin(newPin)
        prefs.edit {
            putString("local_app_pin_$uid", newHashed)
        }

        _uiState.value = _uiState.value.copy(
            isLocalPinSet = true,
            localPinMessage = "Local app PIN changed successfully!",
            isLocalPinSuccess = true
        )
    }

    fun removeLocalPin(currentPin: String) {
        val uid = currentUser?.uid ?: "guest"
        val prefs = applicationContext.getSharedPreferences("nlevel_profiles", Context.MODE_PRIVATE)
        val savedHash = prefs.getString("local_app_pin_$uid", null)

        if (savedHash.isNullOrEmpty() || hashPin(currentPin) != savedHash) {
            _uiState.value = _uiState.value.copy(
                localPinMessage = "Current PIN is incorrect.",
                isLocalPinSuccess = false
            )
            return
        }

        prefs.edit {
            remove("local_app_pin_$uid")
        }

        _uiState.value = _uiState.value.copy(
            isLocalPinSet = false,
            localPinMessage = "Local app PIN removed.",
            isLocalPinSuccess = true
        )
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            passwordMessage = null,
            localPinMessage = null
        )
    }

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
