package com.example.data

import android.content.Context
import com.example.R
import com.example.domain.Address
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.CartItem
import com.example.domain.CartPriceBreakdown
import com.example.domain.NotificationItem
import com.example.domain.Order
import com.example.domain.OrderItemSnapshot
import com.example.domain.OrderStatus
import com.example.domain.PaymentMethod
import com.example.domain.PricingEngine
import com.example.domain.Product
import com.example.domain.ProductReview
import com.example.domain.ProductVariant
import com.example.domain.SeasonalThemeConfig
import com.example.domain.SupportTicket
import com.example.domain.UserProfile
import com.example.domain.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Authenticated Firestore Repository bound exclusively to R.string.firestore_database_id.
 * Enforces fail-fast requireUserId(), server timestamps, null stripping, and 1:1 rule parity.
 */
class SweetyFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    // --- Profile ---

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        themeMode: AppThemeMode,
        language: AppLanguage
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("users").document(uid)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Sweety Shopper" }.take(80)
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email?.take(120),
                    "preferredTheme" to themeMode.wireName,
                    "preferredLanguage" to language.code,
                    "followSeasonalTheme" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logIfActiveUser(userId, error, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun updateProfilePreferences(
        displayName: String? = null,
        phone: String? = null,
        themeMode: AppThemeMode? = null,
        language: AppLanguage? = null,
        followSeasonalTheme: Boolean? = null
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (displayName ?: auth.currentUser?.displayName ?: "Sweety Shopper")
                    .trim().ifBlank { "Sweety Shopper" }.take(80)
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to auth.currentUser?.email?.take(120),
                    "phone" to phone?.trim()?.takeIf { it.isNotEmpty() }?.take(20),
                    "preferredTheme" to (themeMode ?: AppThemeMode.NATURAL_GREEN).wireName,
                    "preferredLanguage" to (language ?: AppLanguage.ENGLISH).code,
                    "followSeasonalTheme" to (followSeasonalTheme ?: false),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it.take(80) }
                phone?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["phone"] = it.take(20) }
                themeMode?.let { updates["preferredTheme"] = it.wireName }
                language?.let { updates["preferredLanguage"] = it.code }
                followSeasonalTheme?.let { updates["followSeasonalTheme"] = it }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Seasonal Theme Remote Config ---

    fun observeSeasonalThemeConfig(): Flow<SeasonalThemeConfig> = flow {
        val path = "app_config/seasonal_theme"
        emitAll(
            db.collection("app_config").document("seasonal_theme")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        SeasonalThemeConfig(
                            enabled = snap.getBoolean("enabled") ?: false,
                            activeSeasonalTheme = AppThemeMode.fromWire(snap.getString("activeSeasonalTheme")),
                            festivalLabelEn = snap.getString("festivalLabelEn") ?: "Festive Edition",
                            festivalLabelTa = snap.getString("festivalLabelTa") ?: "பண்டிகை பதிப்பு"
                        )
                    } else {
                        SeasonalThemeConfig()
                    }
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    // Fallback gracefully if remote config document isn't seeded yet
                    emit(SeasonalThemeConfig())
                }
        )
    }

    // --- Cart ---

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        val path = "users/$userId/cart_items"
        emitAll(
            db.collection("users").document(userId).collection("cart_items")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.productNameEn }
                }
                .catch { error ->
                    logIfActiveUser(userId, error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun upsertCartItem(
        product: Product,
        variant: ProductVariant,
        newQuantity: Int
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docId = sanitizeDocId("${product.id}_${variant.sku}")
        val docRef = db.collection("users").document(uid).collection("cart_items").document(docId)
        return try {
            if (newQuantity <= 0) {
                docRef.delete().await()
                return Result.success(Unit)
            }
            val safeQty = newQuantity.coerceIn(1, 25)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "quantity" to safeQty.toLong(),
                        "unitPricePaise" to variant.pricePaise,
                        "mrpPaise" to variant.mrpPaise,
                        "discountPercent" to product.discountPercent.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "productId" to product.id,
                    "variantSku" to variant.sku,
                    "variantLabel" to variant.weightLabel,
                    "productNameEn" to product.nameEn.take(120),
                    "productNameTa" to product.nameTa.take(120),
                    "imageKey" to product.imageKey,
                    "quantity" to safeQty.toLong(),
                    "unitPricePaise" to variant.pricePaise,
                    "mrpPaise" to variant.mrpPaise,
                    "gstPercent" to product.gstPercent.toLong(),
                    "hsnCode" to product.hsnCode,
                    "discountPercent" to product.discountPercent.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateCartItemQuantity(cartItemId: String, newQuantity: Int): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid).collection("cart_items").document(cartItemId)
        return try {
            if (newQuantity <= 0) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1, 25).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun clearCart(): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val col = db.collection("users").document(uid).collection("cart_items")
        return try {
            val docs = col.get().await().documents
            if (docs.isNotEmpty()) {
                val batch = db.batch()
                docs.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, col.path)
            Result.failure(e)
        }
    }

    // --- Wishlist ---

    fun observeWishlist(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/wishlist"
        emitAll(
            db.collection("users").document(userId).collection("wishlist")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.productId }
                        .toSet()
                }
                .catch { error ->
                    logIfActiveUser(userId, error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun toggleWishlist(productId: String, currentlyWishlisted: Boolean): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid).collection("wishlist").document(productId)
        return try {
            if (currentlyWishlisted) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to productId,
                        "addedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Addresses ---

    fun observeAddresses(userId: String): Flow<List<Address>> = flow {
        val path = "users/$userId/addresses"
        emitAll(
            db.collection("users").document(userId).collection("addresses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Address::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.defaultAddress }
                }
                .catch { error ->
                    logIfActiveUser(userId, error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveAddress(address: Address): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val col = db.collection("users").document(uid).collection("addresses")
        val isNew = address.id.isBlank()
        val docRef = if (isNew) col.document("addr_${UUID.randomUUID().toString().take(12)}") else col.document(address.id)
        return try {
            val digitsPhone = address.phone.filter { it.isDigit() }.takeLast(10)
            require(digitsPhone.length == 10) { "Enter a valid 10-digit mobile number." }
            require(Regex("^[0-9]{6}$").matches(address.pincode.trim())) { "Enter a valid 6-digit pincode." }
            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "label" to address.label.trim().ifBlank { "Home" }.take(32),
                    "recipientName" to address.recipientName.trim().ifBlank { "Shopper" }.take(80),
                    "phone" to digitsPhone,
                    "streetLine" to address.streetLine.trim().take(200),
                    "landmark" to address.landmark?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
                    "city" to address.city.trim().ifBlank { "Ramanathapuram" }.take(80),
                    "pincode" to address.pincode.trim(),
                    "latitude" to address.latitude.coerceIn(-90.0, 90.0),
                    "longitude" to address.longitude.coerceIn(-180.0, 180.0),
                    "defaultAddress" to address.defaultAddress,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "label" to address.label.trim().ifBlank { "Home" }.take(32),
                    "recipientName" to address.recipientName.trim().ifBlank { "Shopper" }.take(80),
                    "phone" to digitsPhone,
                    "streetLine" to address.streetLine.trim().take(200),
                    "city" to address.city.trim().ifBlank { "Ramanathapuram" }.take(80),
                    "pincode" to address.pincode.trim(),
                    "latitude" to address.latitude.coerceIn(-90.0, 90.0),
                    "longitude" to address.longitude.coerceIn(-180.0, 180.0),
                    "defaultAddress" to address.defaultAddress,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                address.landmark?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["landmark"] = it.take(120) }
                docRef.update(updates).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid).collection("addresses").document(addressId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Orders (Top-level with strict whereEqualTo("userId", uid)) ---

    fun observeOrders(userId: String): Flow<List<Order>> = flow {
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveUser(userId, error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun placeOrder(
        cartItems: List<CartItem>,
        pricing: CartPriceBreakdown,
        addressSummary: String,
        pincode: String,
        deliverySlot: String,
        paymentMethod: PaymentMethod,
        idempotencyKey: String
    ): Result<Order> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val orderDocId = sanitizeDocId(idempotencyKey)
        val docRef = db.collection("orders").document(orderDocId)
        return try {
            require(cartItems.isNotEmpty()) { "Cart is empty." }
            if (paymentMethod == PaymentMethod.COD) {
                require(PricingEngine.isCodEligible(pricing.totalPaise)) {
                    "Cash on Delivery is limited to ₹2,000 per order."
                }
            }
            // Idempotency guard: if order with this idempotencyKey already exists, return it
            val existing = docRef.get().await()
            if (existing.exists()) {
                val existingOrder = existing.toObject(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existingOrder != null) return Result.success(existingOrder)
            }

            val orderNumber = "SWT-${(100000..999999).random()}"
            val paymentStatus = if (paymentMethod == PaymentMethod.COD) "COD_PENDING" else "PAID"
            val itemMaps = cartItems.map { item ->
                mapOf(
                    "productId" to item.productId,
                    "variantSku" to item.variantSku,
                    "variantLabel" to item.variantLabel,
                    "nameEn" to item.productNameEn,
                    "nameTa" to item.productNameTa,
                    "quantity" to item.quantity,
                    "unitPricePaise" to item.unitPricePaise,
                    "mrpPaise" to item.mrpPaise,
                    "gstPercent" to item.gstPercent,
                    "hsnCode" to item.hsnCode,
                    "imageKey" to item.imageKey
                )
            }

            val payload = mapOf(
                "userId" to uid,
                "idempotencyKey" to idempotencyKey.take(128),
                "orderNumber" to orderNumber,
                "items" to itemMaps,
                "subtotalPaise" to pricing.subtotalPaise,
                "discountPaise" to pricing.couponDiscountPaise,
                "couponCode" to pricing.couponAppliedCode.take(32),
                "gstPaise" to pricing.gstPaise,
                "deliveryFeePaise" to pricing.deliveryFeePaise,
                "totalPaise" to pricing.totalPaise,
                "deliverySlot" to deliverySlot.take(80),
                "addressSummary" to addressSummary.take(320),
                "pincode" to pincode.trim().take(6),
                "paymentMethod" to paymentMethod.wireName,
                "paymentStatus" to paymentStatus,
                "orderStatus" to OrderStatus.PLACED.wireName,
                "refundStatus" to "NONE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Write order placed notification & clear cart
            val notifRef = db.collection("users").document(uid)
                .collection("notifications").document("notif_${orderDocId.take(24)}")
            notifRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to "Order $orderNumber Placed",
                    "body" to "Your fresh Ramanathapuram order (${com.example.domain.InrMoneyFormatter.format(pricing.totalPaise)}) is scheduled for $deliverySlot.",
                    "category" to "ORDER",
                    "readFlag" to false,
                    "orderId" to orderDocId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            clearCart()

            val created = Order(
                id = orderDocId,
                userId = uid,
                idempotencyKey = idempotencyKey,
                orderNumber = orderNumber,
                items = cartItems.map {
                    OrderItemSnapshot(
                        productId = it.productId,
                        variantSku = it.variantSku,
                        variantLabel = it.variantLabel,
                        nameEn = it.productNameEn,
                        nameTa = it.productNameTa,
                        quantity = it.quantity,
                        unitPricePaise = it.unitPricePaise,
                        mrpPaise = it.mrpPaise,
                        gstPercent = it.gstPercent,
                        hsnCode = it.hsnCode,
                        imageKey = it.imageKey
                    )
                },
                subtotalPaise = pricing.subtotalPaise,
                discountPaise = pricing.couponDiscountPaise,
                couponCode = pricing.couponAppliedCode,
                gstPaise = pricing.gstPaise,
                deliveryFeePaise = pricing.deliveryFeePaise,
                totalPaise = pricing.totalPaise,
                deliverySlot = deliverySlot,
                addressSummary = addressSummary,
                pincode = pincode,
                paymentMethod = paymentMethod.wireName,
                paymentStatus = paymentStatus,
                orderStatus = OrderStatus.PLACED.wireName,
                refundStatus = "NONE"
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(order: Order, reason: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("orders").document(order.id)
        return try {
            require(order.userId == uid) { "Cannot cancel another user's order." }
            require(order.canCancel) { "Order can no longer be cancelled." }
            val wasPrepaid = order.paymentStatus == "PAID"
            val newRefundStatus = if (wasPrepaid) "INITIATED" else "NONE"
            val newPaymentStatus = if (wasPrepaid) "REFUND_INITIATED" else order.paymentStatus
            docRef.update(
                mapOf(
                    "orderStatus" to OrderStatus.CANCELLED.wireName,
                    "refundStatus" to newRefundStatus,
                    "paymentStatus" to newPaymentStatus,
                    "cancellationReason" to reason.trim().ifBlank { "Cancelled by customer" }.take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val notifRef = db.collection("users").document(uid)
                .collection("notifications").document("notif_cancel_${order.id.take(18)}")
            notifRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to "Order ${order.orderNumber} Cancelled",
                    "body" to if (wasPrepaid) "Refund initiated to your original payment method (3–5 business days)." else "Order cancelled successfully.",
                    "category" to "ORDER",
                    "readFlag" to false,
                    "orderId" to order.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Reviews ---

    fun observeReviews(productId: String): Flow<List<ProductReview>> = flow {
        val path = "product_reviews"
        emitAll(
            db.collection("product_reviews")
                .whereEqualTo("published", true)
                .whereEqualTo("productId", productId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProductReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null) {
                        handleFirestoreError(firestoreError, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun submitReview(productId: String, authorName: String, rating: Int, comment: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docId = sanitizeDocId("rev_${productId}_${uid.take(10)}_${System.currentTimeMillis() % 100000}")
        val docRef = db.collection("product_reviews").document(docId)
        return try {
            val cleanComment = comment.trim()
            require(cleanComment.length >= 2) { "Please write a short review." }
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "productId" to productId,
                    "authorName" to authorName.trim().ifBlank { "Verified Buyer" }.take(80),
                    "rating" to rating.coerceIn(1, 5).toLong(),
                    "comment" to cleanComment.take(600),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Notifications & Support Tickets ---

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveUser(userId, error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid).collection("notifications").document(notificationId)
        return try {
            docRef.update(mapOf("readFlag" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeSupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "users/$userId/support_tickets"
        emitAll(
            db.collection("users").document(userId).collection("support_tickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveUser(userId, error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun createSupportTicket(subject: String, message: String, orderId: String? = null): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid)
            .collection("support_tickets").document("tkt_${UUID.randomUUID().toString().take(12)}")
        return try {
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "subject" to subject.trim().take(120),
                "message" to message.trim().take(1000),
                "status" to "OPEN",
                "orderId" to orderId?.take(128),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- DPDP 2023 User Data Erasure Request ---

    suspend fun deleteUserAccountData(): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userDoc = db.collection("users").document(uid)
        return try {
            listOf("cart_items", "wishlist", "addresses", "notifications").forEach { sub ->
                val docs = userDoc.collection(sub).get().await().documents
                if (docs.isNotEmpty()) {
                    val batch = db.batch()
                    docs.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            userDoc.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, userDoc.path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_${System.currentTimeMillis()}" }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun logIfActiveUser(userId: String, error: Throwable, op: OperationType, path: String) {
        val firestoreError = unwrapFirestoreError(error)
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
