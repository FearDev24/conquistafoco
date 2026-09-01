package com.conquistafoco.app.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.conquistafoco.app.core.data.PreferencesRepository
import com.conquistafoco.app.core.database.FocusSessionDao
import com.conquistafoco.app.core.usage.UsageStatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val focusTodaySeconds: Long = 0,
    val monitoredUsageTodayMillis: Long = 0,
    val recoveredTime: RecoveredTimeEstimate? = null,
    val hasUsageAccess: Boolean = true,
    val loading: Boolean = true,
    val premium: Boolean = false,
    val previousDailyUsageMillis: List<Long> = emptyList(),
)

class StatisticsViewModel(
    private val focusDao: FocusSessionDao,
    private val preferences: PreferencesRepository,
    private val usage: UsageStatsRepository,
    private val hasUsageAccess: () -> Boolean,
) : ViewModel() {
    private val _state = MutableStateFlow(StatisticsUiState())
    val state: StateFlow<StatisticsUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            launch {
                preferences.premiumLifetime.collect { premium ->
                    _state.update { it.copy(premium = premium) }
                }
            }
            val dayStart = usage.startOfTodayMillis()
            launch {
                focusDao.completedSecondsSince(dayStart).collect { seconds ->
                    _state.update { it.copy(focusTodaySeconds = seconds) }
                }
            }
            val packages = preferences.monitoredApps.first().filter { it.enabled }.map { it.packageName }.toSet()
            if (!hasUsageAccess()) {
                _state.update { it.copy(hasUsageAccess = false, loading = false) }
                return@launch
            }
            try {
                val today = usage.todayByPackage().filterKeys { it in packages }.values.sumOf { it.foregroundDurationMillis }
                val dailyHistory = (1L..7L).map { daysAgo ->
                    val end = dayStart - (daysAgo - 1L) * DAY_MILLIS
                    val start = end - DAY_MILLIS
                    usage.betweenByPackage(start, end).filterKeys { it in packages }.values.sumOf { it.foregroundDurationMillis }
                }
                _state.update {
                    it.copy(
                        monitoredUsageTodayMillis = today,
                        recoveredTime = RecoveredTimeCalculator.estimate(today, dailyHistory),
                        hasUsageAccess = true,
                        loading = false,
                        previousDailyUsageMillis = dailyHistory,
                    )
                }
            } catch (_: SecurityException) {
                _state.update { it.copy(hasUsageAccess = false, loading = false) }
            }
        }
    }

    companion object {
        private const val DAY_MILLIS = 86_400_000L
        fun factory(
            dao: FocusSessionDao,
            preferences: PreferencesRepository,
            usage: UsageStatsRepository,
            hasUsageAccess: () -> Boolean,
        ) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    StatisticsViewModel(dao, preferences, usage, hasUsageAccess) as T
            }
    }
}
