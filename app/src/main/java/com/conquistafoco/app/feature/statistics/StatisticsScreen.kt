package com.conquistafoco.app.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.core.usage.formatUsageDuration
import com.conquistafoco.app.core.ads.AdaptiveBanner

@Composable
fun StatisticsRoute(container: AppContainer, onBack: () -> Unit) {
    val viewModel: StatisticsViewModel = viewModel(factory = StatisticsViewModel.factory(
        container.database.focusSessionDao(),
        container.preferencesRepository,
        container.usageStatsRepository,
        container.installedAppsRepository::hasUsageAccess,
    ))
    val state by viewModel.state.collectAsStateWithLifecycle()
    StatisticsScreen(state, onBack) { AdaptiveBanner(container.adController) }
}

@Composable
private fun StatisticsScreen(state: StatisticsUiState, onBack: () -> Unit, banner: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") }
            Column(Modifier.padding(start = 8.dp)) {
                Text("Seu progresso", style = MaterialTheme.typography.headlineMedium)
                Text("Um retrato simples do dia", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        MetricCard("Foco concluído hoje", formatMinutes(state.focusTodaySeconds * 1_000L))
        MetricCard(
            "Uso em apps monitorados hoje",
            if (state.hasUsageAccess) formatUsageDuration(state.monitoredUsageTodayMillis) else "Acesso de uso necessário",
        )
        val estimate = state.recoveredTime
        if (estimate != null) {
            MetricCard("Tempo recuperado estimado", formatMinutes(estimate.millis))
            Text(
                "Estimativa comparada à média de ${estimate.comparedDays} dias recentes com uso. Média: ${formatMinutes(estimate.baselineAverageMillis)}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (!state.loading && state.hasUsageAccess) {
            Text(
                "O tempo recuperado aparecerá após pelo menos 3 dias recentes com uso monitorado.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Histórico ampliado", style = MaterialTheme.typography.titleMedium)
                if (state.premium) {
                    state.previousDailyUsageMillis.forEachIndexed { index, millis ->
                        Text("Há ${index + 1} dia${if (index == 0) "" else "s"}: ${formatMinutes(millis)}")
                    }
                } else {
                    Text("Disponível no Premium.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        banner()
    }
}

@Composable
private fun MetricCard(title: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

internal fun formatMinutes(millis: Long): String = formatUsageDuration(millis)
