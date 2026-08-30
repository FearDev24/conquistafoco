package com.conquistafoco.app.core.ads

import android.content.Context
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

interface AdController {
    val adsEnabled: StateFlow<Boolean>
}

internal fun adsAllowed(isPremium: Boolean): Boolean = !isPremium

class GoogleMobileAdsController(
    context: Context,
    premiumLifetime: Flow<Boolean>,
) : AdController {
    private val applicationContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _adsEnabled = MutableStateFlow(false)
    override val adsEnabled: StateFlow<Boolean> = _adsEnabled.asStateFlow()
    private var initialized = false

    init {
        scope.launch {
            premiumLifetime.collect { isPremium ->
                val enabled = adsAllowed(isPremium)
                if (enabled && !initialized) {
                    initialized = true
                    MobileAds.initialize(applicationContext)
                }
                _adsEnabled.value = enabled
            }
        }
    }
}
