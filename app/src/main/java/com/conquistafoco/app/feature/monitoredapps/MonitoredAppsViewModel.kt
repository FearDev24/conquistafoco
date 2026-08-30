package com.conquistafoco.app.feature.monitoredapps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.conquistafoco.app.core.data.MonitoredAppPreference
import com.conquistafoco.app.core.data.PreferencesRepository
import com.conquistafoco.app.core.usage.DailyLimitState
import com.conquistafoco.app.core.usage.UsageStatsRepository
import com.conquistafoco.app.core.usage.dailyLimitState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MonitoredAppUsageUi(
    val packageName: String,
    val displayName: String,
    val enabled: Boolean,
    val usedMillis: Long,
    val dailyLimitMinutes: Int?,
    val limitState: DailyLimitState,
)

data class MonitoredAppsUiState(
    val apps: List<MonitoredAppUsageUi> = emptyList(),
    val totalMonitoredMillis: Long = 0L,
    val usageAccessGranted: Boolean = false,
    val loading: Boolean = true,
    val alertThresholdsMinutes: List<Int> = emptyList(),
)

class MonitoredAppsViewModel(
    private val preferences: PreferencesRepository,
    private val usageStats: UsageStatsRepository,
    private val hasUsageAccess: () -> Boolean,
) : ViewModel() {
    private val _state = MutableStateFlow(MonitoredAppsUiState())
    val state: StateFlow<MonitoredAppsUiState> = _state.asStateFlow()
    private var preferencesSnapshot: List<MonitoredAppPreference> = emptyList()
    private var thresholdsSnapshot: List<Int> = emptyList()

    init {
        viewModelScope.launch {
            combine(preferences.monitoredApps, preferences.alertThresholds) { apps, thresholds -> apps to thresholds }
                .collectLatest { (apps, thresholds) ->
                    preferencesSnapshot = apps
                    thresholdsSnapshot = thresholds
                    refresh()
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            val granted = hasUsageAccess()
            val usage = if (granted) withContext(Dispatchers.IO) { usageStats.todayByPackage() } else emptyMap()
            val rows = preferencesSnapshot.map { app ->
                val usedMillis = usage[app.packageName]?.foregroundDurationMillis ?: 0L
                MonitoredAppUsageUi(
                    packageName = app.packageName,
                    displayName = app.displayName,
                    enabled = app.enabled,
                    usedMillis = usedMillis,
                    dailyLimitMinutes = app.dailyLimitMinutes,
                    limitState = dailyLimitState(usedMillis, app.dailyLimitMinutes),
                )
            }.sortedBy { it.displayName.lowercase() }
            _state.value = MonitoredAppsUiState(
                apps = rows,
                totalMonitoredMillis = rows.filter { it.enabled }.sumOf { it.usedMillis },
                usageAccessGranted = granted,
                loading = false,
                alertThresholdsMinutes = thresholdsSnapshot,
            )
        }
    }

    fun setEnabled(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateMonitoredApp(packageName) { it.copy(enabled = enabled) }
        }
    }

    fun setDailyLimit(packageName: String, text: String) {
        val limit = text.trim().takeIf(String::isNotEmpty)?.toIntOrNull()
        if (text.isNotBlank() && (limit == null || limit <= 0)) return
        viewModelScope.launch {
            preferences.updateMonitoredApp(packageName) { it.copy(dailyLimitMinutes = limit) }
        }
    }

    companion object {
        fun factory(
            preferences: PreferencesRepository,
            usageStats: UsageStatsRepository,
            hasUsageAccess: () -> Boolean,
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MonitoredAppsViewModel(preferences, usageStats, hasUsageAccess) as T
        }
    }
}
