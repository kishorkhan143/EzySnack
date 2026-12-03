package com.example.domain

import java.security.MessageDigest
import java.util.UUID
import kotlin.math.roundToLong

/**
 * Currency formatting and financial arithmetic strictly in integer minor units (paise).
 * Zero floating-point math is used for money calculations.
 */
object InrMoneyFormatter {

    /**
     * Formats integer paise to INR with Indian digit grouping (e.g., 12500000L -> "₹1,25,000",
     * 45050L -> "₹450.50").
     */
    fun format(paise: Long, alwaysShowPaise: Boolean = false): String {
        val isNegative = paise < 0L
        val absPaise = kotlin.math.abs(paise)
        val rupees = absPaise / 100L
        val remPaise = (absPaise % 100L).toInt()
        val groupedRupees = groupIndianDigits(rupees.toString())
        val prefix = if (isNegative) "-₹" else "₹"
        return if (alwaysShowPaise || remPaise > 0) {
            "$prefix$groupedRupees.${remPaise.toString().padStart(2, '0')}"
        } else {
            "$prefix$groupedRupees"
        }
    }

    internal fun groupIndianDigits(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val sb = StringBuilder()
        var idx = rest.length
        while (idx > 0) {
            val start = (idx - 2).coerceAtLeast(0)
            if (sb.isNotEmpty()) sb.insert(0, ',')
            sb.insert(0, rest.substring(start, idx))
            idx = start
        }
        return "$sb,$lastThree"
    }
}

data class CouponSpec(
    val code: String,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val percentOff: Int = 0,
    val flatOffPaise: Long = 0L,
    val minOrderPaise: Long = 0L,
    val maxDiscountPaise: Long = Long.MAX_VALUE
)

data class PricingLineInput(
    val unitPricePaise: Long,
    val mrpPaise: Long,
    val quantity: Int,
    val gstPercent: Int
)

data class CartPriceBreakdown(
    val mrpTotalPaise: Long,
    val subtotalPaise: Long,
    val productSavingsPaise: Long,
    val couponDiscountPaise: Long,
    val couponAppliedCode: String,
    val couponError: String? = null,
    val gstPaise: Long,
    val deliveryFeePaise: Long,
    val totalPaise: Long,
    val freeDeliveryThresholdPaise: Long = FREE_DELIVERY_THRESHOLD_PAISE
) {
    val totalSavingsPaise: Long get() = productSavingsPaise + couponDiscountPaise
    val remainingForFreeDeliveryPaise: Long
        get() = (freeDeliveryThresholdPaise - subtotalPaise).coerceAtLeast(0L)

    companion object {
        const val FREE_DELIVERY_THRESHOLD_PAISE: Long = 49900L // ₹499
        const val STANDARD_DELIVERY_FEE_PAISE: Long = 3500L    // ₹35
        const val COD_MAX_LIMIT_PAISE: Long = 200000L          // ₹2,000
    }
}

object PricingEngine {

    val availableCoupons: List<CouponSpec> = listOf(
        CouponSpec(
            code = "RAMNAD15",
            titleEn = "15% off up to ₹150",
            titleTa = "₹150 வரை 15% தள்ளுபடி",
            descriptionEn = "Valid on orders above ₹300",
            descriptionTa = "₹300-க்கு மேல் ஆர்டர்களுக்கு செல்லுபடியாகும்",
            percentOff = 15,
            minOrderPaise = 30000L,
            maxDiscountPaise = 15000L
        ),
        CouponSpec(
            code = "PONGAL50",
            titleEn = "Flat ₹50 off",
            titleTa = "₹50 நேரடி தள்ளுபடி",
            descriptionEn = "Festive harvest savings on orders above ₹250",
            descriptionTa = "₹250-க்கு மேல் பொங்கல் சிறப்பு தள்ளுபடி",
            flatOffPaise = 5000L,
            minOrderPaise = 25000L,
            maxDiscountPaise = 5000L
        ),
        CouponSpec(
            code = "FRESH10",
            titleEn = "10% off Dairy & Sweets",
            titleTa = "பால் & இனிப்புகளுக்கு 10% தள்ளுபடி",
            descriptionEn = "No minimum order required, up to ₹100 off",
            descriptionTa = "குறைந்தபட்ச ஆர்டர் இல்லை, ₹100 வரை தள்ளுபடி",
            percentOff = 10,
            minOrderPaise = 0L,
            maxDiscountPaise = 10000L
        )
    )

