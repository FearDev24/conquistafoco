package com.conquistafoco.app.core.ads

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdControllerTest {
    @Test fun `free consenting users may receive configured ads`() = assertTrue(
        adsAllowed(isPremium = false, hasConsent = true, adsConfigured = true),
    )

    @Test fun `premium users never receive ads`() = assertFalse(
        adsAllowed(isPremium = true, hasConsent = true, adsConfigured = true),
    )

    @Test fun `ads wait for consent`() = assertFalse(
        adsAllowed(isPremium = false, hasConsent = false, adsConfigured = true),
    )

    @Test fun `ads stay disabled without release credentials`() = assertFalse(
        adsAllowed(isPremium = false, hasConsent = true, adsConfigured = false),
    )
}
