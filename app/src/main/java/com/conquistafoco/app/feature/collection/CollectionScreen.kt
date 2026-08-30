package com.conquistafoco.app.feature.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.core.ads.AdaptiveBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionRoute(container: AppContainer, onBack: () -> Unit) {
    val unlocks by container.progressionService.observeUnlocks().collectAsStateWithLifecycle(emptyList())
    val equipped by container.progressionService.observeEquipped().collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Coleção") }, navigationIcon = { TextButton(onClick = onBack) { Text("Voltar") } }) },
        bottomBar = { AdaptiveBanner(container.adController) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Itens conquistados")
            if (unlocks.isEmpty()) Text("Conclua sessões de foco para cultivar seu jardim.")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(unlocks, key = { it.itemId }) { unlock ->
                    val definition = V1_UNLOCKS.first { it.itemId == unlock.itemId }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(definition.name)
                            Text("Marco: ${definition.thresholdSeconds / 60} min de foco")
                            Button(onClick = { scope.launch { container.progressionService.equip("GROUND_CENTER_FRONT", definition.itemId) } }) { Text("Equipar no jardim") }
                            if (equipped.any { it.itemId == definition.itemId }) TextButton(onClick = { scope.launch { container.progressionService.remove("GROUND_CENTER_FRONT") } }) { Text("Remover") }
                        }
                    }
                }
            }
        }
    }
}
