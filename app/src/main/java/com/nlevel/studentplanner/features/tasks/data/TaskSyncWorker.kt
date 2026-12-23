package com.nlevel.studentplanner.features.tasks.data

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.NLevelApplication
import kotlinx.coroutines.CancellationException

class TaskSyncScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun enqueue(userId: String) {
        val request = OneTimeWorkRequestBuilder<TaskSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setInputData(workDataOf(TaskSyncWorker.KEY_USER_ID to userId))
            .build()
        workManager.enqueueUniqueWork(
            "nlevel-task-sync-$userId",
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }
}

class TaskSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val userId = inputData.getString(KEY_USER_ID) ?: return Result.failure()
        if (FirebaseAuth.getInstance().currentUser?.uid != userId) {
            return Result.success()
        }

        return try {
            val repository = (applicationContext as NLevelApplication)
                .container.taskRepository
            repository.synchronizePendingTasks(userId)
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            Log.e(TAG, "Task synchronization failed; WorkManager will retry.", exception)
            Result.retry()
        }
    }

    companion object {
        const val KEY_USER_ID = "task_sync_user_id"
        private const val TAG = "TaskSyncWorker"
    }
}
