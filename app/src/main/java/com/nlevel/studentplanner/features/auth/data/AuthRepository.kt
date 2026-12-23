
package com.nlevel.studentplanner.features.auth.data

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed class EmailRegistrationResult {
    data object Success : EmailRegistrationResult()

    data class Error(
        val message: String
    ) : EmailRegistrationResult()
}

sealed class EmailLoginResult {
    data object Success : EmailLoginResult()

    data class Error(
        val message: String
    ) : EmailLoginResult()
}

sealed class LinkPasswordResult {
    data object Success : LinkPasswordResult()

    data class Error(
        val message: String
    ) : LinkPasswordResult()
}

sealed class PasswordUpdateResult {
    data object Success : PasswordUpdateResult()

    data class Error(
        val message: String
    ) : PasswordUpdateResult()
}

sealed class PasswordResetResult {
    data object Success : PasswordResetResult()

    data class Error(
        val message: String
    ) : PasswordResetResult()
}

class AuthRepository(
    private val firebaseAuth: FirebaseAuth
) {

    suspend fun registerWithEmail(
        email: String,
        password: String
    ): EmailRegistrationResult {

        return suspendCancellableCoroutine { continuation ->

            firebaseAuth
                .createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (!continuation.isActive) return@addOnCompleteListener

                    val result = if (task.isSuccessful) {
                        EmailRegistrationResult.Success
                    } else {
                        val exception = task.exception

                        val message = when (
                            (exception as? FirebaseAuthException)?.errorCode
                        ) {
                            "ERROR_EMAIL_ALREADY_IN_USE" ->
                                "This email is already registered."

                            "ERROR_INVALID_EMAIL" ->
                                "Please enter a valid email address."

                            "ERROR_WEAK_PASSWORD" ->
                                "Your password is too weak."

                            "ERROR_NETWORK_REQUEST_FAILED" ->
                                "Network error. Please check your connection."

                            "ERROR_TOO_MANY_REQUESTS" ->
                                "Too many attempts. Please try again later."

                            else ->
                                exception?.localizedMessage
                                    ?: "Registration failed. Please try again."
                        }

                        EmailRegistrationResult.Error(message)
                    }

                    continuation.resume(result)
                }
        }
    }

    suspend fun loginWithEmail(
        email: String,
        password: String
    ): EmailLoginResult {

        return suspendCancellableCoroutine { continuation ->

            firebaseAuth
                .signInWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->

                    if (!continuation.isActive) return@addOnCompleteListener

                    val result = if (task.isSuccessful) {
                        EmailLoginResult.Success
                    } else {
                        val exception = task.exception

                        val message = when (
                            (exception as? FirebaseAuthException)?.errorCode
                        ) {
                            "ERROR_INVALID_EMAIL" ->
                                "Please enter a valid email address."

                            "ERROR_USER_NOT_FOUND",
                            "ERROR_WRONG_PASSWORD",
                            "ERROR_INVALID_CREDENTIAL" ->
                                "Incorrect email or password."

                            "ERROR_USER_DISABLED" ->
                                "This account has been disabled."

                            "ERROR_TOO_MANY_REQUESTS" ->
                                "Too many attempts. Please try again later."

                            "ERROR_NETWORK_REQUEST_FAILED" ->
                                "Network error. Please check your connection."

                            else ->
                                exception?.localizedMessage
                                    ?: "Login failed. Please try again."
                        }

                        EmailLoginResult.Error(message)
                    }

                    continuation.resume(result)
                }
        }
    }

    suspend fun linkPasswordToGoogleAccount(
        password: String
    ): LinkPasswordResult {

        return suspendCancellableCoroutine { continuation ->

            val user = firebaseAuth.currentUser

            if (user == null) {
                continuation.resume(
                    LinkPasswordResult.Error(
                        "Please sign in with Google before setting a password."
                    )
                )
                return@suspendCancellableCoroutine
            }

            val email = user.email

            if (email.isNullOrBlank()) {
                continuation.resume(
                    LinkPasswordResult.Error(
                        "Your Google account does not have an email address."
                    )
                )
                return@suspendCancellableCoroutine
            }

            val hasEmailPasswordProvider = user.providerData.any {
                it.providerId == EmailAuthProvider.PROVIDER_ID
            }

            if (hasEmailPasswordProvider) {
                continuation.resume(
                    LinkPasswordResult.Error(
                        "Email and password are already linked to this account."
                    )
                )
                return@suspendCancellableCoroutine
            }

            val credential = EmailAuthProvider.getCredential(
                email,
                password
            )

            user.linkWithCredential(credential)
                .addOnCompleteListener { task ->

                    if (!continuation.isActive) {
                        return@addOnCompleteListener
                    }

                    val result = if (task.isSuccessful) {
                        LinkPasswordResult.Success
                    } else {
                        val exception = task.exception

                        val message = when (
                            (exception as? FirebaseAuthException)?.errorCode
                        ) {
                            "ERROR_WEAK_PASSWORD" ->
                                "Your password must be stronger."

                            "ERROR_EMAIL_ALREADY_IN_USE",
                            "ERROR_CREDENTIAL_ALREADY_IN_USE" ->
                                "This email is already linked to another account."

                            "ERROR_PROVIDER_ALREADY_LINKED" ->
                                "Email and password are already linked."

                            "ERROR_REQUIRES_RECENT_LOGIN" ->
                                "Please sign in with Google again, then try setting your password."

                            else ->
                                exception?.localizedMessage
                                    ?: "Could not link your password. Please try again."
                        }

                        LinkPasswordResult.Error(message)
                    }

                    continuation.resume(result)
                }
        }
    }

    suspend fun updatePassword(
        currentPassword: String?,
        newPassword: String
    ): PasswordUpdateResult {
        return suspendCancellableCoroutine { continuation ->
            val user = firebaseAuth.currentUser
            if (user == null) {
                continuation.resume(PasswordUpdateResult.Error("No user is signed in."))
                return@suspendCancellableCoroutine
            }

            val email = user.email
            val executeUpdate = {
                user.updatePassword(newPassword)
                    .addOnCompleteListener { task ->
                        if (!continuation.isActive) return@addOnCompleteListener
                        if (task.isSuccessful) {
                            continuation.resume(PasswordUpdateResult.Success)
                        } else {
                            val exception = task.exception
                            val message = when ((exception as? FirebaseAuthException)?.errorCode) {
                                "ERROR_WEAK_PASSWORD" -> "Password is too weak. Please choose a stronger password."
                                "ERROR_REQUIRES_RECENT_LOGIN" -> "Please re-enter your current password or log in again to change password."
                                else -> exception?.localizedMessage ?: "Password update failed. Please try again."
                            }
                            continuation.resume(PasswordUpdateResult.Error(message))
                        }
                    }
            }

            if (!currentPassword.isNullOrBlank() && !email.isNullOrBlank()) {
                val credential = EmailAuthProvider.getCredential(email, currentPassword)
                user.reauthenticate(credential)
                    .addOnCompleteListener { reauthTask ->
                        if (!reauthTask.isSuccessful) {
                            if (continuation.isActive) {
                                continuation.resume(PasswordUpdateResult.Error("Current password is incorrect."))
                            }
                        } else {
                            executeUpdate()
                        }
                    }
            } else {
                executeUpdate()
            }
        }
    }

    suspend fun sendPasswordResetEmail(
        email: String
    ): PasswordResetResult {
        return suspendCancellableCoroutine { continuation ->
            firebaseAuth
                .sendPasswordResetEmail(email.trim())
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener

                    val result = if (task.isSuccessful) {
                        PasswordResetResult.Success
                    } else {
                        val exception = task.exception
                        val message = when (
                            (exception as? FirebaseAuthException)?.errorCode
                        ) {
                            "ERROR_INVALID_EMAIL" ->
                                "Please enter a valid email address."

                            "ERROR_USER_NOT_FOUND" ->
                                "No account found with this email address."

                            "ERROR_TOO_MANY_REQUESTS" ->
                                "Too many attempts. Please try again later."

                            "ERROR_NETWORK_REQUEST_FAILED" ->
                                "Network error. Please check your connection."

                            else ->
                                exception?.localizedMessage
                                    ?: "Failed to send reset email. Please try again."
                        }

                        PasswordResetResult.Error(message)
                    }

                    continuation.resume(result)
                }
        }
    }
}
