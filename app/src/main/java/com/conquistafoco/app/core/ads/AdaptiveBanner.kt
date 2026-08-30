package com.conquistafoco.app.core.ads

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

private const val GOOGLE_TEST_ADAPTIVE_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"

@Composable
fun AdaptiveBanner(controller: AdController, modifier: Modifier = Modifier) {
    val enabled by controller.adsEnabled.collectAsStateWithLifecycle()
    if (!enabled) return
    val context = LocalContext.current
    BoxWithConstraints(modifier.fillMaxWidth().navigationBarsPadding()) {
        val width = maxWidth.value.toInt().coerceAtLeast(1)
        val adView = remember(width) {
            AdView(context).apply {
                adUnitId = GOOGLE_TEST_ADAPTIVE_BANNER_ID
                setAdSize(AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, width))
                loadAd(AdRequest.Builder().build())
            }
        }
        AndroidView(factory = { adView }, modifier = Modifier.fillMaxWidth())
        DisposableEffect(adView) { onDispose { adView.destroy() } }
    }
}
