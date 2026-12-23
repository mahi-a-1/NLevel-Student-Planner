package com.nlevel.studentplanner.features.reminders.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nlevel.studentplanner.MainActivity
import com.nlevel.studentplanner.R
import com.nlevel.studentplanner.NLevelApplication

class ReminderNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE)
            ?: return Result.failure()
        val message = inputData.getString(KEY_MESSAGE).orEmpty()
        val reminderId = inputData.getString(KEY_REMINDER_ID)
            ?: return Result.failure()
        val userId = inputData.getString(KEY_USER_ID)
            ?: return Result.failure()
        val expectedTriggerAt = inputData.getLong(KEY_TRIGGER_AT, -1L)
        val reminder = (applicationContext as NLevelApplication).container.database
            .reminderDao()
            .getReminder(reminderId, userId)
            ?: return Result.success()

        if (
            !reminder.isEnabled ||
            reminder.triggerAtMillis != expectedTriggerAt ||
            reminder.title != title ||
            reminder.message != message
        ) {
            return Result.success()
        }
        if (reminder.triggerAtMillis > System.currentTimeMillis()) {
            return Result.retry()
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.failure()
        }
        val notificationManager = NotificationManagerCompat.from(applicationContext)
        if (!notificationManager.areNotificationsEnabled()) {
            return Result.failure()
        }

        createNotificationChannel()
        val contentIntent = PendingIntent.getActivity(
            applicationContext,
            reminderId.hashCode(),
            Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(
            applicationContext,
            REMINDER_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        return try {
            notificationManager.notify(reminderId.hashCode(), notification)
            Result.success()
        } catch (_: SecurityException) {
            Result.failure()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Study planner reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val KEY_REMINDER_ID = "reminder_id"
        const val KEY_USER_ID = "user_id"
        const val KEY_TRIGGER_AT = "trigger_at"
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
        const val REMINDER_CHANNEL_ID = "nlevel_reminders"
    }
}
