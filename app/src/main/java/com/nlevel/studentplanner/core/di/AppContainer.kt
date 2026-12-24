package com.nlevel.studentplanner.core.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.nlevel.studentplanner.core.database.NLevelDatabase
import com.nlevel.studentplanner.core.database.TaskDao
import com.nlevel.studentplanner.features.auth.data.AuthRepository
import com.nlevel.studentplanner.features.auth.presentation.AuthViewModelFactory
import com.nlevel.studentplanner.features.reminders.data.ReminderRepository
import com.nlevel.studentplanner.features.reminders.presentation.ReminderViewModelFactory
import com.nlevel.studentplanner.features.reports.presentation.ReportsViewModelFactory
import com.nlevel.studentplanner.features.schedule.ScheduleRepository
import com.nlevel.studentplanner.features.schedule.ScheduleViewModelFactory
import com.nlevel.studentplanner.features.settings.presentation.SettingsViewModelFactory
import com.nlevel.studentplanner.features.study_planner.data.StudyRepository
import com.nlevel.studentplanner.features.study_planner.presentation.StudyViewModelFactory
import com.nlevel.studentplanner.features.tasks.data.TaskRemoteDataSource
import com.nlevel.studentplanner.features.tasks.data.TaskRepository
import com.nlevel.studentplanner.features.tasks.data.TaskSyncScheduler
import com.nlevel.studentplanner.features.tasks.presentation.TasksViewModelFactory

interface AppContainer {
    val applicationContext: Context

    val authRepository: AuthRepository
    val authViewModelFactory: AuthViewModelFactory
    val tasksViewModelFactory: TasksViewModelFactory
    val settingsViewModelFactory: SettingsViewModelFactory
    val reportsViewModelFactory: ReportsViewModelFactory
    val database: NLevelDatabase
    val taskDao: TaskDao
    val firestore: FirebaseFirestore

    val taskRemoteDataSource: TaskRemoteDataSource
    val taskRepository: TaskRepository
    val scheduleRepository: ScheduleRepository
    val scheduleViewModelFactory: ScheduleViewModelFactory
    val studyRepository: StudyRepository
    val studyViewModelFactory: StudyViewModelFactory
    val reminderRepository: ReminderRepository
    val reminderViewModelFactory: ReminderViewModelFactory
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
            .addMigrations(
                NLevelDatabase.MIGRATION_1_2,
                NLevelDatabase.MIGRATION_2_3,
                NLevelDatabase.MIGRATION_3_4,
                NLevelDatabase.MIGRATION_4_5,
                NLevelDatabase.MIGRATION_5_6
            )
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
            taskSyncScheduler = TaskSyncScheduler(applicationContext),
            firebaseAuth = firebaseAuth,
            reminderRepositoryProvider = { reminderRepository }
        )
    }

    override val tasksViewModelFactory: TasksViewModelFactory by lazy {
        TasksViewModelFactory(taskRepository)
    }

    override val settingsViewModelFactory: SettingsViewModelFactory by lazy {
        SettingsViewModelFactory(authRepository, applicationContext)
    }

    override val reportsViewModelFactory: ReportsViewModelFactory by lazy {
        ReportsViewModelFactory(taskRepository)
    }

    override val scheduleRepository: ScheduleRepository by lazy {
        ScheduleRepository(
            scheduleDao = database.academicScheduleDao(),
            firebaseAuth = firebaseAuth,
            reminderRepositoryProvider = { reminderRepository }
        )
    }

    override val scheduleViewModelFactory: ScheduleViewModelFactory by lazy {
        ScheduleViewModelFactory(scheduleRepository)
    }

    override val studyRepository: StudyRepository by lazy {
        StudyRepository(
            studySessionDao = database.studySessionDao(),
            firebaseAuth = firebaseAuth,
            reminderRepositoryProvider = { reminderRepository }
        )
    }

    override val studyViewModelFactory: StudyViewModelFactory by lazy {
        StudyViewModelFactory(studyRepository)
    }

    override val reminderRepository: ReminderRepository by lazy {
        ReminderRepository(
            context = applicationContext,
            reminderDao = database.reminderDao(),
            taskDao = database.taskDao(),
            scheduleDao = database.academicScheduleDao(),
            studySessionDao = database.studySessionDao(),
            firebaseAuth = firebaseAuth
        )
    }

    override val reminderViewModelFactory: ReminderViewModelFactory by lazy {
        ReminderViewModelFactory(reminderRepository)
    }
}
