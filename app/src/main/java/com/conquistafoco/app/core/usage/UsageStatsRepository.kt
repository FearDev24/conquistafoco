package com.conquistafoco.app.core.usage

import android.app.usage.UsageStatsManager
import android.content.Context
import java.time.Instant
import java.time.ZoneId

data class AppUsageToday(
    val packageName: String,
    val foregroundDurationMillis: Long,
    val lastTimeUsedMillis: Long,
)

class UsageStatsRepository(
    context: Context,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
) {
    private val manager = context.getSystemService(UsageStatsManager::class.java)

    fun todayByPackage(): Map<String, AppUsageToday> {
        val end = nowMillis()
        val start = Instant.ofEpochMilli(end).atZone(zoneId).toLocalDate().atStartOfDay(zoneId).toInstant().toEpochMilli()
        return betweenByPackage(start, end)
    }

    fun betweenByPackage(startMillis: Long, endMillis: Long): Map<String, AppUsageToday> {
        if (endMillis <= startMillis) return emptyMap()
        return manager.queryAndAggregateUsageStats(startMillis, endMillis).mapValues { (packageName, usage) ->
            AppUsageToday(
                packageName = packageName,
                foregroundDurationMillis = usage.totalTimeInForeground.coerceAtLeast(0L),
                lastTimeUsedMillis = usage.lastTimeUsed,
            )
        }
    }

    fun startOfTodayMillis(): Long = Instant.ofEpochMilli(nowMillis())
        .atZone(zoneId).toLocalDate().atStartOfDay(zoneId).toInstant().toEpochMilli()
}

enum class DailyLimitState { NO_LIMIT, BELOW, NEAR, REACHED, ABOVE }

fun dailyLimitState(usedMillis: Long, dailyLimitMinutes: Int?): DailyLimitState {
    if (dailyLimitMinutes == null || dailyLimitMinutes <= 0) return DailyLimitState.NO_LIMIT
    val limitMillis = dailyLimitMinutes * 60_000L
    return when {
        usedMillis > limitMillis -> DailyLimitState.ABOVE
        usedMillis == limitMillis -> DailyLimitState.REACHED
        usedMillis >= limitMillis * 0.8 -> DailyLimitState.NEAR
        else -> DailyLimitState.BELOW
    }
}

fun formatUsageDuration(millis: Long): String {
    val totalMinutes = (millis / 60_000L).coerceAtLeast(0)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}min"
        hours > 0 -> "${hours}h"
        else -> "${minutes}min"
    }
}
