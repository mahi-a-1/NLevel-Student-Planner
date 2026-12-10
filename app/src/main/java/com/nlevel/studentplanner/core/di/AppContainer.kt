
package com.nlevel.studentplanner.core.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.nlevel.studentplanner.core.database.NLevelDatabase
import com.nlevel.studentplanner.features.auth.data.AuthRepository
import com.nlevel.studentplanner.features.auth.presentation.AuthViewModelFactory
import com.nlevel.studentplanner.features.tasks.data.TaskRemoteDataSource
import com.nlevel.studentplanner.features.tasks.data.TaskRepository
import com.nlevel.studentplanner.features.tasks.presentation.TasksViewModelFactory

interface AppContainer {
    val applicationContext: Context

    val authRepository: AuthRepository
    val authViewModelFactory: AuthViewModelFactory
    val tasksViewModelFactory: TasksViewModelFactory
    val database: NLevelDatabase
    val taskDao: com.nlevel.studentplanner.core.database.TaskDao
    val firestore: FirebaseFirestore

    val taskRemoteDataSource: TaskRemoteDataSource
    val taskRepository: TaskRepository
}

class DefaultAppContainer(
    override val applicationContext: Context
) : AppContainer {

    private val firebaseAuth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(firebaseAuth)
    }

    override val authViewModelFactory: AuthViewModelFactory by lazy {
        AuthViewModelFactory(authRepository)
    }

    override val database: NLevelDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            NLevelDatabase::class.java,
            "nlevel_database"
        )
            .addMigrations(NLevelDatabase.MIGRATION_1_2)
            .build()
    }



    override val taskDao by lazy {
        database.taskDao()
    }

    override val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    override val taskRemoteDataSource by lazy {
        TaskRemoteDataSource(firestore)
    }

    override val taskRepository by lazy {
        TaskRepository(
            taskDao = taskDao,
            remoteDataSource = taskRemoteDataSource,
            firebaseAuth = firebaseAuth
        )
    }
    override val tasksViewModelFactory: TasksViewModelFactory by lazy {
        TasksViewModelFactory(taskRepository)
    }
}
