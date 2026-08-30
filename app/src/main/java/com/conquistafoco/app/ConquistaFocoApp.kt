package com.conquistafoco.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.feature.home.HomeRoute
import com.conquistafoco.app.feature.onboarding.OnboardingRoute
import com.conquistafoco.app.feature.monitoredapps.MonitoredAppsRoute

@Composable
fun ConquistaFocoApp(container: AppContainer) {
    val onboardingComplete by container.preferencesRepository.onboardingComplete
        .collectAsStateWithLifecycle(initialValue = null)
    val completed = onboardingComplete ?: return
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = if (completed) "home" else "onboarding",
    ) {
        composable("onboarding") {
            OnboardingRoute(
                container = container,
                onFinished = {
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                },
            )
        }
        composable("home") { HomeRoute(container, onOpenMonitoredApps = { navController.navigate("apps") }) }
        composable("apps") { MonitoredAppsRoute(container = container, onBack = navController::popBackStack) }
    }
}
