package com.example

import com.example.domain.CartPriceBreakdown
import com.example.domain.FreshnessGuard
import com.example.domain.InrMoneyFormatter
import com.example.domain.PricingEngine
import com.example.domain.PricingLineInput
import com.example.domain.RamanathapuramServiceability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SweetyDomainTest {

    @Test
    fun `INR formatter applies Indian digit grouping and paise decimals`() {
        assertEquals("₹0", InrMoneyFormatter.format(0L))
        assertEquals("₹450", InrMoneyFormatter.format(45000L))
        assertEquals("₹450.50", InrMoneyFormatter.format(45050L))
        assertEquals("₹1,25,000", InrMoneyFormatter.format(12500000L))
        assertEquals("₹1,25,000.05", InrMoneyFormatter.format(12500005L))
        assertEquals("-₹50", InrMoneyFormatter.format(-5000L))
    }

    @Test
    fun `PricingEngine calculates RAMNAD15 coupon, GST, and free delivery in integer paise`() {
        // 2 x ₹300 (MRP ₹350) with 5% GST -> subtotal ₹600 (60000 paise), above ₹499 free delivery
        val lines = listOf(
            PricingLineInput(unitPricePaise = 30000L, mrpPaise = 35000L, quantity = 2, gstPercent = 5)
        )
        val result = PricingEngine.calculate(lines, couponCodeRaw = "RAMNAD15")
        assertEquals(70000L, result.mrpTotalPaise)
        assertEquals(60000L, result.subtotalPaise)
        assertEquals(10000L, result.productSavingsPaise)
        // 15% of 60000 = 9000 paise (₹90)
        assertEquals(9000L, result.couponDiscountPaise)
        assertEquals("RAMNAD15", result.couponAppliedCode)
        assertNull(result.couponError)
        // Taxable = 51000 paise, 5% GST = 2550 paise
        assertEquals(2550L, result.gstPaise)
        assertEquals(0L, result.deliveryFeePaise)
        assertEquals(53550L, result.totalPaise)
    }

    @Test
    fun `PricingEngine charges delivery fee under threshold and enforces COD limit`() {
        val lines = listOf(
            PricingLineInput(unitPricePaise = 15000L, mrpPaise = 15000L, quantity = 1, gstPercent = 5)
        )
        val result = PricingEngine.calculate(lines)
        assertEquals(CartPriceBreakdown.STANDARD_DELIVERY_FEE_PAISE, result.deliveryFeePaise)
        assertTrue(PricingEngine.isCodEligible(200000L))
        assertFalse(PricingEngine.isCodEligible(200001L))
        assertFalse(PricingEngine.isCodEligible(0L))
    }

    @Test
    fun `PricingEngine idempotency key is deterministic for identical inputs`() {
        val k1 = PricingEngine.generateIdempotencyKey("uid_1", "ghee:2", "nonce_a")
        val k2 = PricingEngine.generateIdempotencyKey("uid_1", "ghee:2", "nonce_a")
        val k3 = PricingEngine.generateIdempotencyKey("uid_1", "ghee:2", "nonce_b")
        assertEquals(k1, k2)
        assertNotEquals(k1, k3)
        assertTrue(k1.startsWith("swt_"))
    }

    @Test
    fun `RamanathapuramServiceability validates 623xxx pincodes and rejects outside zones`() {
        val ramnad = RamanathapuramServiceability.checkPincode("623501")
        assertTrue(ramnad.serviceable)
        assertTrue(ramnad.sameDayDairyAvailable)
        assertEquals("Ramanathapuram Town", ramnad.areaNameEn)

        val kilakarai = RamanathapuramServiceability.checkPincode("623517")
        assertTrue(kilakarai.serviceable)

        val chennai = RamanathapuramServiceability.checkPincode("600001")
        assertFalse(chennai.serviceable)

        val malformed = RamanathapuramServiceability.checkPincode("6235")
        assertFalse(malformed.serviceable)
    }

    @Test
    fun `FreshnessGuard blocks expired batches and out-of-stock variants`() {
        assertTrue(FreshnessGuard.isExpired("2026-12-01", "2026-12-02"))
        assertFalse(FreshnessGuard.isExpired("2026-12-02", "2026-12-02"))
        assertFalse(FreshnessGuard.isPurchasable(10, "2026-12-01", "2026-12-02"))
        assertFalse(FreshnessGuard.isPurchasable(0, "2026-12-10", "2026-12-02"))
        assertTrue(FreshnessGuard.isPurchasable(5, "2026-12-10", "2026-12-02"))
    }
}
