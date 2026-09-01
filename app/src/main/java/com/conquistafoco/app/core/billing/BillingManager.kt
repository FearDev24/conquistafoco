package com.conquistafoco.app.core.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.conquistafoco.app.core.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

const val PREMIUM_PRODUCT_ID = "premium_lifetime"

data class BillingUiState(
    val connecting: Boolean = true,
    val premium: Boolean = false,
    val formattedPrice: String? = null,
    val productAvailable: Boolean = false,
    val message: String? = null,
)

internal fun isPremiumPurchase(products: List<String>, purchaseState: Int): Boolean =
    PREMIUM_PRODUCT_ID in products && purchaseState == Purchase.PurchaseState.PURCHASED

class BillingManager(
    context: Context,
    private val preferences: PreferencesRepository,
) : PurchasesUpdatedListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()
    private var productDetails: ProductDetails? = null

    private val client = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    init {
        scope.launch {
            _state.value = _state.value.copy(premium = preferences.premiumLifetime.first())
            connect()
        }
    }

    fun connect() {
        if (client.isReady) {
            refresh()
            return
        }
        _state.value = _state.value.copy(connecting = true, message = null)
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) refresh()
                else _state.value = _state.value.copy(connecting = false, message = friendlyBillingMessage(result.responseCode))
            }

            override fun onBillingServiceDisconnected() {
                _state.value = _state.value.copy(connecting = true)
            }
        })
    }

    fun refresh() {
        if (!client.isReady) {
            connect()
            return
        }
        queryProduct()
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) processPurchases(purchases)
        }
    }

    fun launchPurchase(activity: Activity) {
        val details = productDetails
        if (details == null) {
            _state.value = _state.value.copy(message = "Produto indisponível no Google Play neste momento.")
            return
        }
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details).build()),
            )
            .build()
        val result = client.launchBillingFlow(activity, params)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.value = _state.value.copy(message = friendlyBillingMessage(result.responseCode))
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> processPurchases(purchases.orEmpty())
            BillingClient.BillingResponseCode.USER_CANCELED -> _state.value = _state.value.copy(message = null)
            else -> _state.value = _state.value.copy(message = friendlyBillingMessage(result.responseCode))
        }
    }

    private fun queryProduct() {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PREMIUM_PRODUCT_ID)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build(),
        ) { result, queryResult ->
            productDetails = queryResult.productDetailsList.firstOrNull()
            val price = productDetails?.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice
            _state.value = _state.value.copy(
                connecting = false,
                formattedPrice = price,
                productAvailable = productDetails != null,
                message = if (result.responseCode == BillingClient.BillingResponseCode.OK) null else friendlyBillingMessage(result.responseCode),
            )
        }
    }

    private fun processPurchases(purchases: List<Purchase>) {
        val premiumPurchase = purchases.firstOrNull { isPremiumPurchase(it.products, it.purchaseState) }
        scope.launch { preferences.setPremiumLifetime(premiumPurchase != null) }
        _state.value = _state.value.copy(premium = premiumPurchase != null, connecting = false, message = null)
        if (premiumPurchase != null && !premiumPurchase.isAcknowledged) {
            client.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder().setPurchaseToken(premiumPurchase.purchaseToken).build(),
            ) { result ->
                if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                    _state.value = _state.value.copy(message = "Compra recebida; a confirmação será tentada novamente.")
                }
            }
        }
    }
}

internal fun friendlyBillingMessage(code: Int): String = when (code) {
    BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> "O Google Play não está disponível neste aparelho."
    BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> "Produto ainda não disponível no Google Play."
    BillingClient.BillingResponseCode.NETWORK_ERROR,
    BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE -> "Não foi possível falar com o Google Play. Tente novamente."
    else -> "Não foi possível concluir a operação no Google Play."
}
