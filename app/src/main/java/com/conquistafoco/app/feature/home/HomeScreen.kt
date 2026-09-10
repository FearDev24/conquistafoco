package com.conquistafoco.app.feature.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Surface
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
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
    var focusHudExpanded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.mode) {
        if (state.mode == HomeMode.ACTIVE) {
            controlsExpanded = false
            focusHudExpanded = false
        }
        if (state.mode == HomeMode.COMPLETED || state.mode == HomeMode.CANCELLED) {
            controlsExpanded = true
        }
    }
    LaunchedEffect(state.mode, focusHudExpanded) {
        if (state.mode == HomeMode.ACTIVE && focusHudExpanded) {
            delay(4_000)
            focusHudExpanded = false
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DioramaPanel(state, assetCatalog)
        if (state.mode == HomeMode.ACTIVE) {
            FocusHud(
                state = state,
                expanded = focusHudExpanded,
                onToggleExpanded = { focusHudExpanded = !focusHudExpanded },
                onPause = onPause,
                onCancel = onRequestCancel,
                onOpenBrainDump = { onOpenBrainDump(BrainDumpOrigin.FOCUS) },
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
        AnimatedVisibility(
            visible = controlsExpanded && state.mode != HomeMode.ACTIVE,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(280)) + slideInVertically(tween(280)) { it / 5 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 5 },
        ) {
            Surface(
                modifier = Modifier.statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal = 12.dp, vertical = 8.dp).widthIn(max = 480.dp).fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFFFAF7EF),
                contentColor = Color(0xFF29483E),
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, Color.White.copy(alpha = .8f)),
            ) {
            Column {
            TextButton(onClick = { controlsExpanded = false }, modifier = Modifier.align(Alignment.End).padding(end = 12.dp)) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Recolher painel", tint = Color(0xFF526C60))
            }
            when (state.mode) {
                HomeMode.SETUP -> SetupPanel(state, onSelectPreset, onCustomMinutes, onTaskLabel, onStart, onOpenMonitoredApps, onOpenBrainDump, onOpenCollection, onOpenStatistics, onOpenPremium, onOpenAssetGallery)
                HomeMode.ACTIVE -> Unit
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
            }
        }
        if (!controlsExpanded && state.mode == HomeMode.SETUP) {
            TextButton(
                onClick = { controlsExpanded = true },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp)
                    .background(Color(0xDD23483D), RoundedCornerShape(28.dp)),
            ) {
                Text("Configurar foco", style = MaterialTheme.typography.titleMedium, color = Color.White)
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
        DioramaView(
            mascotState = mascotState,
            focusMode = state.session?.mascotFocusMode,
            assetCatalog = assetCatalog,
            modifier = Modifier.fillMaxWidth(),
        )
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
    var customExpanded by rememberSaveable { mutableStateOf(state.useCustomDuration) }
    var taskExpanded by rememberSaveable { mutableStateOf(state.taskLabel.isNotBlank()) }
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Uma coisa de cada vez.", fontFamily = FontFamily.Serif, fontSize = 22.sp, lineHeight = 26.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Tempo de foco · minutos", style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 25, 45, 60).forEach { minutes ->
                FilterChip(
                    selected = !state.useCustomDuration && state.selectedMinutes == minutes,
                    onClick = { onSelectPreset(minutes) },
                    label = { Text("$minutes", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = null,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color(0xFFEDEFE5),
                        labelColor = Color(0xFF526455),
                        selectedContainerColor = Color(0xFF365D4E),
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }
        }
        TextButton(onClick = { val expanded = !(customExpanded || taskExpanded); customExpanded = expanded; taskExpanded = expanded }) {
            Text(if (customExpanded || taskExpanded) "Recolher detalhes" else "Personalizar", color = Color(0xFF526C60))
        }
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF718B73), unfocusedBorderColor = Color(0xFFD7DCCE),
            focusedContainerColor = Color(0xFFF2F3EA), unfocusedContainerColor = Color(0xFFF2F3EA),
            focusedTextColor = Color(0xFF29483E), unfocusedTextColor = Color(0xFF29483E),
            focusedLabelColor = Color(0xFF365D4E), unfocusedLabelColor = Color(0xFF657368),
        )
        AnimatedVisibility(visible = customExpanded) {
            OutlinedTextField(
                value = state.customMinutes,
                onValueChange = onCustomMinutes,
                label = { Text("Outro tempo (min)") },
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        AnimatedVisibility(visible = taskExpanded) {
            OutlinedTextField(
                value = state.taskLabel,
                onValueChange = onTaskLabel,
                label = { Text("Tarefa opcional") },
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onStart, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF365D4E), contentColor = Color.White),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        ) { Text("Começar foco", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium) }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hoje: ${state.focusTodaySeconds / 60} min", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Color(0xFF657368))
        Box {
            TextButton(onClick = { menuExpanded = true }) {
                Text("Mais opções ···", color = Color(0xFF526C60))
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }, containerColor = Color(0xFFFAF7EF), shape = RoundedCornerShape(20.dp)) {
                listOf(
                    "Apps monitorados" to onOpenMonitoredApps,
                    "Progresso" to onOpenStatistics,
                    "Coleção" to onOpenCollection,
                    "Tirar da cabeça" to { onOpenBrainDump(BrainDumpOrigin.HOME) },
                    "Premium" to onOpenPremium,
                ).forEach { (label, action) ->
                    DropdownMenuItem(text = { Text(label) }, onClick = { menuExpanded = false; action() })
                }
                if (BuildConfig.DEBUG) {
                    DropdownMenuItem(text = { Text("Galeria de assets") }, onClick = { menuExpanded = false; onOpenAssetGallery() })
                }
            }
        }
        }
    }
}

@Composable
private fun FocusHud(
    state: HomeUiState,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onPause: () -> Unit,
    onCancel: () -> Unit,
    onOpenBrainDump: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hudAlpha by animateFloatAsState(if (expanded) .72f else .30f, label = "focus HUD opacity")
    val progress = if (state.plannedSeconds > 0) {
        (state.elapsedSeconds.toFloat() / state.plannedSeconds).coerceIn(0f, 1f)
    } else 0f
    Column(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 10.dp, start = 24.dp, end = 24.dp)
            .widthIn(min = 124.dp, max = 270.dp)
            .alpha(hudAlpha)
            .background(Color(0xFF163E35), RoundedCornerShape(24.dp))
            .clickable(onClick = onToggleExpanded)
            .padding(horizontal = 18.dp, vertical = if (expanded) 12.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (expanded) {
            Text(if (state.paused) "Pausa tranquila" else "Tempo de foco", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
        Text(formatClock(state.remainingSeconds), fontSize = if (expanded) 24.sp else 18.sp, color = Color.White)
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = Color(0xFFA9CF78),
            trackColor = Color.White.copy(alpha = .18f),
        )
        if (expanded) {
            state.session?.label?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = Color.White) }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onPause) { Text(if (state.paused) "Retomar" else "Pausar", color = Color.White) }
                TextButton(onClick = onCancel) { Text("Encerrar", color = Color.White) }
            }
            TextButton(onClick = onOpenBrainDump) { Text("Tirar da cabeça", color = Color.White) }
            Text("Sem anúncios durante o foco.", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .8f))
        }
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
