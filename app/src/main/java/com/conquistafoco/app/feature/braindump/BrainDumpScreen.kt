package com.conquistafoco.app.feature.braindump

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.core.database.BrainDumpItemEntity

@Composable
fun BrainDumpRoute(container: AppContainer, origin: BrainDumpOrigin, onBack: () -> Unit) {
    val viewModel: BrainDumpViewModel = viewModel(factory = BrainDumpViewModel.factory(container.brainDumpService, origin))
    val state by viewModel.state.collectAsStateWithLifecycle()
    BrainDumpScreen(
        state = state,
        onTextChange = viewModel::setText,
        onSave = { viewModel.save(onBack) },
        onBack = onBack,
        onResolve = viewModel::resolve,
        onArchive = viewModel::archive,
        onDelete = viewModel::requestDelete,
        onDismissDelete = viewModel::dismissDelete,
        onConfirmDelete = viewModel::confirmDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrainDumpScreen(
    state: BrainDumpUiState,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onResolve: (BrainDumpItemEntity) -> Unit,
    onArchive: (BrainDumpItemEntity) -> Unit,
    onDelete: (BrainDumpItemEntity) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Tirar da cabeça") }, navigationIcon = { TextButton(onClick = onBack) { Text("Voltar") } }) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Anote em poucos segundos. Você pode cuidar disso depois.")
            OutlinedTextField(
                value = state.text,
                onValueChange = onTextChange,
                label = { Text("O que está ocupando sua mente?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) { Text("Guardar e voltar") }
            Text("Para depois", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (state.items.isEmpty()) {
                Text("Nada guardado por enquanto.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { item -> BrainDumpItemCard(item, onResolve, onArchive, onDelete) }
                }
            }
        }
    }
    if (state.deleteCandidate != null) {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Excluir esta anotação?") },
            text = { Text("Esta ação remove a anotação deste aparelho.") },
            confirmButton = { TextButton(onClick = onConfirmDelete) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = onDismissDelete) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun BrainDumpItemCard(
    item: BrainDumpItemEntity,
    onResolve: (BrainDumpItemEntity) -> Unit,
    onArchive: (BrainDumpItemEntity) -> Unit,
    onDelete: (BrainDumpItemEntity) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.text)
            Text(statusLabel(item.status), style = MaterialTheme.typography.labelSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (item.status == BrainDumpStatus.INBOX.storedValue) {
                    TextButton(onClick = { onResolve(item) }) { Text("Resolver") }
                    TextButton(onClick = { onArchive(item) }) { Text("Arquivar") }
                }
                TextButton(onClick = { onDelete(item) }) { Text("Excluir") }
            }
        }
    }
}

internal fun statusLabel(status: String): String = when (status) {
    BrainDumpStatus.RESOLVED.storedValue -> "Resolvido"
    BrainDumpStatus.ARCHIVED.storedValue -> "Arquivado"
    else -> "Pendente"
}