    fun calculate(
        lines: List<PricingLineInput>,
        couponCodeRaw: String? = null
    ): CartPriceBreakdown {
        if (lines.isEmpty()) {
            return CartPriceBreakdown(
                mrpTotalPaise = 0L,
                subtotalPaise = 0L,
                productSavingsPaise = 0L,
                couponDiscountPaise = 0L,
                couponAppliedCode = "",
                gstPaise = 0L,
                deliveryFeePaise = 0L,
                totalPaise = 0L
            )
        }

        val mrpTotal = lines.sumOf { it.mrpPaise * it.quantity.toLong() }
        val subtotal = lines.sumOf { it.unitPricePaise * it.quantity.toLong() }
        val productSavings = (mrpTotal - subtotal).coerceAtLeast(0L)

        var couponDiscount = 0L
        var appliedCode = ""
        var couponError: String? = null

        val normalizedCode = couponCodeRaw?.trim()?.uppercase().orEmpty()
        if (normalizedCode.isNotEmpty()) {
            val spec = availableCoupons.firstOrNull { it.code == normalizedCode }
            if (spec == null) {
                couponError = "Invalid coupon code"
            } else if (subtotal < spec.minOrderPaise) {
                couponError = "Add ${InrMoneyFormatter.format(spec.minOrderPaise - subtotal)} more to use ${spec.code}"
            } else {
                val rawDiscount = if (spec.flatOffPaise > 0L) {
                    spec.flatOffPaise
                } else {
                    (subtotal * spec.percentOff.toLong()) / 100L
                }
                couponDiscount = rawDiscount.coerceAtMost(spec.maxDiscountPaise).coerceAtMost(subtotal)
                appliedCode = spec.code
            }
        }

        val taxableRatioNumerator = (subtotal - couponDiscount).coerceAtLeast(0L)
        // Compute GST line-by-line proportionally after coupon discount in integer paise
        val gstPaise = if (subtotal <= 0L) {
            0L
        } else {
            lines.sumOf { line ->
                val lineGross = line.unitPricePaise * line.quantity.toLong()
                val discountedLine = (lineGross * taxableRatioNumerator) / subtotal
                (discountedLine * line.gstPercent.toLong()) / 100L
            }
        }

        val deliveryFee = if (subtotal >= CartPriceBreakdown.FREE_DELIVERY_THRESHOLD_PAISE) {
            0L
        } else {
            CartPriceBreakdown.STANDARD_DELIVERY_FEE_PAISE
        }

        val grandTotal = (subtotal - couponDiscount + gstPaise + deliveryFee).coerceAtLeast(0L)

        return CartPriceBreakdown(
            mrpTotalPaise = mrpTotal,
            subtotalPaise = subtotal,
            productSavingsPaise = productSavings,
            couponDiscountPaise = couponDiscount,
            couponAppliedCode = appliedCode,
            couponError = couponError,
            gstPaise = gstPaise,
            deliveryFeePaise = deliveryFee,
            totalPaise = grandTotal
        )
    }

    fun isCodEligible(totalPaise: Long): Boolean =
        totalPaise in 1L..CartPriceBreakdown.COD_MAX_LIMIT_PAISE

    fun generateIdempotencyKey(userId: String, cartSignature: String, nonce: String = UUID.randomUUID().toString()): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$userId|$cartSignature|$nonce".toByteArray())
        return "swt_" + digest.take(16).joinToString("") { "%02x".format(it) }
    }
}
