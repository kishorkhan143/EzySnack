package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.InrMoneyFormatter
import com.example.domain.Product
import com.example.domain.ProductCategory
import com.example.ui.components.DiscountBadgePill
import com.example.ui.components.ProductArtwork
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.theme.CartBadgeRed
import com.example.ui.theme.LocalSweetyTokens

enum class ProductSortOption(val label: String) {
    POPULAR("Popular"),
    PRICE_LOW_HIGH("Price: Low → High"),
    PRICE_HIGH_LOW("Price: High → Low"),
    DISCOUNT("Biggest Savings")
}

@Composable
fun CategoriesScreen(
    initialCategory: ProductCategory?,
    products: List<Product>,
    wishlistIds: Set<String>,
    language: AppLanguage,
    onProductClick: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var onlyDiscounted by remember { mutableStateOf(false) }
    var onlySameDay by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(ProductSortOption.POPULAR) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val filtered = remember(products, selectedCategory, onlyDiscounted, onlySameDay, sortOption) {
        val base = products.filter { p ->
            (selectedCategory == null || p.category == selectedCategory) &&
                (!onlyDiscounted || p.discountPercent > 0) &&
                (!onlySameDay || p.sameDayEligible)
        }
        when (sortOption) {
            ProductSortOption.POPULAR -> base.sortedByDescending { it.reviewCount }
            ProductSortOption.PRICE_LOW_HIGH -> base.sortedBy { it.defaultVariant.pricePaise }
            ProductSortOption.PRICE_HIGH_LOW -> base.sortedByDescending { it.defaultVariant.pricePaise }
            ProductSortOption.DISCOUNT -> base.sortedByDescending { it.discountPercent }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Header + Sort button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.tabCategories,
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.headingColor
                )
                Box {
                    Surface(
                        onClick = { sortMenuExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier.testTag("catalog_sort_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Sort, contentDescription = "Sort", tint = tokens.headingColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(sortOption.label, style = MaterialTheme.typography.labelMedium, color = tokens.bodyColor)
                        }
                    }
                    DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                        ProductSortOption.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
                                onClick = {
                                    sortOption = opt
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(if (language == AppLanguage.TAMIL) "அனைத்தும்" else "All") }
                    )
                }
                items(ProductCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(if (language == AppLanguage.TAMIL) cat.titleTa else cat.titleEn) },
                        modifier = Modifier.testTag("cat_chip_${cat.id}")
                    )
                }
            }

            // Secondary filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = onlyDiscounted,
                    onClick = { onlyDiscounted = !onlyDiscounted },
                    label = { Text("15% & Offers") }
                )
                FilterChip(
                    selected = onlySameDay,
                    onClick = { onlySameDay = !onlySameDay },
                    label = { Text("Same-Day Fresh") }
                )
            }

            // Product listing
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { product ->
                    CatalogProductRowCard(
                        product = product,
                        language = language,
                        isWishlisted = wishlistIds.contains(product.id),
                        onClick = { onProductClick(product.id) },
                        onQuickAdd = { onQuickAdd(product) },
                        onToggleWishlist = { onToggleWishlist(product.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun CatalogProductRowCard(
    product: Product,
    language: AppLanguage,
    isWishlisted: Boolean,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit,
    onToggleWishlist: () -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    val variant = product.defaultVariant

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = tokens.surfaceCard,
        border = BorderStroke(1.dp, tokens.cardBorder),
        shadowElevation = if (tokens.isDark) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("catalog_item_${product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                ProductArtwork(
                    imageKey = product.imageKey,
                    contentDescription = product.displayName(language),
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                if (product.discountPercent > 0) {
                    DiscountBadgePill(
                        discountPercent = product.discountPercent,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.displayName(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.bodyColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onToggleWishlist,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) CartBadgeRed else tokens.mutedTextColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = product.displaySubtitle(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "${product.ratingAvg} (${product.reviewCount}) • ${variant.weightLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.mutedTextColor
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = InrMoneyFormatter.format(variant.pricePaise),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = tokens.headingColor
                        )
                        if (variant.mrpPaise > variant.pricePaise) {
                            Text(
                                text = InrMoneyFormatter.format(variant.mrpPaise),
                                style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = tokens.mutedTextColor
                            )
                        }
                    }

                    Surface(
                        onClick = onQuickAdd,
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.accentSolid,
                        modifier = Modifier.testTag("catalog_add_${product.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = tokens.onAccent, modifier = Modifier.size(16.dp))
                            Text(strings.addToCart, style = MaterialTheme.typography.labelMedium, color = tokens.onAccent)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    initialQuery: String,
    products: List<Product>,
    recentSearches: List<String>,
    wishlistIds: Set<String>,
    language: AppLanguage,
    onBack: () -> Unit,
    onVoiceSearchClick: () -> Unit,
    onRecordSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onProductClick: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }

    val results = remember(query, products) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else products.filter {
            it.nameEn.lowercase().contains(q) ||
                it.nameTa.lowercase().contains(q) ||
                it.subtitleEn.lowercase().contains(q) ||
                it.category.titleEn.lowercase().contains(q)
        }
    }

    val popularSuggestions = listOf("Cow Ghee", "Matka Curd", "Palkova", "Kaju Katli", "Badam Milk", "Mixed Nuts")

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
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                            IconButton(onClick = onVoiceSearchClick, modifier = Modifier.testTag("search_voice_button")) {
                                Icon(Icons.Rounded.Mic, contentDescription = "Voice search", tint = tokens.headingColor)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_text_field")
                )
            }

            Spacer(Modifier.height(12.dp))

            if (query.isBlank()) {
                if (recentSearches.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Searches", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                        TextButton(onClick = onClearRecentSearches) {
                            Text("Clear", color = tokens.mutedTextColor)
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSearches.forEach { recent ->
                            Surface(
                                onClick = { query = recent },
                                shape = RoundedCornerShape(50),
                                color = tokens.surfaceCard,
                                border = BorderStroke(1.dp, tokens.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = null, tint = tokens.mutedTextColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(recent, style = MaterialTheme.typography.bodySmall, color = tokens.bodyColor)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                Text("Popular in Ramanathapuram", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    popularSuggestions.forEach { term ->
                        Surface(
                            onClick = {
                                query = term
                                onRecordSearch(term)
                            },
                            shape = RoundedCornerShape(50),
                            color = tokens.trustStripBg,
                            border = BorderStroke(1.dp, tokens.trustStripBorder)
                        ) {
                            Text(
                                text = term,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.bodyColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            } else if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.mutedTextColor, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No matches for \"$query\"", style = MaterialTheme.typography.titleMedium, color = tokens.bodyColor)
                        Text("Try searching ghee, curd, palkova, ladoo, or nuts.", style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(results, key = { it.id }) { product ->
                        CatalogProductRowCard(
                            product = product,
                            language = language,
                            isWishlisted = wishlistIds.contains(product.id),
                            onClick = {
                                onRecordSearch(query)
                                onProductClick(product.id)
                            },
                            onQuickAdd = {
                                onRecordSearch(query)
                                onQuickAdd(product)
                            },
                            onToggleWishlist = { onToggleWishlist(product.id) }
                        )
                    }
                }
            }
        }
    }
}
