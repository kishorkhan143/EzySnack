package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.CmsBanner
import com.example.domain.InrMoneyFormatter
import com.example.domain.Product
import com.example.domain.ProductCategory
import com.example.ui.components.ArrowCircleChip
import com.example.ui.components.DiscountBadgePill
import com.example.ui.components.ProductArtwork
import com.example.ui.components.SweetySearchBarButton
import com.example.ui.components.SweetyTopHeader
import com.example.ui.components.SweetyTrustStrip
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.i18n.featuredSectionTitle
import com.example.ui.theme.GoldMid
import com.example.ui.theme.LocalSweetyTokens
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    areaLabel: String,
    cartCount: Int,
    wishlistIds: Set<String>,
    language: AppLanguage,
    themeMode: AppThemeMode,
    banners: List<CmsBanner>,
    products: List<Product>,
    onLocationClick: () -> Unit,
    onWishlistClick: () -> Unit,
    onCartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onVoiceSearchClick: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onCategoryClick: (ProductCategory) -> Unit,
    onProductClick: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onViewAllDeals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    // Match each theme's reference featured 4-card collection while giving full catalog access via See All
    val featuredProducts = remember(products, themeMode) {
        val exact = products.filter { it.featuredInTheme == themeMode }
        if (exact.size >= 4) exact.take(4) else products.take(4)
    }

    val orderedBanners = remember(banners, themeMode) {
        val preferred = banners.firstOrNull { it.themeHint == themeMode }
        if (preferred != null) listOf(preferred) + banners.filterNot { it.id == preferred.id }
        else banners
    }

    val dealProducts = remember(products) {
        products.filter { it.lowestPriceDeal || it.discountPercent >= 10 }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header: Deliver to Ramanathapuram ▾ | Wishlist | View Cart (badge)
            item(key = "header") {
                SweetyTopHeader(
                    areaLabel = areaLabel,
                    cartCount = cartCount,
                    hasWishlistItems = wishlistIds.isNotEmpty(),
                    onLocationClick = onLocationClick,
                    onWishlistClick = onWishlistClick,
                    onCartClick = onCartClick
                )
            }

            // 2. Search Bar
            item(key = "search") {
                SweetySearchBarButton(
                    onSearchClick = onSearchClick,
                    onVoiceSearchClick = onVoiceSearchClick
                )
            }

            // 3. Category Quick Tiles (Horizontal row of 3: Fresh Dairy, Import Snacks, Luxe Sweets)
            item(key = "quick_tiles") {
                CategoryQuickTilesRow(
                    language = language,
                    themeMode = themeMode,
                    onCategoryClick = onCategoryClick
                )
            }

            // 4. Auto-advancing CMS Hero Banner Carousel
            item(key = "hero_carousel") {
                HeroBannerCarousel(
                    banners = orderedBanners,
                    language = language,
                    themeMode = themeMode,
                    onShopNow = onCategoryClick
                )
            }

            // 5. Featured 2-Column Grid ("Shop by Category" / "Luxe Sweets Collection" / "Import Snacks")
            item(key = "featured_header") {
                SectionHeaderRow(
                    title = featuredSectionTitle(themeMode, strings),
                    actionLabel = strings.seeAll,
                    onActionClick = {
                        val target = when (themeMode) {
                            AppThemeMode.NATURAL_GREEN -> ProductCategory.FRESH_DAIRY
                            AppThemeMode.LUXE_GOLD -> ProductCategory.LUXE_SWEETS
                            AppThemeMode.SILVER_MONOCHROME -> ProductCategory.IMPORT_SNACKS
                        }
                        onCategoryClick(target)
                    },
                    testTag = "featured_see_all_button"
                )
            }

            item(key = "featured_grid") {
                FeaturedTwoColumnGrid(
                    products = featuredProducts,
                    language = language,
                    onProductClick = onProductClick
                )
            }

            // 6. Trust Strip (100% Pure & Natural | Traditionally Prepared | Freshly Delivered)
            item(key = "trust_strip") {
                SweetyTrustStrip()
            }

            // 7. Lowest Price Deals Carousel
            item(key = "deals_header") {
                SectionHeaderRow(
                    title = strings.lowestPriceDeals,
                    actionLabel = strings.viewAll,
                    onActionClick = onViewAllDeals,
                    testTag = "deals_view_all_button"
                )
            }

            item(key = "deals_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(dealProducts, key = { it.id }) { product ->
                        DealProductCard(
                            product = product,
                            language = language,
                            onProductClick = { onProductClick(product.id) },
                            onQuickAdd = { onQuickAdd(product) }
                        )
                    }
                }
            }

            // 8. Live 3-Theme Switcher Strip (Convenient storefront mood switch)
            item(key = "theme_switcher_strip") {
                QuickThemeStrip(
                    selectedTheme = themeMode,
                    onSelectTheme = onSelectTheme
                )
            }
        }
    }
}

