package com.conquistafoco.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.conquistafoco.app.core.data.MonitoredAppPreference
import com.conquistafoco.app.core.data.PreferencesRepository
import com.conquistafoco.app.core.usage.InstalledApp
import com.conquistafoco.app.core.usage.InstalledAppsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class OnboardingUiState(
    val page: Int = 0,
    val usageAccessGranted: Boolean = false,
    val apps: List<InstalledApp> = emptyList(),
    val selectedPackages: Set<String> = emptySet(),
    val query: String = "",
    val thresholdsText: String = PreferencesRepository.DEFAULT_THRESHOLDS.joinToString(", "),
    val thresholdsError: Boolean = false,
    val saving: Boolean = false,
)

class OnboardingViewModel(
    private val preferences: PreferencesRepository,
    private val installedApps: InstalledAppsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    init {
        refreshUsageAccess()
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) { installedApps.launcherApps() }
            _state.update { it.copy(apps = apps) }
        }
    }

    fun next() = _state.update { it.copy(page = (it.page + 1).coerceAtMost(LAST_PAGE)) }
    fun back() = _state.update { it.copy(page = (it.page - 1).coerceAtLeast(0)) }
    fun refreshUsageAccess() = _state.update { it.copy(usageAccessGranted = installedApps.hasUsageAccess()) }
    fun setQuery(value: String) = _state.update { it.copy(query = value) }
    fun setThresholdsText(value: String) = _state.update { it.copy(thresholdsText = value, thresholdsError = false) }

    fun toggleApp(packageName: String) = _state.update { current ->
        val selected = current.selectedPackages.toMutableSet().apply {
            if (!add(packageName)) remove(packageName)
        }
        current.copy(selectedPackages = selected)
    }

    fun finish(onFinished: () -> Unit) {
        val current = state.value
        val thresholds = parseThresholds(current.thresholdsText)
        if (thresholds == null) {
            _state.update { it.copy(thresholdsError = true) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            preferences.setAlertThresholds(thresholds)
            preferences.setMonitoredApps(
                current.apps.filter { it.packageName in current.selectedPackages }.map {
                    MonitoredAppPreference(it.packageName, it.displayName)
                },
            )
            preferences.setOnboardingComplete(true)
            onFinished()
        }
    }

    companion object {
        const val LAST_PAGE = 4
        fun factory(preferences: PreferencesRepository, installedApps: InstalledAppsRepository) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    OnboardingViewModel(preferences, installedApps) as T
            }
    }
}

internal fun parseThresholds(value: String): List<Int>? {
    val pieces = value.split(',', ';').map(String::trim).filter(String::isNotEmpty)
    val parsed = pieces.map { it.toIntOrNull() ?: return null }
    if (parsed.isEmpty() || parsed.any { it <= 0 }) return null
    return parsed.distinct().sorted()
}
