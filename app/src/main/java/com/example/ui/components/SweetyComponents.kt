package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppThemeMode
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.theme.CartBadgeRed
import com.example.ui.theme.LocalSweetyTokens

enum class BottomTab(val route: String) {
    HOME("home"),
    CATEGORIES("categories"),
    ORDERS("orders"),
    ACCOUNT("account")
}

fun drawableForKey(imageKey: String): Int = when (imageKey) {
    "hero_matka_curd", "matka_curd" -> R.drawable.img_hero_matka_curd
    "hero_luxe_mithai", "luxe_mithai" -> R.drawable.img_hero_luxe_mithai
    "cow_ghee" -> R.drawable.img_prod_cow_ghee
    "import_snacks" -> R.drawable.img_prod_import_snacks
    else -> R.drawable.img_prod_cow_ghee
}

@Composable
fun ProductArtwork(
    imageKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    monochromeSilverFilter: Boolean = false,
    contentScale: ContentScale = ContentScale.Crop
) {
    val filter = if (monochromeSilverFilter) {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.08f) })
    } else null

    Image(
        painter = painterResource(id = drawableForKey(imageKey)),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        colorFilter = filter
    )
}

@Composable
fun SweetyTopHeader(
    areaLabel: String,
    cartCount: Int,
    hasWishlistItems: Boolean,
    onLocationClick: () -> Unit,
    onWishlistClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Location Pill: Deliver to / Ramanathapuram ▾
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onLocationClick)
                .minimumInteractiveComponentSize()
                .padding(end = 8.dp)
                .testTag("location_selector_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = strings.deliverTo,
                tint = if (tokens.isDark) tokens.headingColor else tokens.accentSolid,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    text = strings.deliverTo,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.mutedTextColor,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = areaLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = tokens.bodyColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = tokens.bodyColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Right cluster: Wishlist heart + View Cart pill with live red badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onWishlistClick,
                shape = CircleShape,
                color = tokens.surfaceCard,
                border = BorderStroke(1.dp, tokens.cardBorder),
                shadowElevation = if (tokens.isDark) 0.dp else 2.dp,
                modifier = Modifier
                    .size(44.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("header_wishlist_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (hasWishlistItems) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.wishlistTitle,
                        tint = if (hasWishlistItems) CartBadgeRed else tokens.bodyColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(contentAlignment = Alignment.TopEnd) {
                Surface(
                    onClick = onCartClick,
                    shape = RoundedCornerShape(24.dp),
                    color = tokens.viewCartBg,
                    border = BorderStroke(1.dp, tokens.viewCartBorder),
                    shadowElevation = if (tokens.isDark) 0.dp else 3.dp,
                    modifier = Modifier
                        .height(44.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("header_view_cart_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = tokens.viewCartContent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.viewCart,
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.viewCartContent,
                            maxLines = 1
                        )
                    }
                }

                if (cartCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 3.dp, y = (-4).dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(CartBadgeRed)
                            .testTag("cart_count_badge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (cartCount > 99) "99" else cartCount.toString(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SweetySearchBarButton(
    onSearchClick: () -> Unit,
    onVoiceSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    Surface(
        onClick = onSearchClick,
        shape = RoundedCornerShape(26.dp),
        color = tokens.searchBarBg,
        border = BorderStroke(1.dp, tokens.searchBarBorder),
        shadowElevation = if (tokens.isDark) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(50.dp)
            .testTag("home_search_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = tokens.mutedTextColor,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = strings.searchPlaceholder,
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onVoiceSearchClick)
                    .semantics { contentDescription = "Voice search" }
                    .testTag("voice_search_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice search",
                    tint = tokens.headingColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ArrowCircleChip(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(tokens.arrowChipBrush),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = tokens.arrowChipIcon,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun DiscountBadgePill(
    discountPercent: Int,
    modifier: Modifier = Modifier
) {
    if (discountPercent <= 0) return
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    val label = if (tokens.discountTopLeftStyle) {
        "${strings.saveBadgePrefix}$discountPercent%"
    } else {
        "$discountPercent${strings.offBadgeSuffix}"
    }
    Box(
        modifier = modifier
            .clip(
                if (tokens.discountTopLeftStyle) {
                    RoundedCornerShape(topStart = 14.dp, bottomEnd = 12.dp)
                } else {
                    RoundedCornerShape(50)
                }
            )
            .background(tokens.discountBadgeBg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tokens.discountBadgeContent
        )
    }
}

@Composable
fun SweetyTrustStrip(modifier: Modifier = Modifier) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = tokens.trustStripBg,
        border = BorderStroke(1.dp, tokens.trustStripBorder),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TrustBadgeItem(Icons.Rounded.VerifiedUser, strings.trustPure, tokens.trustIconTint, tokens.bodyColor, Modifier.weight(1f))
            Box(
                Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(tokens.cardBorder.copy(alpha = 0.7f))
            )
            TrustBadgeItem(Icons.Rounded.Eco, strings.trustTraditional, tokens.trustIconTint, tokens.bodyColor, Modifier.weight(1f))
            Box(
                Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(tokens.cardBorder.copy(alpha = 0.7f))
            )
            TrustBadgeItem(Icons.Rounded.LocalShipping, strings.trustFresh, tokens.trustIconTint, tokens.bodyColor, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TrustBadgeItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    iconTint: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 13.sp, fontWeight = FontWeight.SemiBold),
            color = textColor,
            maxLines = 2
        )
    }
}

@Composable
fun SweetyBottomBar(
    currentTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = tokens.bottomBarBg,
            border = BorderStroke(1.dp, tokens.bottomBarBorder),
            shadowElevation = if (tokens.isDark) 8.dp else 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabs = listOf(
                    Triple(BottomTab.HOME, strings.tabHome, Icons.Rounded.Home to Icons.Outlined.Home),
                    Triple(BottomTab.CATEGORIES, strings.tabCategories, Icons.Rounded.GridView to Icons.Outlined.GridView),
                    Triple(BottomTab.ORDERS, strings.tabOrders, Icons.Rounded.ReceiptLong to Icons.Outlined.ReceiptLong),
                    Triple(BottomTab.ACCOUNT, strings.tabAccount, Icons.Rounded.Person to Icons.Outlined.PersonOutline)
                )

                tabs.forEach { (tab, label, icons) ->
                    val selected = tab == currentTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Tab) { onSelectTab(tab) }
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 2.dp)
                            .testTag("bottom_tab_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(58.dp)
                                .height(32.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .then(
                                    if (selected) Modifier.background(tokens.activeTabPillBrush)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) icons.first else icons.second,
                                contentDescription = label,
                                tint = if (selected) tokens.activeTabIconTint else tokens.inactiveTabTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) tokens.activeTabLabelTint else tokens.inactiveTabTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
