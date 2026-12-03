package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LocalPreferences
import com.example.data.PreferencesStore
import com.example.data.RamanathapuramCatalogSeed
import com.example.data.SweetyFirestoreRepository
import com.example.domain.Address
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.CartItem
import com.example.domain.CartPriceBreakdown
import com.example.domain.FreshnessGuard
import com.example.domain.NotificationItem
import com.example.domain.Order
import com.example.domain.PaymentMethod
import com.example.domain.PricingEngine
import com.example.domain.PricingLineInput
import com.example.domain.Product
import com.example.domain.ProductReview
import com.example.domain.ProductVariant
import com.example.domain.RamanathapuramServiceability
import com.example.domain.SeasonalThemeConfig
import com.example.domain.SupportTicket
import com.example.domain.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CheckoutDraft(
    val couponCode: String = "",
    val selectedSlotId: String = RamanathapuramServiceability.deliverySlots.first().id,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI,
    val selectedAddressId: String? = null,
    val isPlacingOrder: Boolean = false,
    val lastPlacedOrder: Order? = null,
    val checkoutError: String? = null
)

class SweetyViewModel(
    private val repository: SweetyFirestoreRepository,
    private val preferencesStore: PreferencesStore,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?
) : ViewModel() {

    val catalog: List<Product> = RamanathapuramCatalogSeed.products
    val banners = RamanathapuramCatalogSeed.banners

    val localPrefs: StateFlow<LocalPreferences> = preferencesStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalPreferences())

    val seasonalConfig: StateFlow<SeasonalThemeConfig> = repository.observeSeasonalThemeConfig()
        .catch { error ->
            if (unwrapFirestore(error) == null && error is CancellationException) throw error
            emit(SeasonalThemeConfig())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeasonalThemeConfig())

    val effectiveThemeMode: StateFlow<AppThemeMode> = combine(localPrefs, seasonalConfig) { prefs, seasonal ->
        if (prefs.followSeasonalTheme && seasonal.enabled) seasonal.activeSeasonalTheme else prefs.themeMode
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppThemeMode.NATURAL_GREEN)

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .safeFirestoreStream(null, "profile")

    val cartItems: StateFlow<List<CartItem>> = repository.observeCart(currentUserId)
        .safeFirestoreStream(emptyList(), "cart")

    val wishlistIds: StateFlow<Set<String>> = repository.observeWishlist(currentUserId)
        .safeFirestoreStream(emptySet(), "wishlist")

    val addresses: StateFlow<List<Address>> = repository.observeAddresses(currentUserId)
        .safeFirestoreStream(emptyList(), "addresses")

    val orders: StateFlow<List<Order>> = repository.observeOrders(currentUserId)
        .safeFirestoreStream(emptyList(), "orders")

    val notifications: StateFlow<List<NotificationItem>> = repository.observeNotifications(currentUserId)
        .safeFirestoreStream(emptyList(), "notifications")

    val supportTickets: StateFlow<List<SupportTicket>> = repository.observeSupportTickets(currentUserId)
        .safeFirestoreStream(emptyList(), "support_tickets")

    private val _checkoutDraft = MutableStateFlow(CheckoutDraft())
    val checkoutDraft: StateFlow<CheckoutDraft> = _checkoutDraft.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val cartTotalQuantity: StateFlow<Int> = combine(cartItems) { arr ->
        arr[0].sumOf { it.quantity.toInt() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val priceBreakdown: StateFlow<CartPriceBreakdown> = combine(cartItems, _checkoutDraft) { items, draft ->
        PricingEngine.calculate(
            lines = items.map {
                PricingLineInput(
                    unitPricePaise = it.unitPricePaise,
                    mrpPaise = it.mrpPaise,
                    quantity = it.quantity.toInt(),
                    gstPercent = it.gstPercent.toInt()
                )
            },
            couponCodeRaw = draft.couponCode
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        PricingEngine.calculate(emptyList())
    )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = initialDisplayName,
                email = initialEmail,
                themeMode = localPrefs.value.themeMode,
                language = localPrefs.value.language
            )
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // --- Theme & Language Preferences ---

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesStore.setThemeMode(mode)
            preferencesStore.setFollowSeasonalTheme(false)
            repository.updateProfilePreferences(themeMode = mode, followSeasonalTheme = false)
        }
    }

    fun setFollowSeasonalTheme(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setFollowSeasonalTheme(enabled)
            repository.updateProfilePreferences(followSeasonalTheme = enabled)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
            repository.updateProfilePreferences(language = language)
        }
    }

    fun updateProfile(displayName: String, phone: String) {
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(displayName = displayName, phone = phone)
            _toastMessage.value = if (res.isSuccess) "Profile updated" else res.exceptionOrNull()?.localizedMessage ?: "Failed to update profile"
        }
    }

    // --- Location & Addresses ---

    fun selectQuickDeliveryArea(pincode: String, areaLabel: String) {
        viewModelScope.launch {
            preferencesStore.setDeliveryArea(pincode, areaLabel)
        }
    }

    fun saveAddress(address: Address, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val check = RamanathapuramServiceability.checkPincode(address.pincode)
            if (!check.serviceable) {
                _toastMessage.value = check.messageEn
                onDone(false)
                return@launch
            }
            val result = repository.saveAddress(address)
            if (result.isSuccess) {
                preferencesStore.setDeliveryArea(address.pincode, address.city.ifBlank { check.areaNameEn })
                _checkoutDraft.value = _checkoutDraft.value.copy(selectedAddressId = result.getOrNull())
                _toastMessage.value = "Address saved"
                onDone(true)
            } else {
                _toastMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Unable to save address"
                onDone(false)
            }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            val result = repository.deleteAddress(addressId)
            if (result.isFailure) {
                _toastMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Unable to delete address"
            }
        }
    }

    // --- Search ---

    fun recordRecentSearch(query: String) {
        viewModelScope.launch { preferencesStore.addRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { preferencesStore.clearRecentSearches() }
    }

    // --- Cart & Wishlist ---

    fun addToCart(product: Product, variant: ProductVariant = product.defaultVariant, delta: Int = 1) {
        if (!FreshnessGuard.isPurchasable(variant.stockQty, product.expiryDateIso, RamanathapuramCatalogSeed.TODAY_ISO)) {
            _toastMessage.value = "Batch unavailable or expired — blocked for food safety."
            return
        }
        viewModelScope.launch {
            val existing = cartItems.value.firstOrNull { it.productId == product.id && it.variantSku == variant.sku }
            val nextQty = (existing?.quantity?.toInt() ?: 0) + delta
            val result = repository.upsertCartItem(product, variant, nextQty)
            if (result.isSuccess && delta > 0) {
                _toastMessage.value = "${product.displayName(localPrefs.value.language)} (${variant.weightLabel}) added"
            } else if (result.isFailure) {
                _toastMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Could not update cart"
            }
        }
    }

    fun updateCartQuantity(itemId: String, newQty: Int) {
        viewModelScope.launch {
            val res = repository.updateCartItemQuantity(itemId, newQty)
            if (res.isFailure) {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update quantity"
            }
        }
    }

    fun toggleWishlist(productId: String) {
        val isWishlisted = wishlistIds.value.contains(productId)
        viewModelScope.launch {
            val res = repository.toggleWishlist(productId, isWishlisted)
            if (res.isFailure) {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not update wishlist"
            }
        }
    }

    // --- Checkout & Orders ---

    fun applyCoupon(code: String) {
        _checkoutDraft.value = _checkoutDraft.value.copy(couponCode = code.trim().uppercase(), checkoutError = null)
    }

    fun clearCoupon() {
        _checkoutDraft.value = _checkoutDraft.value.copy(couponCode = "", checkoutError = null)
    }

    fun selectDeliverySlot(slotId: String) {
        _checkoutDraft.value = _checkoutDraft.value.copy(selectedSlotId = slotId, checkoutError = null)
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _checkoutDraft.value = _checkoutDraft.value.copy(selectedPaymentMethod = method, checkoutError = null)
    }

    fun selectCheckoutAddress(addressId: String) {
        _checkoutDraft.value = _checkoutDraft.value.copy(selectedAddressId = addressId, checkoutError = null)
    }

    fun placeOrder(onOrderCreated: (Order) -> Unit) {
        val currentCart = cartItems.value
        if (currentCart.isEmpty()) {
            _checkoutDraft.value = _checkoutDraft.value.copy(checkoutError = "Your cart is empty.")
            return
        }
        // Freshness check on every item before checkout
        for (item in currentCart) {
            val prod = RamanathapuramCatalogSeed.findById(item.productId)
            if (prod != null && FreshnessGuard.isExpired(prod.expiryDateIso, RamanathapuramCatalogSeed.TODAY_ISO)) {
                _checkoutDraft.value = _checkoutDraft.value.copy(
                    checkoutError = "${prod.nameEn} batch is expired and cannot be purchased."
                )
                return
            }
        }

        val breakdown = priceBreakdown.value
        val draft = _checkoutDraft.value
        if (draft.selectedPaymentMethod == PaymentMethod.COD && !PricingEngine.isCodEligible(breakdown.totalPaise)) {
            _checkoutDraft.value = draft.copy(
                checkoutError = "Cash on Delivery is capped at ₹2,000. Please choose UPI or Card."
            )
            return
        }

        val chosenAddr = addresses.value.firstOrNull { it.id == draft.selectedAddressId }
            ?: addresses.value.firstOrNull()
        val pincode = chosenAddr?.pincode ?: localPrefs.value.selectedPincode
        val serviceability = RamanathapuramServiceability.checkPincode(pincode)
        if (!serviceability.serviceable) {
            _checkoutDraft.value = draft.copy(checkoutError = serviceability.messageEn)
            return
        }
        val addressSummary = chosenAddr?.shortSummary()
            ?: "${localPrefs.value.selectedAreaLabel}, Ramanathapuram - $pincode"

        val slotObj = RamanathapuramServiceability.deliverySlots.firstOrNull { it.id == draft.selectedSlotId }
            ?: RamanathapuramServiceability.deliverySlots.first()
        val cartSig = currentCart.joinToString(",") { "${it.variantSku}:${it.quantity}" }
        val idempotencyKey = PricingEngine.generateIdempotencyKey(currentUserId, cartSig)

        viewModelScope.launch {
            _checkoutDraft.value = draft.copy(isPlacingOrder = true, checkoutError = null)
            val result = repository.placeOrder(
                cartItems = currentCart,
                pricing = breakdown,
                addressSummary = addressSummary,
                pincode = pincode,
                deliverySlot = slotObj.labelEn,
                paymentMethod = draft.selectedPaymentMethod,
                idempotencyKey = idempotencyKey
            )
            if (result.isSuccess) {
                val order = result.getOrThrow()
                _checkoutDraft.value = CheckoutDraft(lastPlacedOrder = order)
                onOrderCreated(order)
            } else {
                _checkoutDraft.value = draft.copy(
                    isPlacingOrder = false,
                    checkoutError = result.exceptionOrNull()?.localizedMessage ?: "Order failed. Please try again."
                )
            }
        }
    }

    fun cancelOrder(order: Order, reason: String) {
        viewModelScope.launch {
            val res = repository.cancelOrder(order, reason)
            _toastMessage.value = if (res.isSuccess) {
                "Order ${order.orderNumber} cancelled"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Unable to cancel order"
            }
        }
    }

    fun reorderFromOrder(order: Order) {
        viewModelScope.launch {
            var addedCount = 0
            order.items.forEach { snap ->
                val prod = RamanathapuramCatalogSeed.findById(snap.productId) ?: return@forEach
                val variant = prod.variants.firstOrNull { it.sku == snap.variantSku } ?: prod.defaultVariant
                if (FreshnessGuard.isPurchasable(variant.stockQty, prod.expiryDateIso, RamanathapuramCatalogSeed.TODAY_ISO)) {
                    repository.upsertCartItem(prod, variant, snap.quantity.toInt())
                    addedCount++
                }
            }
            _toastMessage.value = if (addedCount > 0) {
                "$addedCount item(s) added back to your cart"
            } else {
                "Items from this order are currently unavailable"
            }
        }
    }

    // --- Reviews, Notifications, Support, DPDP ---

    fun observeProductReviews(productId: String): Flow<List<ProductReview>> =
        repository.observeReviews(productId)

    fun submitReview(productId: String, rating: Int, comment: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val author = userProfile.value?.displayName?.ifBlank { "Verified Shopper" } ?: "Verified Shopper"
            val res = repository.submitReview(productId, author, rating, comment)
            _toastMessage.value = if (res.isSuccess) "Review published!" else res.exceptionOrNull()?.localizedMessage ?: "Review failed"
            onDone(res.isSuccess)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch { repository.markNotificationRead(notificationId) }
    }

    fun submitSupportTicket(subject: String, message: String, orderId: String? = null, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.createSupportTicket(subject, message, orderId)
            _toastMessage.value = if (res.isSuccess) "Support ticket raised — our Ramanathapuram desk will reply shortly." else res.exceptionOrNull()?.localizedMessage ?: "Failed to submit ticket"
            onDone(res.isSuccess)
        }
    }

    fun requestDataErasure(onErased: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteUserAccountData()
            if (res.isSuccess) {
                _toastMessage.value = "Personal data erased per DPDP Act 2023."
                onErased()
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Unable to erase data right now."
            }
        }
    }

    private fun <T> Flow<T>.safeFirestoreStream(defaultValue: T, tag: String): StateFlow<T> =
        this.catch { error ->
            val fsError = unwrapFirestore(error)
            if (fsError == null && error is CancellationException) throw error
            Log.w("SweetyVM", "Stream error in $tag", fsError ?: error)
            emit(defaultValue)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), defaultValue)

    private fun unwrapFirestore(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
