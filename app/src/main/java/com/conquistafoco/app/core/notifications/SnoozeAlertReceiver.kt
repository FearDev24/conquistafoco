package com.conquistafoco.app.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.conquistafoco.app.ConquistaFocoApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SnoozeAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.getStringExtra(UsageAlertNotifier.EXTRA_PACKAGE) ?: return
        val sessionStart = intent.getLongExtra(UsageAlertNotifier.EXTRA_SESSION_START, 0L)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as ConquistaFocoApplication
                val current = app.container.preferencesRepository.getUsageAlertRuntime()
                if (current.packageName == packageName && current.sessionStartedAtMillis == sessionStart) {
                    app.container.preferencesRepository.setUsageAlertRuntime(
                        current.copy(snoozedUntilMillis = System.currentTimeMillis() + FIVE_MINUTES_MILLIS),
                    )
                    UsageAlertScheduler.runNow(context, delayMinutes = 5)
                }
                NotificationManagerCompat.from(context).cancel(packageName.hashCode())
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object { private const val FIVE_MINUTES_MILLIS = 5 * 60 * 1000L }
}