@Composable
private fun CategoryQuickTilesRow(
    language: AppLanguage,
    themeMode: AppThemeMode,
    onCategoryClick: (ProductCategory) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val tiles = listOf(
        Triple(ProductCategory.FRESH_DAIRY, "matka_curd", tokens.dairyTileBg),
        Triple(ProductCategory.IMPORT_SNACKS, "import_snacks", tokens.snacksTileBg),
        Triple(ProductCategory.LUXE_SWEETS, "luxe_mithai", tokens.sweetsTileBg)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        tiles.forEach { (category, imgKey, bgColor) ->
            val highlighted = (themeMode == AppThemeMode.LUXE_GOLD && category == ProductCategory.LUXE_SWEETS) ||
                (themeMode == AppThemeMode.SILVER_MONOCHROME && category == ProductCategory.IMPORT_SNACKS) ||
                (themeMode == AppThemeMode.NATURAL_GREEN && category == ProductCategory.FRESH_DAIRY)

            Surface(
                onClick = { onCategoryClick(category) },
                shape = RoundedCornerShape(18.dp),
                color = bgColor,
                border = BorderStroke(
                    width = if (highlighted) 1.5.dp else 1.dp,
                    color = if (highlighted) tokens.activeQuickTileBorder else tokens.cardBorder
                ),
                shadowElevation = if (tokens.isDark) 0.dp else 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp)
                    .testTag("quick_tile_${category.id}")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 7.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductArtwork(
                            imageKey = imgKey,
                            contentDescription = category.titleEn,
                            monochromeSilverFilter = themeMode == AppThemeMode.SILVER_MONOCHROME && category == ProductCategory.FRESH_DAIRY,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.TAMIL) category.shortTitleTa else category.shortTitleEn,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 14.sp
                            ),
                            color = tokens.bodyColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .align(Alignment.Top)
                                .padding(top = 4.dp)
                        )
                    }
                    ArrowCircleChip(
                        size = 24.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCarousel(
    banners: List<CmsBanner>,
    language: AppLanguage,
    themeMode: AppThemeMode,
    onShopNow: (ProductCategory) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        while (banners.size > 1) {
            delay(4800L)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { index ->
            val banner = banners[index]
            Surface(
                onClick = { onShopNow(banner.targetCategory) },
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = if (tokens.isDark) 1.dp else 0.5.dp,
                    color = tokens.cardBorder
                ),
                shadowElevation = if (tokens.isDark) 4.dp else 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .testTag("hero_banner_card_$index")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProductArtwork(
                        imageKey = banner.imageKey,
                        contentDescription = banner.headlineEn,
                        monochromeSilverFilter = themeMode == AppThemeMode.SILVER_MONOCHROME,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Left-to-right theme-matched scrim ensuring AA contrast on headline text
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(tokens.heroScrimBrush)
                    )

                    // Decorative gold-line leaf strokes in Luxe Gold theme
                    if (themeMode == AppThemeMode.LUXE_GOLD) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(
                                color = GoldMid.copy(alpha = 0.35f),
                                start = Offset(14.dp.toPx(), size.height - 8.dp.toPx()),
                                end = Offset(110.dp.toPx(), size.height - 46.dp.toPx()),
                                strokeWidth = stroke.width
                            )
                            drawCircle(
                                color = GoldMid.copy(alpha = 0.20f),
                                radius = 48.dp.toPx(),
                                center = Offset(size.width - 18.dp.toPx(), 18.dp.toPx()),
                                style = stroke
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.68f)) {
                            Text(
                                text = if (language == AppLanguage.TAMIL) banner.kickerTa else banner.kickerEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = tokens.heroKickerColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (language == AppLanguage.TAMIL) banner.headlineTa else banner.headlineEn,
                                style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 26.sp),
                                color = tokens.heroHeadlineColor,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Eco,
                                    contentDescription = null,
                                    tint = tokens.trustIconTint,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (language == AppLanguage.TAMIL) banner.taglineTa else banner.taglineEn,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = tokens.heroTaglineColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = { onShopNow(banner.targetCategory) },
                            shape = RoundedCornerShape(50),
                            color = tokens.heroCtaBg,
                            border = BorderStroke(1.dp, tokens.heroCtaBorder),
                            modifier = Modifier.testTag("hero_shop_now_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.TAMIL) banner.ctaTa else banner.ctaEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tokens.heroCtaContent
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = tokens.heroCtaContent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pagination dots centered along bottom of hero card
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(banners.size) { i ->
                val selected = pagerState.currentPage == i
                Box(
                    modifier = Modifier
                        .size(if (selected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (selected) tokens.dotActive else tokens.dotInactive)
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    testTag: String
) {
    val tokens = LocalSweetyTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = tokens.headingColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = tokens.bodyColor,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onActionClick)
                .minimumInteractiveComponentSize()
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag(testTag)
        )
    }
}

@Composable
private fun FeaturedTwoColumnGrid(
    products: List<Product>,
    language: AppLanguage,
    onProductClick: (String) -> Unit
) {
    val rows = products.chunked(2)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { product ->
                    FeaturedProductTile(
                        product = product,
                        language = language,
                        onClick = { onProductClick(product.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FeaturedProductTile(
    product: Product,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = tokens.surfaceCard,
        border = BorderStroke(tokens.cardBorderWidth, tokens.cardBorder),
        shadowElevation = if (tokens.isDark) 0.dp else 2.dp,
        modifier = modifier
            .height(148.dp)
            .testTag("featured_product_${product.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProductArtwork(
                        imageKey = product.imageKey,
                        contentDescription = product.displayName(language),
                        modifier = Modifier
                            .size(width = 104.dp, height = 82.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    ArrowCircleChip(size = 28.dp)
                }

                Column {
                    Text(
                        text = product.displayName(language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.bodyColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${InrMoneyFormatter.format(product.defaultVariant.pricePaise)} • ${product.defaultVariant.weightLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedTextColor,
                        maxLines = 1
                    )
                }
            }

            if (product.discountPercent > 0) {
                DiscountBadgePill(
                    discountPercent = product.discountPercent,
                    modifier = Modifier
                        .align(if (tokens.discountTopLeftStyle) Alignment.TopStart else Alignment.TopEnd)
                        .padding(
                            top = if (tokens.discountTopLeftStyle) 0.dp else 8.dp,
                            end = if (tokens.discountTopLeftStyle) 0.dp else 8.dp
                        )
                )
            }
        }
    }
}

@Composable
private fun DealProductCard(
    product: Product,
    language: AppLanguage,
    onProductClick: () -> Unit,
    onQuickAdd: () -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val variant = product.defaultVariant

    Surface(
        onClick = onProductClick,
        shape = RoundedCornerShape(18.dp),
        color = tokens.surfaceCard,
        border = BorderStroke(1.dp, tokens.cardBorder),
        shadowElevation = if (tokens.isDark) 0.dp else 2.dp,
        modifier = Modifier
            .width(172.dp)
            .testTag("deal_card_${product.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box {
                ProductArtwork(
                    imageKey = product.imageKey,
                    contentDescription = product.displayName(language),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                if (product.discountPercent > 0) {
                    DiscountBadgePill(
                        discountPercent = product.discountPercent,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = product.displayName(language),
                style = MaterialTheme.typography.titleSmall,
                color = tokens.bodyColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = variant.weightLabel,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.mutedTextColor,
                maxLines = 1
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = InrMoneyFormatter.format(variant.pricePaise),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = tokens.headingColor
                    )
                    if (variant.mrpPaise > variant.pricePaise) {
                        Text(
                            text = InrMoneyFormatter.format(variant.mrpPaise),
                            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = tokens.mutedTextColor
                        )
                    }
                }

                Surface(
                    onClick = onQuickAdd,
                    shape = CircleShape,
                    color = tokens.accentSolid,
                    modifier = Modifier
                        .size(36.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("quick_add_${product.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add ${product.nameEn} to cart",
                            tint = tokens.onAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickThemeStrip(
    selectedTheme: AppThemeMode,
    onSelectTheme: (AppThemeMode) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = tokens.surfaceCard,
        border = BorderStroke(1.dp, tokens.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = tokens.headingColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Storefront Theme Preview",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.headingColor
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    AppThemeMode.NATURAL_GREEN to "Natural Green",
                    AppThemeMode.LUXE_GOLD to "Luxe Gold",
                    AppThemeMode.SILVER_MONOCHROME to "Silver Dark"
                ).forEach { (mode, label) ->
                    val active = selectedTheme == mode
                    Surface(
                        onClick = { onSelectTheme(mode) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) tokens.accentSolid else tokens.surfaceElevated,
                        border = BorderStroke(1.dp, if (active) tokens.accentSolid else tokens.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("home_theme_${mode.wireName.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) tokens.onAccent else tokens.bodyColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
