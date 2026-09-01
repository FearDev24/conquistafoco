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
import com.conquistafoco.app.feature.braindump.BrainDumpOrigin
import com.conquistafoco.app.feature.braindump.BrainDumpRoute
import com.conquistafoco.app.feature.collection.CollectionRoute
import com.conquistafoco.app.feature.statistics.StatisticsRoute
import com.conquistafoco.app.feature.premium.PremiumRoute
import com.conquistafoco.app.feature.assets.AssetGalleryRoute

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
        composable("home") {
            HomeRoute(
                container,
                onOpenMonitoredApps = { navController.navigate("apps") },
                onOpenBrainDump = { origin -> navController.navigate("brain-dump/${origin.storedValue}") },
                onOpenCollection = { navController.navigate("collection") },
                onOpenStatistics = { navController.navigate("statistics") },
                onOpenPremium = { navController.navigate("premium") },
                onOpenAssetGallery = { navController.navigate("asset-gallery") },
            )
        }
        composable("apps") { MonitoredAppsRoute(container = container, onBack = navController::popBackStack) }
        composable("brain-dump/{origin}") { entry ->
            BrainDumpRoute(
                container = container,
                origin = BrainDumpOrigin.fromStoredValue(entry.arguments?.getString("origin").orEmpty()),
                onBack = navController::popBackStack,
            )
        }
        composable("collection") { CollectionRoute(container, navController::popBackStack) }
        composable("statistics") { StatisticsRoute(container, navController::popBackStack) }
        composable("premium") { PremiumRoute(container, navController::popBackStack) }
        composable("asset-gallery") { AssetGalleryRoute(container.assetCatalog, navController::popBackStack) }
    }
}
