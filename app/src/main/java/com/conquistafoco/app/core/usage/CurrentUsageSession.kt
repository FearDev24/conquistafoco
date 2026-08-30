package com.conquistafoco.app.core.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

data class CurrentUsageSession(
    val packageName: String,
    val startedAtMillis: Long,
    val durationMillis: Long,
)

class CurrentUsageSessionRepository(
    context: Context,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    private val manager = context.getSystemService(UsageStatsManager::class.java)

    fun currentSession(): CurrentUsageSession? {
        val now = nowMillis()
        val events = manager.queryEvents(now - LOOKBACK_MILLIS, now)
        val event = UsageEvents.Event()
        var currentPackage: String? = null
        var startedAt = 0L
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED,
                -> if (event.packageName != currentPackage) {
                    currentPackage = event.packageName
                    startedAt = event.timeStamp
                }
                UsageEvents.Event.ACTIVITY_PAUSED,
                -> if (event.packageName == currentPackage) {
                    currentPackage = null
                    startedAt = 0L
                }
            }
        }
        val packageName = currentPackage ?: return null
        return CurrentUsageSession(packageName, startedAt, (now - startedAt).coerceAtLeast(0L))
    }

    companion object { private const val LOOKBACK_MILLIS = 24 * 60 * 60 * 1000L }
}
