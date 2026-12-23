package com.nlevel.studentplanner

import android.app.Application
import com.nlevel.studentplanner.core.di.AppContainer
import com.nlevel.studentplanner.core.di.DefaultAppContainer

/**
 * Application entry point holding the manual dependency injection [AppContainer].
 */
class NLevelApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(applicationContext)
    }
}


 