package com.conquistafoco.app.feature.monitoredapps

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.ContextCompat
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.core.notifications.UsageAlertScheduler
import com.conquistafoco.app.core.usage.DailyLimitState
import com.conquistafoco.app.core.usage.formatUsageDuration

@Composable
fun MonitoredAppsRoute(container: AppContainer, onBack: () -> Unit) {
    val viewModel: MonitoredAppsViewModel = viewModel(
        factory = MonitoredAppsViewModel.factory(
            container.preferencesRepository,
            container.usageStatsRepository,
            container.installedAppsRepository::hasUsageAccess,
        ),
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notificationsGranted by remember { mutableStateOf(hasNotificationPermission(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsGranted = granted
        if (granted) UsageAlertScheduler.runNow(context)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
                notificationsGranted = hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    MonitoredAppsScreen(
        state = state,
        notificationsGranted = notificationsGranted,
        onRequestNotifications = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onCheckNow = { UsageAlertScheduler.runNow(context) },
        onBack = onBack,
        onEnabledChange = viewModel::setEnabled,
        onLimitChange = viewModel::setDailyLimit,
    )
}

private fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonitoredAppsScreen(
    state: MonitoredAppsUiState,
    notificationsGranted: Boolean,
    onRequestNotifications: () -> Unit,
    onCheckNow: () -> Unit,
    onBack: () -> Unit,
    onEnabledChange: (String, Boolean) -> Unit,
    onLimitChange: (String, String) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Apps monitorados") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Uso monitorado hoje", style = MaterialTheme.typography.labelLarge)
                        Text(formatUsageDuration(state.totalMonitoredMillis), style = MaterialTheme.typography.headlineLarge)
                        if (!state.usageAccessGranted) {
                            Text("Conceda o acesso de uso para exibir os tempos reais.", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Alertas progressivos", style = MaterialTheme.typography.titleMedium)
                        Text("Intervalos globais: ${state.alertThresholdsMinutes.joinToString(", ")} min")
                        Text("Os alertas apenas lembram; nenhum aplicativo é bloqueado.")
                        if (!notificationsGranted) {
                            androidx.compose.material3.Button(onClick = onRequestNotifications) {
                                Text("Permitir notificações")
                            }
                        } else {
                            Text("Notificações permitidas", color = MaterialTheme.colorScheme.primary)
                            androidx.compose.material3.OutlinedButton(onClick = onCheckNow) {
                                Text("Verificar agora")
                            }
                        }
                    }
                }
            }
            if (state.apps.isEmpty() && !state.loading) {
                item { Text("Nenhum aplicativo foi selecionado. Refaça o onboarding ou aguarde a tela de configurações da próxima etapa.") }
            }
            items(state.apps, key = MonitoredAppUsageUi::packageName) { app ->
                AppUsageCard(app, onEnabledChange, onLimitChange)
            }
        }
    }
}

@Composable
private fun AppUsageCard(
    app: MonitoredAppUsageUi,
    onEnabledChange: (String, Boolean) -> Unit,
    onLimitChange: (String, String) -> Unit,
) {
    val limitDrafts = remember { mutableStateMapOf<String, String>() }
    val limitText = limitDrafts[app.packageName] ?: app.dailyLimitMinutes?.toString().orEmpty()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(app.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(formatUsageDuration(app.usedMillis), style = MaterialTheme.typography.headlineSmall)
                    LimitLabel(app.limitState)
                }
                Switch(checked = app.enabled, onCheckedChange = { onEnabledChange(app.packageName, it) })
            }
            OutlinedTextField(
                value = limitText,
                onValueChange = { value ->
                    if (value.all(Char::isDigit)) {
                        limitDrafts[app.packageName] = value
                        onLimitChange(app.packageName, value)
                    }
                },
                label = { Text("Limite diário opcional (min)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = app.enabled,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LimitLabel(state: DailyLimitState) {
    val (text, color) = when (state) {
        DailyLimitState.NO_LIMIT -> "Sem limite diário" to MaterialTheme.colorScheme.onSurfaceVariant
        DailyLimitState.BELOW -> "Abaixo do limite" to MaterialTheme.colorScheme.primary
        DailyLimitState.NEAR -> "Próximo do limite" to Color(0xFF8A6200)
        DailyLimitState.REACHED -> "Limite atingido" to MaterialTheme.colorScheme.error
        DailyLimitState.ABOVE -> "Acima do limite" to MaterialTheme.colorScheme.error
    }
    Text(text, color = color, style = MaterialTheme.typography.bodySmall)
}
