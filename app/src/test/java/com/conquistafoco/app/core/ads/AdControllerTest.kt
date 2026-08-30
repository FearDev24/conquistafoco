package com.conquistafoco.app.core.ads

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdControllerTest {
    @Test fun `free users may receive ads`() = assertTrue(adsAllowed(isPremium = false))

    @Test fun `premium users never receive ads`() = assertFalse(adsAllowed(isPremium = true))
}
