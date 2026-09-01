package com.conquistafoco.app.core.ads

import android.content.Context
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

interface AdController {
    val adsEnabled: StateFlow<Boolean>
}

internal fun adsAllowed(isPremium: Boolean, hasConsent: Boolean, adsConfigured: Boolean): Boolean =
    !isPremium && hasConsent && adsConfigured

class GoogleMobileAdsController(
    context: Context,
    premiumLifetime: Flow<Boolean>,
    canRequestAds: Flow<Boolean>,
    adsConfigured: Boolean,
) : AdController {
    private val applicationContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _adsEnabled = MutableStateFlow(false)
    override val adsEnabled: StateFlow<Boolean> = _adsEnabled.asStateFlow()
    private var initialized = false

    init {
        scope.launch {
            combine(premiumLifetime, canRequestAds) { isPremium, hasConsent ->
                adsAllowed(isPremium, hasConsent, adsConfigured)
            }.collect { enabled ->
                if (enabled && !initialized) {
                    initialized = true
                    MobileAds.initialize(applicationContext)
                }
                _adsEnabled.value = enabled
            }
        }
    }
}
