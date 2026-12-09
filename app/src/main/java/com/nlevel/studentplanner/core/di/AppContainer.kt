
package com.nlevel.studentplanner.core.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.features.auth.data.AuthRepository
import com.nlevel.studentplanner.features.auth.presentation.AuthViewModelFactory

/**
 * Manual dependency injection container for NLevel.
 */
interface AppContainer {
    val applicationContext: Context
    val authRepository: AuthRepository
    val authViewModelFactory: AuthViewModelFactory
}

/**
 * Default AppContainer implementation.
 */
class DefaultAppContainer(
    override val applicationContext: Context
) : AppContainer {

    override val authRepository: AuthRepository by lazy {
        AuthRepository(
            firebaseAuth = FirebaseAuth.getInstance()
        )
    }

    override val authViewModelFactory: AuthViewModelFactory by lazy {
        AuthViewModelFactory(authRepository)
    }
}
