package com.cynora.luna.work

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cynora.luna.MainActivity
import com.cynora.luna.R
import com.cynora.luna.core.database.datastore.UserPreferencesDataStore
import com.cynora.luna.core.utils.PermissionManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.util.Calendar

/**
 * Gentle evening reminder (19:30). Only fires when notifications are enabled and
 * the user hasn't done today's reading yet, so it never nags active readers.
 */
@HiltWorker
class EveningFortuneWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val dataStore: UserPreferencesDataStore
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            if (!PermissionManager.hasNotificationPermission(context)) {
                Timber.d("Evening notification skipped: POST_NOTIFICATIONS not granted")
                return Result.success()
            }
            if (!dataStore.areNotificationsEnabled().first()) {
                Timber.d("Evening notification disabled by user preference")
                return Result.success()
            }
            if (dataStore.hasReadToday()) {
                Timber.d("Evening notification skipped: user already read today")
                return Result.success()
            }

            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val options = listOf(
                context.getString(R.string.ui_app_evening_1_title) to
                    context.getString(R.string.ui_app_evening_1_body),
                context.getString(R.string.ui_app_evening_2_title) to
                    context.getString(R.string.ui_app_evening_2_body),
                context.getString(R.string.ui_app_evening_3_title) to
                    context.getString(R.string.ui_app_evening_3_body)
            )
            val (title, message) = options[dayOfYear % options.size]
            sendNotification(title, message)
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "EveningFortuneWorker failed")
            Result.retry()
        }
    }

    private fun sendNotification(title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(MainActivity.EXTRA_ROUTE, "daily_card")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, DailyFortuneWorker.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val WORK_NAME = "luna_evening_fortune_work"
        const val NOTIFICATION_ID = 1002
    }
}
