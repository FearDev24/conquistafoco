package com.conquistafoco.app.core.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("conquista_foco_preferences")

data class MonitoredAppPreference(
    val packageName: String,
    val displayName: String,
    val enabled: Boolean = true,
    val dailyLimitMinutes: Int? = null,
)

data class UsageAlertRuntimeState(
    val packageName: String = "",
    val sessionStartedAtMillis: Long = 0L,
    val triggeredThresholdsMinutes: Set<Int> = emptySet(),
    val snoozedUntilMillis: Long = 0L,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val onboardingComplete = booleanPreferencesKey("onboarding_complete")
        val monitoredApps = stringPreferencesKey("monitored_apps")
        val alertThresholds = stringPreferencesKey("alert_thresholds")
        val usageAlertRuntime = stringPreferencesKey("usage_alert_runtime")
        val premiumLifetime = booleanPreferencesKey("premium_lifetime")
    }

    val onboardingComplete: Flow<Boolean> = context.dataStore.data.map { it[Keys.onboardingComplete] ?: false }
    val monitoredApps: Flow<List<MonitoredAppPreference>> = context.dataStore.data.map { preferences ->
        decodeApps(preferences[Keys.monitoredApps].orEmpty())
    }
    val alertThresholds: Flow<List<Int>> = context.dataStore.data.map { preferences ->
        preferences[Keys.alertThresholds]
            ?.split(',')
            ?.mapNotNull(String::toIntOrNull)
            ?.filter { it > 0 }
            ?.distinct()
            ?.sorted()
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_THRESHOLDS
    }
    val premiumLifetime: Flow<Boolean> = context.dataStore.data.map { it[Keys.premiumLifetime] ?: false }

    suspend fun setPremiumLifetime(value: Boolean) {
        context.dataStore.edit { it[Keys.premiumLifetime] = value }
    }

    suspend fun setOnboardingComplete(value: Boolean) {
        context.dataStore.edit { it[Keys.onboardingComplete] = value }
    }

    suspend fun setMonitoredApps(apps: List<MonitoredAppPreference>) {
        context.dataStore.edit { it[Keys.monitoredApps] = encodeApps(apps) }
    }

    suspend fun updateMonitoredApp(packageName: String, transform: (MonitoredAppPreference) -> MonitoredAppPreference) {
        context.dataStore.edit { preferences ->
            val apps = decodeApps(preferences[Keys.monitoredApps].orEmpty())
            preferences[Keys.monitoredApps] = encodeApps(apps.map { if (it.packageName == packageName) transform(it) else it })
        }
    }

    suspend fun setAlertThresholds(values: List<Int>) {
        val normalized = values.filter { it > 0 }.distinct().sorted()
        require(normalized.isNotEmpty())
        context.dataStore.edit { it[Keys.alertThresholds] = normalized.joinToString(",") }
    }

    suspend fun getUsageAlertRuntime(): UsageAlertRuntimeState =
        decodeAlertRuntime(context.dataStore.data.first()[Keys.usageAlertRuntime].orEmpty())

    suspend fun setUsageAlertRuntime(state: UsageAlertRuntimeState) {
        context.dataStore.edit { it[Keys.usageAlertRuntime] = encodeAlertRuntime(state) }
    }

    private fun encodeApps(apps: List<MonitoredAppPreference>): String = apps.joinToString("\n") {
        listOf(it.packageName, it.displayName.replace('|', ' '), it.enabled, it.dailyLimitMinutes ?: "").joinToString("|")
    }

    private fun decodeApps(value: String): List<MonitoredAppPreference> = value.lineSequence().mapNotNull { line ->
        val fields = line.split('|')
        if (fields.size < 4) null else MonitoredAppPreference(
            packageName = fields[0],
            displayName = fields[1],
            enabled = fields[2].toBooleanStrictOrNull() ?: true,
            dailyLimitMinutes = fields[3].toIntOrNull(),
        )
    }.toList()

    private fun encodeAlertRuntime(state: UsageAlertRuntimeState): String = listOf(
        state.packageName,
        state.sessionStartedAtMillis,
        state.triggeredThresholdsMinutes.sorted().joinToString(","),
        state.snoozedUntilMillis,
    ).joinToString("|")

    private fun decodeAlertRuntime(value: String): UsageAlertRuntimeState {
        val fields = value.split('|')
        if (fields.size != 4) return UsageAlertRuntimeState()
        return UsageAlertRuntimeState(
            packageName = fields[0],
            sessionStartedAtMillis = fields[1].toLongOrNull() ?: 0L,
            triggeredThresholdsMinutes = fields[2].split(',').mapNotNull(String::toIntOrNull).toSet(),
            snoozedUntilMillis = fields[3].toLongOrNull() ?: 0L,
        )
    }

    companion object { val DEFAULT_THRESHOLDS = listOf(10, 20, 30, 45, 60) }
}
