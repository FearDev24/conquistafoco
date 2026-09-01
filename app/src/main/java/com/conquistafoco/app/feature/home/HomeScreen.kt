package com.conquistafoco.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.feature.braindump.BrainDumpOrigin
import com.conquistafoco.app.core.assets.MascotState
import com.conquistafoco.app.feature.diorama.DioramaView
import com.conquistafoco.app.core.assets.AssetCatalog
import com.conquistafoco.app.BuildConfig

@Composable
fun HomeRoute(
    container: AppContainer,
    onOpenMonitoredApps: () -> Unit,
    onOpenBrainDump: (BrainDumpOrigin) -> Unit,
    onOpenCollection: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenAssetGallery: () -> Unit,
) {
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(container.focusSessionService, container.database.focusSessionDao(), container.progressionService),
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        assetCatalog = container.assetCatalog,
        onSelectPreset = viewModel::selectPreset,
        onCustomMinutes = viewModel::setCustomMinutes,
        onTaskLabel = viewModel::setTaskLabel,
        onStart = viewModel::startSession,
        onPause = viewModel::togglePause,
        onRequestCancel = viewModel::requestCancel,
        onDismissCancel = viewModel::dismissCancel,
        onConfirmCancel = viewModel::confirmCancel,
        onContinue = viewModel::continueAfterResult,
        onOpenMonitoredApps = onOpenMonitoredApps,
        onOpenBrainDump = onOpenBrainDump,
        onOpenCollection = onOpenCollection,
        onOpenStatistics = onOpenStatistics,
        onOpenPremium = onOpenPremium,
        onOpenAssetGallery = onOpenAssetGallery,
    )
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    assetCatalog: AssetCatalog,
    onSelectPreset: (Int) -> Unit,
    onCustomMinutes: (String) -> Unit,
    onTaskLabel: (String) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onRequestCancel: () -> Unit,
    onDismissCancel: () -> Unit,
    onConfirmCancel: () -> Unit,
    onContinue: () -> Unit,
    onOpenMonitoredApps: () -> Unit,
    onOpenBrainDump: (BrainDumpOrigin) -> Unit,
    onOpenCollection: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenAssetGallery: () -> Unit,
) {
    var controlsExpanded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.mode) {
        if (state.mode == HomeMode.COMPLETED || state.mode == HomeMode.CANCELLED) {
            controlsExpanded = true
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DioramaPanel(state, assetCatalog)
        Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            if (state.mode == HomeMode.ACTIVE && !controlsExpanded) {
                TextButton(
                    onClick = { controlsExpanded = true },
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                        .background(Color(0xDD23483D), RoundedCornerShape(24.dp)),
                ) { Text(formatClock(state.remainingSeconds), fontSize = 18.sp, color = Color.White) }
            }
        if (controlsExpanded) {
            Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 16.dp).background(Color(0xF5F4ECDD)).navigationBarsPadding()) {
            when (state.mode) {
                HomeMode.SETUP -> SetupPanel(state, onSelectPreset, onCustomMinutes, onTaskLabel, onStart, onOpenMonitoredApps, onOpenBrainDump, onOpenCollection, onOpenStatistics, onOpenPremium, onOpenAssetGallery)
                HomeMode.ACTIVE -> ActiveFocusPanel(state, onPause, onRequestCancel) { onOpenBrainDump(BrainDumpOrigin.FOCUS) }
                HomeMode.COMPLETED -> ResultPanel(
                    title = "Sessão concluída",
                    message = formatCompletedMinutes(state.session?.plannedDurationSeconds?.div(60) ?: 0),
                    onContinue = onContinue,
                )
                HomeMode.CANCELLED -> ResultPanel(
                    title = "Tudo bem por aqui",
                    message = "A sessão foi encerrada sem recompensa. Quando quiser, começamos de novo.",
                    onContinue = onContinue,
                )
            }
            }
        } else if (state.mode == HomeMode.SETUP) {
            TextButton(
                onClick = { controlsExpanded = true },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp)
                    .background(Color(0xDD23483D), RoundedCornerShape(28.dp)),
            ) {
                Text("Configurar foco", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        } else if (state.mode == HomeMode.ACTIVE) {
            TextButton(
                onClick = { controlsExpanded = true },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp)
                    .background(Color(0xDD23483D), RoundedCornerShape(28.dp)),
            ) {
                Text("Mostrar controles", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
        }
    }
    if (state.showCancelConfirmation) {
        AlertDialog(
            onDismissRequest = onDismissCancel,
            title = { Text("Encerrar esta sessão?") },
            text = { Text("O tempo desta sessão não será somado ao progresso cosmético.") },
            confirmButton = { TextButton(onClick = onConfirmCancel) { Text("Encerrar") } },
            dismissButton = { TextButton(onClick = onDismissCancel) { Text("Continuar focando") } },
        )
    }
}

