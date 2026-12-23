
package com.nlevel.studentplanner.core.auth

import com.nlevel.studentplanner.R
import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class GoogleAuthClient(
    private val activity: Activity
) {
    private val credentialManager =
        CredentialManager.create(activity)

    private val firebaseAuth =
        FirebaseAuth.getInstance()
 
    suspend fun signIn(): FirebaseUser {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(
                activity.getString(R.string.default_web_client_id)
            )
            .setFilterByAuthorizedAccounts(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(
            context = activity,
            request = request
        )

        val credential = result.credential

        if (
            credential !is CustomCredential ||
            credential.type != TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw IllegalStateException("Invalid Google credential")
        }

        val googleCredential =
            GoogleIdTokenCredential.createFrom(credential.data)

        val firebaseCredential = GoogleAuthProvider.getCredential(
            googleCredential.idToken,
            null
        )

        return suspendCancellableCoroutine { continuation ->
            firebaseAuth.signInWithCredential(firebaseCredential)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = task.result?.user

                        if (user != null && continuation.isActive) {
                            continuation.resume(user)
                        } else if (continuation.isActive) {
                            continuation.resumeWithException(
                                Exception("Google sign-in returned no user")
                            )
                        }
                    } else if (continuation.isActive) {
                        continuation.resumeWithException(
                            task.exception
                                ?: Exception("Google sign-in failed")
                        )
                    }
                }
        }
    }
}
