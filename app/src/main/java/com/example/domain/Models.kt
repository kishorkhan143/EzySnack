package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppThemeMode(val wireName: String) {
    NATURAL_GREEN("NATURAL_GREEN"),
    LUXE_GOLD("LUXE_GOLD"),
    SILVER_MONOCHROME("SILVER_MONOCHROME");

    companion object {
        fun fromWire(raw: String?): AppThemeMode =
            entries.firstOrNull { it.wireName == raw } ?: NATURAL_GREEN
    }
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    TAMIL("ta");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code == raw } ?: ENGLISH
    }
}

enum class ProductCategory(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val shortTitleEn: String,
    val shortTitleTa: String
) {
    FRESH_DAIRY("dairy", "Fresh Dairy", "புதிய பால் பொருட்கள்", "Fresh\nDairy", "புதிய\nபால்"),
    IMPORT_SNACKS("snacks", "Import Snacks", "இறக்குமதி சிற்றுண்டி", "Import\nSnacks", "இறக்குமதி\nசிற்றுண்டி"),
    LUXE_SWEETS("sweets", "Luxe Sweets", "பாரம்பரிய இனிப்புகள்", "Luxe\nSweets", "பாரம்பரிய\nஇனிப்பு"),
    GIFTS_COMBOS("combos", "Gifts & Combos", "பரிசு & காம்போ", "Gifts &\nCombos", "பரிசு &\nகாம்போ");

    companion object {
        fun fromId(id: String): ProductCategory =
            entries.firstOrNull { it.id == id } ?: FRESH_DAIRY
    }
}

enum class PaymentMethod(val wireName: String, val labelEn: String, val labelTa: String, val subtitleEn: String) {
    UPI("UPI", "UPI (GPay / PhonePe / BHIM)", "யுபிஐ (GPay / PhonePe)", "Instant tokenized UPI payment"),
    CARD_TOKEN("CARD_TOKEN", "Credit / Debit Card", "கிரெடிட் / டெபிட் கார்டு", "Tokenized gateway — card data never stored"),
    NET_BANKING("NET_BANKING", "Net Banking", "நெட் பேங்கிங்", "SBI, HDFC, ICICI, IOB & Indian Bank"),
    WALLET("WALLET", "Digital Wallets", "டிஜிட்டல் வாலட்", "Paytm, Amazon Pay, Mobikwik"),
    COD("COD", "Cash on Delivery", "டெலிவரி போது பணம்", "Available up to ₹2,000 per order");

    companion object {
        fun fromWire(raw: String?): PaymentMethod =
            entries.firstOrNull { it.wireName == raw } ?: UPI
    }
}

enum class OrderStatus(val wireName: String, val labelEn: String, val labelTa: String, val stepIndex: Int) {
    PLACED("PLACED", "Order Placed", "ஆர்டர் பதிவு", 0),
    CONFIRMED("CONFIRMED", "Store Confirmed", "கடை உறுதிப்படுத்தல்", 1),
    PACKED("PACKED", "Packed Fresh", "புதிதாக பேக் செய்யப்பட்டது", 2),
    OUT_FOR_DELIVERY("OUT_FOR_DELIVERY", "Out for Delivery", "டெலிவரிக்கு புறப்பட்டது", 3),
    DELIVERED("DELIVERED", "Delivered", "டெலிவரி முடிந்தது", 4),
    CANCELLED("CANCELLED", "Cancelled", "ரத்து செய்யப்பட்டது", -1);

    companion object {
        fun fromWire(raw: String?): OrderStatus =
            entries.firstOrNull { it.wireName == raw } ?: PLACED
    }
}

data class ProductVariant(
    val sku: String,
    val weightLabel: String,
    val pricePaise: Long,
    val mrpPaise: Long,
    val stockQty: Int
)

data class NutritionInfo(
    val energyKcal: Int,
    val proteinGrams: String,
    val carbsGrams: String,
    val fatGrams: String,
    val sugarGrams: String
)

