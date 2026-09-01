package com.conquistafoco.app.feature.premium

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.conquistafoco.app.core.billing.BillingUiState
import com.conquistafoco.app.core.data.AppContainer

@Composable
fun PremiumRoute(container: AppContainer, onBack: () -> Unit) {
    val state by container.billingManager.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current.findActivity()
    PremiumScreen(
        state = state,
        onBack = onBack,
        onBuy = { activity?.let(container.billingManager::launchPurchase) },
        onRestore = container.billingManager::refresh,
    )
}

@Composable
private fun PremiumScreen(
    state: BillingUiState,
    onBack: () -> Unit,
    onBuy: () -> Unit,
    onRestore: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        TextButton(onClick = onBack) { Text("Voltar") }
        Text("Conquista Foco Premium", style = MaterialTheme.typography.headlineMedium)
        Text("Uma compra. Seu para sempre.", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sem anúncios")
                Text("Histórico e estatísticas ampliados")
                Text("Mais variações cosméticas")
                Text("Foco, monitoramento e brain dump continuam gratuitos.", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (state.premium) {
            Text("Premium ativo neste Google Play.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        } else {
            Button(onClick = onBuy, enabled = state.productAvailable && !state.connecting, modifier = Modifier.fillMaxWidth()) {
                Text(state.formattedPrice?.let { "Comprar por $it" } ?: if (state.connecting) "Consultando Google Play…" else "Indisponível")
            }
            OutlinedButton(onClick = onRestore, enabled = !state.connecting, modifier = Modifier.fillMaxWidth()) {
                Text("Restaurar compra")
            }
        }
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("O preço e a cobrança são processados pelo Google Play.", style = MaterialTheme.typography.bodySmall)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
