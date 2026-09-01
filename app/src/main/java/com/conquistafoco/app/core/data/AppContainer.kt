package com.conquistafoco.app.core.data

import android.content.Context
import androidx.room.Room
import com.conquistafoco.app.core.assets.AssetCatalog
import com.conquistafoco.app.core.assets.ProductionAssetCatalog
import com.conquistafoco.app.core.database.AppDatabase
import com.conquistafoco.app.core.usage.InstalledAppsRepository
import com.conquistafoco.app.core.usage.UsageStatsRepository
import com.conquistafoco.app.core.usage.CurrentUsageSessionRepository
import com.conquistafoco.app.feature.focus.FocusSessionService
import com.conquistafoco.app.feature.braindump.BrainDumpService
import com.conquistafoco.app.feature.collection.ProgressionService
import com.conquistafoco.app.core.ads.AdController
import com.conquistafoco.app.core.ads.GoogleMobileAdsController
import com.conquistafoco.app.core.billing.BillingManager
import com.conquistafoco.app.BuildConfig
import com.conquistafoco.app.core.ads.ConsentManager

class AppContainer(context: Context) {
    val preferencesRepository = PreferencesRepository(context)
    val installedAppsRepository = InstalledAppsRepository(context)
    val usageStatsRepository = UsageStatsRepository(context)
    val currentUsageSessionRepository = CurrentUsageSessionRepository(context)
    val assetCatalog: AssetCatalog = ProductionAssetCatalog
    val consentManager = ConsentManager(context)
    val adController: AdController = GoogleMobileAdsController(
        context,
        preferencesRepository.premiumLifetime,
        consentManager.canRequestAds,
        BuildConfig.ADS_CONFIGURED,
    )
    val billingManager by lazy { BillingManager(context, preferencesRepository) }
    val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "conquista-foco.db").build()
    }
    val focusSessionService by lazy { FocusSessionService(database.focusSessionDao()) }
    val brainDumpService by lazy { BrainDumpService(database.brainDumpDao()) }
    val progressionService by lazy { ProgressionService(database.progressionDao()) }
}
