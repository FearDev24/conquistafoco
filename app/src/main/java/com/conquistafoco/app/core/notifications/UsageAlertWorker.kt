package com.conquistafoco.app.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.conquistafoco.app.ConquistaFocoApplication
import com.conquistafoco.app.MainActivity
import com.conquistafoco.app.R
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class UsageAlertWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as ConquistaFocoApplication
        val container = app.container
        if (!container.installedAppsRepository.hasUsageAccess()) return Result.success()

        val session = container.currentUsageSessionRepository.currentSession() ?: return Result.success()
        val monitored = container.preferencesRepository.monitoredApps.first()
            .firstOrNull { it.packageName == session.packageName && it.enabled }
            ?: return Result.success()
        val thresholds = container.preferencesRepository.alertThresholds.first()
        val previous = container.preferencesRepository.getUsageAlertRuntime()
        val evaluation = evaluateUsageAlert(session, previous, thresholds, System.currentTimeMillis())
        container.preferencesRepository.setUsageAlertRuntime(evaluation.state)
        evaluation.decision?.let { decision ->
            UsageAlertNotifier.show(
                context = applicationContext,
                appName = monitored.displayName,
                packageName = session.packageName,
                sessionStartedAt = session.startedAtMillis,
                elapsedMinutes = (decision.sessionDurationMillis / 60_000L).toInt(),
            )
        }
        return Result.success()
    }
}

object UsageAlertScheduler {
    private const val PERIODIC_WORK = "usage-alert-periodic"
    private const val IMMEDIATE_WORK = "usage-alert-immediate"

    fun schedulePeriodic(context: Context) {
        val request = PeriodicWorkRequestBuilder<UsageAlertWorker>(15, TimeUnit.MINUTES, 5, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun runNow(context: Context, delayMinutes: Long = 0) {
        val request = OneTimeWorkRequestBuilder<UsageAlertWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}

object UsageAlertNotifier {
    const val CHANNEL_ID = "usage_alerts"
    const val EXTRA_PACKAGE = "package_name"
    const val EXTRA_SESSION_START = "session_start"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Lembretes de uso",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Lembretes calmos para voltar ao foco" }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun show(
        context: Context,
        appName: String,
        packageName: String,
        sessionStartedAt: Long,
        elapsedMinutes: Int,
    ) {
        createChannel(context)
        val openApp = PendingIntent.getActivity(
            context,
            packageName.hashCode(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snooze = PendingIntent.getBroadcast(
            context,
            packageName.hashCode(),
            Intent(context, SnoozeAlertReceiver::class.java)
                .putExtra(EXTRA_PACKAGE, packageName)
                .putExtra(EXTRA_SESSION_START, sessionStartedAt),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Um lembrete tranquilo")
            .setContentText("Você está há ${elapsedMinutes} min no $appName. Quer voltar ao foco?")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .addAction(0, "Voltar ao foco", openApp)
            .addAction(0, "+5 min", snooze)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(packageName.hashCode(), notification)
        } catch (_: SecurityException) {
            // A UI solicita POST_NOTIFICATIONS; sem autorização o worker continua sem falhar.
        }
    }
}

