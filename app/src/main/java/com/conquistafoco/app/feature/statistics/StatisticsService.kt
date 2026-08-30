package com.conquistafoco.app.feature.statistics

data class RecoveredTimeEstimate(
    val millis: Long,
    val baselineAverageMillis: Long,
    val comparedDays: Int,
)

object RecoveredTimeCalculator {
    const val MINIMUM_BASELINE_DAYS = 3

    fun estimate(todayMillis: Long, previousDailyMillis: List<Long>): RecoveredTimeEstimate? {
        val usableDays = previousDailyMillis.filter { it > 0L }
        if (usableDays.size < MINIMUM_BASELINE_DAYS) return null
        val average = usableDays.average().toLong()
        val recovered = (average - todayMillis.coerceAtLeast(0L)).coerceAtLeast(0L)
        return RecoveredTimeEstimate(recovered, average, usableDays.size)
    }
}
