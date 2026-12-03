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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.RamanathapuramCatalogSeed
import com.example.domain.AppLanguage
import com.example.domain.FreshnessGuard
import com.example.domain.InrMoneyFormatter
import com.example.domain.Product
import com.example.domain.ProductReview
import com.example.domain.ProductVariant
import com.example.ui.components.DiscountBadgePill
import com.example.ui.components.ProductArtwork
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.theme.CartBadgeRed
import com.example.ui.theme.LocalSweetyTokens

@Composable
fun ProductDetailScreen(
    product: Product,
    language: AppLanguage,
    isWishlisted: Boolean,
    reviews: List<ProductReview>,
    onBack: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: (ProductVariant, Int) -> Unit,
    onSubmitReview: (Int, String) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    var selectedVariant by remember(product.id) { mutableStateOf(product.defaultVariant) }
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var showReviewDialog by remember { mutableStateOf(false) }

    val isExpired = FreshnessGuard.isExpired(product.expiryDateIso, RamanathapuramCatalogSeed.TODAY_ISO)
    val purchasable = FreshnessGuard.isPurchasable(selectedVariant.stockQty, product.expiryDateIso, RamanathapuramCatalogSeed.TODAY_ISO)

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
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Hero Photo + floating Back & Wishlist buttons
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                    ) {
                        ProductArtwork(
                            imageKey = product.imageKey,
                            contentDescription = product.displayName(language),
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = tokens.surfaceCard.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("pdp_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                                }
                            }
                            Surface(
                                onClick = onToggleWishlist,
                                shape = CircleShape,
                                color = tokens.surfaceCard.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("pdp_wishlist_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Toggle Wishlist",
                                        tint = if (isWishlisted) CartBadgeRed else tokens.bodyColor
                                    )
                                }
                            }
                        }
                        if (product.discountPercent > 0) {
                            DiscountBadgePill(
                                discountPercent = product.discountPercent,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            )
                        }
                    }
                }

                // Title, Price & Variant Picker
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.displayName(language),
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.headingColor,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = tokens.trustStripBg,
                                border = BorderStroke(1.dp, tokens.trustStripBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${product.ratingAvg}", style = MaterialTheme.typography.labelMedium, color = tokens.bodyColor)
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = product.displaySubtitle(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.mutedTextColor
                        )

                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = InrMoneyFormatter.format(selectedVariant.pricePaise),
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.headingColor
                            )
                            if (selectedVariant.mrpPaise > selectedVariant.pricePaise) {
                                Text(
                                    text = InrMoneyFormatter.format(selectedVariant.mrpPaise),
                                    style = MaterialTheme.typography.bodyLarge.copy(textDecoration = TextDecoration.LineThrough),
                                    color = tokens.mutedTextColor
                                )
                            }
                            Text(
                                text = "Incl. ${product.gstPercent}% GST (HSN ${product.hsnCode})",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedTextColor
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("Select Pack Size", style = MaterialTheme.typography.titleSmall, color = tokens.bodyColor)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(product.variants, key = { it.sku }) { variant ->
                                val selected = variant.sku == selectedVariant.sku
                                Surface(
                                    onClick = { selectedVariant = variant },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) tokens.accentSolid else tokens.surfaceCard,
                                    border = BorderStroke(1.dp, if (selected) tokens.accentSolid else tokens.cardBorder),
                                    modifier = Modifier.testTag("variant_${variant.sku}")
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        Text(
                                            text = variant.weightLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) tokens.onAccent else tokens.bodyColor
                                        )
                                        Text(
                                            text = InrMoneyFormatter.format(variant.pricePaise),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) tokens.onAccent.copy(alpha = 0.85f) else tokens.mutedTextColor
                                        )
                                    }
                                }
                            }
                        }

                        if (isExpired) {
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.expiredStockBlocked, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = product.displayDescription(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.bodyColor
                        )
                    }
                }

                // Freshness & FSSAI Provenance Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = tokens.trustIconTint, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.freshnessAndFssai, style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                            }
                            InfoRow(strings.packedOn, product.packedDateIso)
                            InfoRow(strings.bestBefore, product.expiryDateIso)
                            InfoRow("Shelf Life", if (language == AppLanguage.TAMIL) product.shelfLifeTa else product.shelfLifeEn)
                            InfoRow(strings.batchCode, product.batchNumber)
                            InfoRow(strings.fssaiLicense, product.fssaiLicense)
                            InfoRow("HSN / GST", "${product.hsnCode} (${product.gstPercent}% GST)")
                        }
                    }
                }

                // Nutrition Facts Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = tokens.trustIconTint, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.nutritionPer100g, style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                            }
                            InfoRow("Energy", "${product.nutrition.energyKcal} kcal")
                            InfoRow("Protein", product.nutrition.proteinGrams)
                            InfoRow("Carbohydrates", product.nutrition.carbsGrams)
                            InfoRow("Total Fat", product.nutrition.fatGrams)
                            InfoRow("Added / Natural Sugars", product.nutrition.sugarGrams)
                        }
                    }
                }

                // Reviews Section
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${strings.customerReviews} (${reviews.size})", style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                            OutlinedButton(
                                onClick = { showReviewDialog = true },
                                modifier = Modifier.testTag("pdp_write_review_button")
                            ) {
                                Text(strings.writeReview)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (reviews.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = tokens.surfaceCard,
                                border = BorderStroke(1.dp, tokens.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Be the first Ramanathapuram customer to review this fresh batch!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.mutedTextColor,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                reviews.forEach { review ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = tokens.surfaceCard,
                                        border = BorderStroke(1.dp, tokens.cardBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(review.authorName, style = MaterialTheme.typography.titleSmall, color = tokens.bodyColor)
                                                Text("★ ${review.rating}/5", style = MaterialTheme.typography.labelMedium, color = tokens.headingColor)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(review.comment, style = MaterialTheme.typography.bodyMedium, color = tokens.mutedTextColor)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Add-to-Cart Bar with Quantity Stepper
            Surface(
                color = tokens.bottomBarBg,
                border = BorderStroke(1.dp, tokens.bottomBarBorder),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.surfaceElevated,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier.testTag("pdp_qty_minus")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = tokens.bodyColor)
                            }
                            Text(
                                text = quantity.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.bodyColor,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { if (quantity < 10) quantity++ },
                                modifier = Modifier.testTag("pdp_qty_plus")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = tokens.bodyColor)
                            }
                        }
                    }

                    Button(
                        onClick = { onAddToCart(selectedVariant, quantity) },
                        enabled = purchasable,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentSolid,
                            contentColor = tokens.onAccent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("pdp_add_to_cart_button")
                    ) {
                        val lineTotal = InrMoneyFormatter.format(selectedVariant.pricePaise * quantity.toLong())
                        Text(
                            text = if (purchasable) "${strings.addToCart} • $lineTotal" else strings.outOfStock,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

    if (showReviewDialog) {
        WriteReviewDialog(
            onDismiss = { showReviewDialog = false },
            onSubmit = { rating, comment ->
                onSubmitReview(rating, comment)
                showReviewDialog = false
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val tokens = LocalSweetyTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = tokens.bodyColor)
    }
}

@Composable
private fun WriteReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate this product") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "$star stars",
                                tint = if (star <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Share freshness & taste feedback") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, comment) },
                enabled = comment.trim().length >= 2
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
