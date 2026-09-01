package com.conquistafoco.app.core.billing

import com.android.billingclient.api.Purchase
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingRulesTest {
    @Test fun `purchased lifetime product grants premium`() {
        assertTrue(isPremiumPurchase(listOf(PREMIUM_PRODUCT_ID), Purchase.PurchaseState.PURCHASED))
    }

    @Test fun `pending purchase does not grant premium`() {
        assertFalse(isPremiumPurchase(listOf(PREMIUM_PRODUCT_ID), Purchase.PurchaseState.PENDING))
    }

    @Test fun `different product does not grant premium`() {
        assertFalse(isPremiumPurchase(listOf("another_product"), Purchase.PurchaseState.PURCHASED))
    }
}
