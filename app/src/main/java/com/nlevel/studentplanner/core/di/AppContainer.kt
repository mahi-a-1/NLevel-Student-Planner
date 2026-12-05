package com.nlevel.studentplanner.core.di

import android.content.Context

/**
 * Manual dependency injection container for NLevel repositories, database, and schedulers.
 */
interface AppContainer {
    val applicationContext: Context
}

/**
 * Default [AppContainer] implementation wired at application startup.
 */
class DefaultAppContainer(
    override val applicationContext: Context
) : AppContainer
