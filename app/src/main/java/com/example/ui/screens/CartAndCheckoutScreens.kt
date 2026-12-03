package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.RamanathapuramCatalogSeed
import com.example.domain.Address
import com.example.domain.AppLanguage
import com.example.domain.CartItem
import com.example.domain.CartPriceBreakdown
import com.example.domain.InrMoneyFormatter
import com.example.domain.Order
import com.example.domain.PaymentMethod
import com.example.domain.PricingEngine
import com.example.domain.RamanathapuramServiceability
import com.example.ui.components.ProductArtwork
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.theme.LocalSweetyTokens
import com.example.ui.theme.StatusSuccess
import com.example.viewmodel.CheckoutDraft

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    breakdown: CartPriceBreakdown,
    language: AppLanguage,
    onBack: () -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onClearCoupon: () -> Unit,
    onProceedToCheckout: () -> Unit,
    onExploreStore: () -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    var couponInput by remember(breakdown.couponAppliedCode) { mutableStateOf(breakdown.couponAppliedCode) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                Text(strings.cartTitle, style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
            }

            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = tokens.mutedTextColor, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(14.dp))
                        Text(strings.emptyCartTitle, style = MaterialTheme.typography.headlineSmall, color = tokens.bodyColor)
                        Spacer(Modifier.height(6.dp))
                        Text(strings.emptyCartSubtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.mutedTextColor, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onExploreStore,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent)
                        ) {
                            Text(strings.browseCatalog)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Free delivery threshold nudge
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = tokens.trustStripBg,
                            border = BorderStroke(1.dp, tokens.trustStripBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val msg = if (breakdown.remainingForFreeDeliveryPaise <= 0L) {
                                "Unlocked FREE Ramanathapuram delivery on this order!"
                            } else {
                                "Add ${InrMoneyFormatter.format(breakdown.remainingForFreeDeliveryPaise)} more for FREE delivery"
                            }
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.headingColor,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    items(cartItems, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cart_line_${item.productId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductArtwork(
                                    imageKey = item.imageKey,
                                    contentDescription = item.displayName(language),
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.displayName(language), style = MaterialTheme.typography.titleSmall, color = tokens.bodyColor)
                                    Text("${item.variantLabel} • HSN ${item.hsnCode}", style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = InrMoneyFormatter.format(item.unitPricePaise * item.quantity),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = tokens.headingColor
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onUpdateQuantity(item.id, (item.quantity - 1L).toInt()) },
                                        modifier = Modifier.testTag("cart_minus_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (item.quantity <= 1L) Icons.Rounded.DeleteOutline else Icons.Rounded.Remove,
                                            contentDescription = "Decrease quantity",
                                            tint = tokens.bodyColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text("${item.quantity}", style = MaterialTheme.typography.titleSmall, color = tokens.bodyColor)
                                    IconButton(
                                        onClick = { onUpdateQuantity(item.id, (item.quantity + 1L).toInt()) },
                                        modifier = Modifier.testTag("cart_plus_${item.id}")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = tokens.headingColor, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Coupon box + quick chips
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.applyCoupon, style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = { couponInput = it.uppercase() },
                                        placeholder = { Text("RAMNAD15 or PONGAL50") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("coupon_input")
                                    )
                                    Button(
                                        onClick = { onApplyCoupon(couponInput) },
                                        colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                                        modifier = Modifier.testTag("apply_coupon_button")
                                    ) {
                                        Text("Apply")
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(PricingEngine.availableCoupons, key = { it.code }) { spec ->
                                        Surface(
                                            onClick = {
                                                couponInput = spec.code
                                                onApplyCoupon(spec.code)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = tokens.surfaceElevated,
                                            border = BorderStroke(1.dp, tokens.cardBorder)
                                        ) {
                                            Text(
                                                text = "${spec.code} • ${if (language == AppLanguage.TAMIL) spec.titleTa else spec.titleEn}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tokens.bodyColor,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                                if (breakdown.couponAppliedCode.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${breakdown.couponAppliedCode} applied! Saved ${InrMoneyFormatter.format(breakdown.couponDiscountPaise)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StatusSuccess
                                        )
                                        TextButton(onClick = {
                                            couponInput = ""
                                            onClearCoupon()
                                        }) { Text("Remove") }
                                    }
                                }
                                if (breakdown.couponError != null) {
                                    Text(
                                        text = breakdown.couponError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    // Price Breakdown
                    item {
                        BillSummaryCard(breakdown = breakdown)
                    }
                }

                // Bottom Proceed CTA
                Surface(
                    color = tokens.bottomBarBg,
                    border = BorderStroke(1.dp, tokens.bottomBarBorder),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(strings.grandTotal, style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                            Text(
                                text = InrMoneyFormatter.format(breakdown.totalPaise),
                                style = MaterialTheme.typography.headlineSmall,
                                color = tokens.headingColor
                            )
                        }
                        Button(
                            onClick = onProceedToCheckout,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("proceed_checkout_button")
                        ) {
                            Text(strings.checkoutCta, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BillSummaryCard(breakdown: CartPriceBreakdown) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = tokens.surfaceCard,
        border = BorderStroke(1.dp, tokens.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.orderSummary, style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
            BillRow(strings.subtotal, InrMoneyFormatter.format(breakdown.subtotalPaise))
            if (breakdown.couponDiscountPaise > 0L) {
                BillRow(
                    "${strings.couponSavings} (${breakdown.couponAppliedCode})",
                    "-${InrMoneyFormatter.format(breakdown.couponDiscountPaise)}",
                    highlight = true
                )
            }
            BillRow(strings.gstIncluded, InrMoneyFormatter.format(breakdown.gstPaise, alwaysShowPaise = true))
            BillRow(
                strings.deliveryFee,
                if (breakdown.deliveryFeePaise == 0L) strings.freeLabel else InrMoneyFormatter.format(breakdown.deliveryFeePaise),
                highlight = breakdown.deliveryFeePaise == 0L
            )
            HorizontalDivider(color = tokens.cardBorder)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.grandTotal, style = MaterialTheme.typography.titleMedium, color = tokens.bodyColor)
                Text(
                    text = InrMoneyFormatter.format(breakdown.totalPaise),
                    style = MaterialTheme.typography.titleLarge,
                    color = tokens.headingColor
                )
            }
            if (breakdown.totalSavingsPaise > 0L) {
                Text(
                    text = "You save ${InrMoneyFormatter.format(breakdown.totalSavingsPaise)} on this order",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusSuccess
                )
            }
        }
    }
}

@Composable
private fun BillRow(label: String, value: String, highlight: Boolean = false) {
    val tokens = LocalSweetyTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = tokens.mutedTextColor)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (highlight) StatusSuccess else tokens.bodyColor
        )
    }
}

@Composable
fun CheckoutScreen(
    addresses: List<Address>,
    fallbackArea: String,
    fallbackPincode: String,
    breakdown: CartPriceBreakdown,
    draft: CheckoutDraft,
    language: AppLanguage,
    onBack: () -> Unit,
    onManageAddresses: () -> Unit,
    onSelectAddress: (String) -> Unit,
    onSelectSlot: (String) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onPlaceOrder: () -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    val codAllowed = PricingEngine.isCodEligible(breakdown.totalPaise)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                Text("Checkout", style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Delivery Address Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.deliveryAddress, style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                                }
                                TextButton(onClick = onManageAddresses) { Text("Add / Change") }
                            }
                            if (addresses.isEmpty()) {
                                Text(
                                    text = "$fallbackArea, Ramanathapuram - $fallbackPincode",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.bodyColor
                                )
                                Text(
                                    text = "Serviceable Ramanathapuram district zone • Add full street address anytime",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.mutedTextColor
                                )
                            } else {
                                addresses.forEach { addr ->
                                    val selected = (draft.selectedAddressId ?: addresses.first().id) == addr.id
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = selected, onClick = { onSelectAddress(addr.id) })
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${addr.label} • ${addr.recipientName}", style = MaterialTheme.typography.titleSmall, color = tokens.bodyColor)
                                            Text(addr.shortSummary(), style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Perishable Same-Day Delivery Slots
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.deliverySlot, style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                            }
                            RamanathapuramServiceability.deliverySlots.forEach { slot ->
                                val selected = draft.selectedSlotId == slot.id
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selected, onClick = { onSelectSlot(slot.id) })
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (language == AppLanguage.TAMIL) slot.labelTa else slot.labelEn,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = tokens.bodyColor
                                        )
                                        Text(
                                            text = if (language == AppLanguage.TAMIL) slot.tagTa else slot.tagEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.headingColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Payment Methods (SAQ-A Tokenized / UPI / COD <= ₹2,000)
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(strings.paymentMethod, style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                            PaymentMethod.entries.forEach { method ->
                                val enabled = method != PaymentMethod.COD || codAllowed
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = draft.selectedPaymentMethod == method,
                                        onClick = { if (enabled) onSelectPayment(method) },
                                        enabled = enabled
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (language == AppLanguage.TAMIL) method.labelTa else method.labelEn,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (enabled) tokens.bodyColor else tokens.mutedTextColor
                                        )
                                        Text(
                                            text = if (!enabled) "Order exceeds ₹2,000 COD limit — choose UPI or Card" else method.subtitleEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (!enabled) MaterialTheme.colorScheme.error else tokens.mutedTextColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bill Summary
                item { BillSummaryCard(breakdown = breakdown) }

                if (draft.checkoutError != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = draft.checkoutError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                color = tokens.bottomBarBg,
                border = BorderStroke(1.dp, tokens.bottomBarBorder),
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = onPlaceOrder,
                    enabled = !draft.isPlacingOrder,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp)
                        .testTag("confirm_place_order_button")
                ) {
                    if (draft.isPlacingOrder) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = tokens.onAccent, strokeWidth = 2.5.dp)
                    } else {
                        Text(
                            text = "${strings.placeOrderCta} • ${InrMoneyFormatter.format(breakdown.totalPaise)}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentResultScreen(
    order: Order?,
    onTrackOrder: (String) -> Unit,
    onBackHome: () -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(tokens.trustStripBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Order Confirmed", tint = StatusSuccess, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("Order Confirmed!", style = MaterialTheme.typography.headlineMedium, color = tokens.headingColor)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Fresh from Ramanathapuram kitchen to your doorstep.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.mutedTextColor,
                textAlign = TextAlign.Center
            )

            if (order != null) {
                Spacer(Modifier.height(20.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = tokens.surfaceCard,
                    border = BorderStroke(1.dp, tokens.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("GST Tax Invoice Summary", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                        BillRow("Order Number", order.orderNumber)
                        BillRow("Payment", "${order.parsedPaymentMethod.labelEn} (${order.paymentStatus})")
                        BillRow("Delivery Slot", order.deliverySlot)
                        BillRow("GSTIN", RamanathapuramCatalogSeed.STORE_GSTIN)
                        BillRow("FSSAI License", RamanathapuramCatalogSeed.STORE_FSSAI)
                        HorizontalDivider(color = tokens.cardBorder)
                        BillRow("GST Included", InrMoneyFormatter.format(order.gstPaise, alwaysShowPaise = true))
                        BillRow("Total Paid / Due", InrMoneyFormatter.format(order.totalPaise), highlight = true)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            if (order != null) {
                Button(
                    onClick = { onTrackOrder(order.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("payment_track_order_button")
                ) {
                    Text(strings.trackOrder, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(10.dp))
            }
            OutlinedButton(
                onClick = onBackHome,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("payment_back_home_button")
            ) {
                Text("Back to Home")
            }
        }
    }
}