@Composable
private fun DioramaPanel(state: HomeUiState, assetCatalog: AssetCatalog) {
    val mascotState = when (state.session?.mascotFocusMode) {
        "bed" -> MascotState.SLEEP_LOOP
        "pond" -> MascotState.SWIM_LOOP
        else -> MascotState.IDLE
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        DioramaView(mascotState = mascotState, focusMode = state.session?.mascotFocusMode, assetCatalog = assetCatalog, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun SetupPanel(
    state: HomeUiState,
    onSelectPreset: (Int) -> Unit,
    onCustomMinutes: (String) -> Unit,
    onTaskLabel: (String) -> Unit,
    onStart: () -> Unit,
    onOpenMonitoredApps: () -> Unit,
    onOpenBrainDump: (BrainDumpOrigin) -> Unit,
    onOpenCollection: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenAssetGallery: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Vamos cuidar dos próximos minutos.", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 25, 45, 60).forEach { minutes ->
                FilterChip(
                    selected = !state.useCustomDuration && state.selectedMinutes == minutes,
                    onClick = { onSelectPreset(minutes) },
                    label = { Text("$minutes") },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = state.customMinutes,
                onValueChange = onCustomMinutes,
                label = { Text("Personalizado (min)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = state.taskLabel,
                onValueChange = onTaskLabel,
                label = { Text("Tarefa opcional") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text("Começar foco") }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Foco hoje: ${state.focusTodaySeconds / 60} min")
        }
        TextButton(onClick = onOpenMonitoredApps, modifier = Modifier.fillMaxWidth()) { Text("Apps monitorados") }
        TextButton(onClick = onOpenStatistics, modifier = Modifier.fillMaxWidth()) { Text("Progresso") }
        TextButton(onClick = onOpenCollection, modifier = Modifier.fillMaxWidth()) { Text("Coleção") }
        TextButton(onClick = onOpenPremium, modifier = Modifier.fillMaxWidth()) { Text("Premium") }
        if (BuildConfig.DEBUG) {
            TextButton(onClick = onOpenAssetGallery, modifier = Modifier.fillMaxWidth()) { Text("Galeria de assets") }
        }
        TextButton(onClick = { onOpenBrainDump(BrainDumpOrigin.HOME) }, modifier = Modifier.fillMaxWidth()) {
            Text("Tirar da cabeça")
        }
    }
}

@Composable
private fun ActiveFocusPanel(
    state: HomeUiState,
    onPause: () -> Unit,
    onCancel: () -> Unit,
    onOpenBrainDump: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(if (state.paused) "Pausa tranquila" else "Tempo de foco", style = MaterialTheme.typography.titleLarge)
        Text(formatClock(state.remainingSeconds), fontSize = 56.sp, fontWeight = FontWeight.Bold)
        state.session?.label?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onPause) { Text(if (state.paused) "Retomar" else "Pausar") }
            OutlinedButton(onClick = onCancel) { Text("Encerrar") }
        }
        TextButton(onClick = onOpenBrainDump) { Text("Tirar da cabeça") }
        Text("Sem anúncios durante o foco.", modifier = Modifier.padding(top = 18.dp), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ResultPanel(title: String, message: String, onContinue: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(message, modifier = Modifier.padding(vertical = 16.dp), textAlign = TextAlign.Center)
        Button(onClick = onContinue) { Text("Continuar") }
    }
}

internal fun formatClock(seconds: Long): String = "%02d:%02d".format(seconds / 60, seconds % 60)

internal fun formatCompletedMinutes(minutes: Long): String =
    if (minutes == 1L) "1 minuto conquistado." else "$minutes minutos conquistados."