data class Product(
    val id: String,
    val category: ProductCategory,
    val nameEn: String,
    val nameTa: String,
    val subtitleEn: String,
    val subtitleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val imageKey: String,
    val discountPercent: Int,
    val variants: List<ProductVariant>,
    val packedDateIso: String,
    val expiryDateIso: String,
    val shelfLifeEn: String,
    val shelfLifeTa: String,
    val batchNumber: String,
    val fssaiLicense: String,
    val hsnCode: String,
    val gstPercent: Int,
    val nutrition: NutritionInfo,
    val sameDayEligible: Boolean,
    val featuredInTheme: AppThemeMode? = null,
    val lowestPriceDeal: Boolean = false,
    val ratingAvg: Double = 4.8,
    val reviewCount: Int = 42
) {
    val defaultVariant: ProductVariant get() = variants.first()

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.TAMIL) nameTa else nameEn

    fun displaySubtitle(language: AppLanguage): String =
        if (language == AppLanguage.TAMIL) subtitleTa else subtitleEn

    fun displayDescription(language: AppLanguage): String =
        if (language == AppLanguage.TAMIL) descriptionTa else descriptionEn
}

data class CmsBanner(
    val id: String,
    val kickerEn: String,
    val kickerTa: String,
    val headlineEn: String,
    val headlineTa: String,
    val taglineEn: String,
    val taglineTa: String,
    val ctaEn: String,
    val ctaTa: String,
    val targetCategory: ProductCategory,
    val imageKey: String,
    val themeHint: AppThemeMode? = null
)

data class SeasonalThemeConfig(
    val enabled: Boolean = false,
    val activeSeasonalTheme: AppThemeMode = AppThemeMode.NATURAL_GREEN,
    val festivalLabelEn: String = "Pongal Harvest Green",
    val festivalLabelTa: String = "பொங்கல் பசுமை பதிப்பு"
)

// --- Firestore-Backed Models (@Keep + @IgnoreExtraProperties + Default Values) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val phone: String? = null,
    val preferredTheme: String = AppThemeMode.NATURAL_GREEN.wireName,
    val preferredLanguage: String = AppLanguage.ENGLISH.code,
    val followSeasonalTheme: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Address(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Home",
    val recipientName: String = "",
    val phone: String = "",
    val streetLine: String = "",
    val landmark: String? = null,
    val city: String = "Ramanathapuram",
    val pincode: String = "623501",
    val latitude: Double = 9.3639,
    val longitude: Double = 78.8395,
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun shortSummary(): String = buildString {
        append(streetLine)
        if (!landmark.isNullOrBlank()) append(", $landmark")
        append(", $city - $pincode")
    }
}

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val variantSku: String = "",
    val variantLabel: String = "",
    val productNameEn: String = "",
    val productNameTa: String = "",
    val imageKey: String = "",
    val quantity: Long = 1L,
    val unitPricePaise: Long = 0L,
    val mrpPaise: Long = 0L,
    val gstPercent: Long = 5L,
    val hsnCode: String = "04059020",
    val discountPercent: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.TAMIL) productNameTa else productNameEn
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    @ServerTimestamp val addedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderItemSnapshot(
    val productId: String = "",
    val variantSku: String = "",
    val variantLabel: String = "",
    val nameEn: String = "",
    val nameTa: String = "",
    val quantity: Long = 1L,
    val unitPricePaise: Long = 0L,
    val mrpPaise: Long = 0L,
    val gstPercent: Long = 5L,
    val hsnCode: String = "",
    val imageKey: String = ""
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val idempotencyKey: String = "",
    val orderNumber: String = "",
    val items: List<OrderItemSnapshot> = emptyList(),
    val subtotalPaise: Long = 0L,
    val discountPaise: Long = 0L,
    val couponCode: String = "",
    val gstPaise: Long = 0L,
    val deliveryFeePaise: Long = 0L,
    val totalPaise: Long = 0L,
    val deliverySlot: String = "",
    val addressSummary: String = "",
    val pincode: String = "623501",
    val paymentMethod: String = PaymentMethod.UPI.wireName,
    val paymentStatus: String = "PAID",
    val orderStatus: String = OrderStatus.PLACED.wireName,
    val refundStatus: String = "NONE",
    val cancellationReason: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedOrderStatus: OrderStatus get() = OrderStatus.fromWire(orderStatus)
    val parsedPaymentMethod: PaymentMethod get() = PaymentMethod.fromWire(paymentMethod)
    val canCancel: Boolean get() = parsedOrderStatus == OrderStatus.PLACED || parsedOrderStatus == OrderStatus.CONFIRMED
}

@Keep
@IgnoreExtraProperties
data class ProductReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "ORDER",
    val readFlag: Boolean = false,
    val orderId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val orderId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
