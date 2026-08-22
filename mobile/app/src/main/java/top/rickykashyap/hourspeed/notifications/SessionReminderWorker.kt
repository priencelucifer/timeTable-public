package top.rickykashyap.hourspeed.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.Instant
import java.util.concurrent.TimeUnit
import top.rickykashyap.hourspeed.MainActivity
import top.rickykashyap.hourspeed.R
import top.rickykashyap.hourspeed.data.ApiClient
import top.rickykashyap.hourspeed.data.ApiException
import top.rickykashyap.hourspeed.data.SecureTokenStore
import top.rickykashyap.hourspeed.data.TimeEntry

class SessionReminderScheduler(private val context: Context) {
    fun sync(timer: TimeEntry?) {
        if (timer?.status == "running") schedule() else cancel()
    }

    fun schedule() {
        val request = PeriodicWorkRequestBuilder<SessionReminderWorker>(30, TimeUnit.MINUTES)
            .setInitialDelay(30, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build(),
            )
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    companion object {
        const val WORK_NAME = "running-session-reminder"
    }
}
class SessionReminderWorker(
    appContext: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(appContext, parameters) {
    override suspend fun doWork(): Result {
        val token = SecureTokenStore(applicationContext).load()
        if (token == null) {
            SessionReminderScheduler(applicationContext).cancel()
            return Result.success()
        }
        return try {
            val dashboard = ApiClient(tokenProvider = { token }, onUnauthorized = {}).dashboard()
            val timer = dashboard.timer
            if (timer?.status != "running") {
                SessionReminderScheduler(applicationContext).cancel()
                Result.success()
            } else {
                showReminder(timer)
                Result.success()
            }
        } catch (error: ApiException) {
            if (error.status == 401) {
                SessionReminderScheduler(applicationContext).cancel()
                Result.success()
            } else if (error.status >= 500) {
                Result.retry()
            } else {
                Result.success()
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun showReminder(timer: TimeEntry) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        ) return

        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Running session reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Reminds you when an HourSpeed timer is still running"
            },
        )
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val activityName = timer.activity?.name ?: "Your session"
        val notification = android.app.Notification.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("$activityName is still running")
            .setContentText("Started ${formatElapsed(timer)} ago. Tap to pause or finish it.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun formatElapsed(timer: TimeEntry): String {
        val runningSeconds = timer.runningSince
            ?.let { runCatching { Instant.parse(it) }.getOrNull() }
            ?.let { (Instant.now().epochSecond - it.epochSecond).coerceAtLeast(0) }
            ?: 0
        val totalMinutes = ((timer.durationSeconds + runningSeconds) / 60).coerceAtLeast(1)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
    }

    private companion object {
        const val CHANNEL_ID = "running_session_reminders"
        const val NOTIFICATION_ID = 4101
    }
}
