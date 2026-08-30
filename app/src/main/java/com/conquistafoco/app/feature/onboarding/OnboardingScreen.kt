package com.conquistafoco.app.feature.onboarding

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.core.usage.InstalledApp

@Composable
fun OnboardingRoute(container: AppContainer, onFinished: () -> Unit) {
    val viewModel: OnboardingViewModel = viewModel(
        factory = OnboardingViewModel.factory(container.preferencesRepository, container.installedAppsRepository),
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshUsageAccess()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    OnboardingScreen(
        state = state,
        onNext = viewModel::next,
        onBack = viewModel::back,
        onOpenUsageAccess = { openUsageAccess(context, container) },
        onToggleApp = viewModel::toggleApp,
        onQueryChange = viewModel::setQuery,
        onThresholdsChange = viewModel::setThresholdsText,
        onFinish = { viewModel.finish(onFinished) },
    )
}

private fun openUsageAccess(context: Context, container: AppContainer) {
    context.startActivity(container.installedAppsRepository.usageAccessSettingsIntent())
}

@Composable
private fun OnboardingScreen(
    state: OnboardingUiState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onToggleApp: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onThresholdsChange: (String) -> Unit,
    onFinish: () -> Unit,
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (state.page) {
                    0 -> IntroPage()
                    1 -> PrivacyPage()
                    2 -> UsageAccessPage(state.usageAccessGranted, onOpenUsageAccess)
                    3 -> AppSelectionPage(state, onQueryChange, onToggleApp)
                    else -> ThresholdsPage(state, onThresholdsChange)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.page > 0) OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Voltar") }
                Button(
                    onClick = if (state.page == OnboardingViewModel.LAST_PAGE) onFinish else onNext,
                    enabled = !state.saving,
                    modifier = Modifier.weight(1f),
                ) { Text(if (state.page == OnboardingViewModel.LAST_PAGE) "Concluir" else "Continuar") }
            }
        }
    }
}

@Composable
private fun IntroPage() = PageCopy(
    "Recupere seu tempo",
    "Perceba quanto tempo vai para os aplicativos que você escolher e cuide dos próximos minutos com sessões de foco tranquilas.",
    "Seu jardim crescerá no futuro apenas com o foco realmente concluído — sem culpa, streak ou moeda virtual.",
)

@Composable
private fun PrivacyPage() = PageCopy(
    "Seus dados ficam com você",
    "A V1 funciona localmente, sem conta, login ou backend.",
    "O Conquista Foco não lê mensagens, senhas, fotos nem o conteúdo do seu feed.",
)

@Composable
private fun UsageAccessPage(granted: Boolean, onOpen: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Acesso às estatísticas de uso", style = MaterialTheme.typography.headlineMedium)
        Text("Esse acesso permite saber por quanto tempo os aplicativos escolhidos ficam em uso. Ele não permite ler o conteúdo exibido neles.")
        Text(if (granted) "Acesso concedido" else "Acesso ainda não concedido", color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
        Button(onClick = onOpen) { Text(if (granted) "Rever configuração" else "Abrir configurações") }
        Text("Você pode continuar e conceder o acesso depois.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AppSelectionPage(state: OnboardingUiState, onQueryChange: (String) -> Unit, onToggle: (String) -> Unit) {
    val filtered = state.apps.filter { it.displayName.contains(state.query, ignoreCase = true) }
    Column {
        Text("Quais apps você quer acompanhar?", style = MaterialTheme.typography.headlineMedium)
        Text("Você poderá alterar esta seleção depois.")
        OutlinedTextField(state.query, onQueryChange, label = { Text("Pesquisar") }, modifier = Modifier.fillMaxWidth())
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filtered, key = InstalledApp::packageName) { app ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onToggle(app.packageName) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = app.packageName in state.selectedPackages, onCheckedChange = { onToggle(app.packageName) })
                    Column { Text(app.displayName); Text(app.packageName, style = MaterialTheme.typography.bodySmall) }
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun ThresholdsPage(state: OnboardingUiState, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Lembretes globais", style = MaterialTheme.typography.headlineMedium)
        Text("Os mesmos intervalos serão usados para todos os apps monitorados. Na V1, os lembretes alertam e nunca bloqueiam aplicativos.")
        OutlinedTextField(
            value = state.thresholdsText,
            onValueChange = onChange,
            label = { Text("Minutos, separados por vírgula") },
            supportingText = { Text(if (state.thresholdsError) "Informe minutos positivos, como 10, 20, 30" else "Padrão: 10, 20, 30, 45, 60") },
            isError = state.thresholdsError,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PageCopy(title: String, vararg paragraphs: String) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Conquista Foco", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        Text(title, style = MaterialTheme.typography.headlineLarge)
        paragraphs.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

