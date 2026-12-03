package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.i18n.stringsFor

@Immutable
data class SweetyDesignTokens(
    val themeMode: AppThemeMode,
    val isDark: Boolean,
    val screenBackgroundBrush: Brush,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val cardBorder: Color,
    val cardBorderWidth: Dp,
    val dairyTileBg: Color,
    val snacksTileBg: Color,
    val sweetsTileBg: Color,
    val activeQuickTileBorder: Color,
    val accentSolid: Color,
    val accentGradient: Brush,
    val onAccent: Color,
    val headingColor: Color,
    val bodyColor: Color,
    val mutedTextColor: Color,
    val viewCartBg: Color,
    val viewCartContent: Color,
    val viewCartBorder: Color,
    val searchBarBg: Color,
    val searchBarBorder: Color,
    val arrowChipBrush: Brush,
    val arrowChipIcon: Color,
    val discountBadgeBg: Color,
    val discountBadgeContent: Color,
    val discountTopLeftStyle: Boolean,
    val trustStripBg: Color,
    val trustStripBorder: Color,
    val trustIconTint: Color,
    val bottomBarBg: Color,
    val bottomBarBorder: Color,
    val activeTabPillBrush: Brush,
    val activeTabIconTint: Color,
    val activeTabLabelTint: Color,
    val inactiveTabTint: Color,
    val heroCtaBg: Color,
    val heroCtaContent: Color,
    val heroCtaBorder: Color,
    val heroHeadlineColor: Color,
    val heroKickerColor: Color,
    val heroTaglineColor: Color,
    val heroScrimBrush: Brush,
    val dotActive: Color,
    val dotInactive: Color
)

private val NaturalGreenTokens = SweetyDesignTokens(
    themeMode = AppThemeMode.NATURAL_GREEN,
    isDark = false,
    screenBackgroundBrush = Brush.verticalGradient(listOf(NaturalBg, Color(0xFFF6F3EB))),
    surfaceCard = NaturalSurface,
    surfaceElevated = Color(0xFFF3F6F1),
    cardBorder = NaturalOutline,
    cardBorderWidth = 1.dp,
    dairyTileBg = NaturalMintSoft,
    snacksTileBg = NaturalAmberSoft,
    sweetsTileBg = NaturalAmberTint,
    activeQuickTileBorder = NaturalMintBorder,
    accentSolid = NaturalForestGreen,
    accentGradient = Brush.horizontalGradient(listOf(NaturalForestGreen, NaturalForestDark)),
    onAccent = Color.White,
    headingColor = NaturalForestGreen,
    bodyColor = NaturalInk,
    mutedTextColor = NaturalMuted,
    viewCartBg = NaturalForestGreen,
    viewCartContent = Color.White,
    viewCartBorder = NaturalForestGreen,
    searchBarBg = Color.White,
    searchBarBorder = NaturalOutline,
    arrowChipBrush = Brush.linearGradient(listOf(NaturalMintSoft, NaturalMintPill)),
    arrowChipIcon = NaturalForestGreen,
    discountBadgeBg = NaturalDiscountRed,
    discountBadgeContent = Color.White,
    discountTopLeftStyle = false,
    trustStripBg = NaturalMintSoft,
    trustStripBorder = NaturalMintBorder,
    trustIconTint = NaturalForestGreen,
    bottomBarBg = Color.White,
    bottomBarBorder = NaturalOutline,
    activeTabPillBrush = Brush.horizontalGradient(listOf(NaturalMintPill, NaturalMintSoft)),
    activeTabIconTint = NaturalForestGreen,
    activeTabLabelTint = NaturalForestGreen,
    inactiveTabTint = NaturalMuted,
    heroCtaBg = NaturalForestGreen,
    heroCtaContent = Color.White,
    heroCtaBorder = NaturalForestGreen,
    heroHeadlineColor = NaturalForestDark,
    heroKickerColor = NaturalForestGreen,
    heroTaglineColor = NaturalInk,
    heroScrimBrush = Brush.horizontalGradient(
        0.0f to Color(0xF2EEF7FC),
        0.52f to Color(0xD8F1F8E9),
        0.78f to Color(0x40F1F8E9),
        1.0f to Color.Transparent
    ),
    dotActive = NaturalForestGreen,
    dotInactive = Color(0x88FFFFFF)
)

private val LuxeGoldTokens = SweetyDesignTokens(
    themeMode = AppThemeMode.LUXE_GOLD,
    isDark = true,
    screenBackgroundBrush = Brush.verticalGradient(listOf(Color(0xFF0E0E11), GoldBg)),
    surfaceCard = GoldSurface,
    surfaceElevated = GoldSurfaceElevated,
    cardBorder = GoldBorder,
    cardBorderWidth = 1.dp,
    dairyTileBg = Color(0xFF151519),
    snacksTileBg = Color(0xFF17161B),
    sweetsTileBg = Color(0xFF1A1710),
    activeQuickTileBorder = GoldMid,
    accentSolid = GoldMid,
    accentGradient = Brush.horizontalGradient(listOf(GoldDeep, GoldLight, GoldMid)),
    onAccent = GoldOnMetallic,
    headingColor = GoldHeading,
    bodyColor = GoldInk,
    mutedTextColor = GoldMuted,
    viewCartBg = Color(0xFF161410),
    viewCartContent = GoldLight,
    viewCartBorder = GoldBorder,
    searchBarBg = Color(0xFF131317),
    searchBarBorder = GoldBorder,
    arrowChipBrush = Brush.linearGradient(listOf(GoldLight, GoldMid, GoldDeep)),
    arrowChipIcon = GoldOnMetallic,
    discountBadgeBg = GoldMid,
    discountBadgeContent = GoldOnMetallic,
    discountTopLeftStyle = true,
    trustStripBg = Color(0xFF141310),
    trustStripBorder = GoldBorder,
    trustIconTint = GoldLight,
    bottomBarBg = Color(0xFF121215),
    bottomBarBorder = GoldBorder,
    activeTabPillBrush = Brush.horizontalGradient(listOf(GoldDeep, GoldLight, GoldMid)),
    activeTabIconTint = GoldOnMetallic,
    activeTabLabelTint = GoldLight,
    inactiveTabTint = GoldMuted,
    heroCtaBg = Color(0xCC0D0C0A),
    heroCtaContent = GoldLight,
    heroCtaBorder = GoldMid,
    heroHeadlineColor = GoldHeading,
    heroKickerColor = GoldLight,
    heroTaglineColor = GoldInk,
    heroScrimBrush = Brush.horizontalGradient(
        0.0f to Color(0xFA0B0B0D),
        0.55f to Color(0xDD0B0B0D),
        0.80f to Color(0x550B0B0D),
        1.0f to Color.Transparent
    ),
    dotActive = GoldLight,
    dotInactive = Color(0x66B7AF9C)
)

private val SilverMonochromeTokens = SweetyDesignTokens(
    themeMode = AppThemeMode.SILVER_MONOCHROME,
    isDark = true,
    screenBackgroundBrush = Brush.verticalGradient(listOf(SilverBgTop, SilverBgBottom)),
    surfaceCard = SilverSurface,
    surfaceElevated = SilverSurfaceElevated,
    cardBorder = SilverBorder,
    cardBorderWidth = 1.dp,
    dairyTileBg = Color(0xFF191C21),
    snacksTileBg = Color(0xFF20242B),
    sweetsTileBg = Color(0xFF191C21),
    activeQuickTileBorder = SilverBorderHighlight,
    accentSolid = SilverLight,
    accentGradient = Brush.horizontalGradient(listOf(SilverDark, SilverLight, SilverMid)),
    onAccent = SilverOnMetallic,
    headingColor = SilverLight,
    bodyColor = SilverInk,
    mutedTextColor = SilverMuted,
    viewCartBg = Color(0xFF181B20),
    viewCartContent = SilverLight,
    viewCartBorder = SilverBorderHighlight,
    searchBarBg = Color(0xFF15181C),
    searchBarBorder = SilverBorder,
    arrowChipBrush = Brush.linearGradient(listOf(SilverLight, SilverMid, SilverDark)),
    arrowChipIcon = SilverOnMetallic,
    discountBadgeBg = SilverLight,
    discountBadgeContent = SilverOnMetallic,
    discountTopLeftStyle = false,
    trustStripBg = Color(0xFF171A1F),
    trustStripBorder = SilverBorder,
    trustIconTint = SilverLight,
    bottomBarBg = Color(0xFF13161A),
    bottomBarBorder = SilverBorder,
    activeTabPillBrush = Brush.horizontalGradient(listOf(SilverDark, SilverLight, SilverMid)),
    activeTabIconTint = SilverOnMetallic,
    activeTabLabelTint = SilverLight,
    inactiveTabTint = SilverMuted,
    heroCtaBg = Color(0xCC101216),
    heroCtaContent = SilverLight,
    heroCtaBorder = SilverBorderHighlight,
    heroHeadlineColor = SilverLight,
    heroKickerColor = SilverMid,
    heroTaglineColor = SilverInk,
    heroScrimBrush = Brush.horizontalGradient(
        0.0f to Color(0xF5111317),
        0.55f to Color(0xD814171C),
        0.80f to Color(0x5514171C),
        1.0f to Color.Transparent
    ),
    dotActive = SilverLight,
    dotInactive = Color(0x66A2ABB6)
)

fun tokensFor(themeMode: AppThemeMode): SweetyDesignTokens = when (themeMode) {
    AppThemeMode.NATURAL_GREEN -> NaturalGreenTokens
    AppThemeMode.LUXE_GOLD -> LuxeGoldTokens
    AppThemeMode.SILVER_MONOCHROME -> SilverMonochromeTokens
}

val LocalSweetyTokens = staticCompositionLocalOf { NaturalGreenTokens }

private val NaturalColorScheme = lightColorScheme(
    primary = NaturalForestGreen,
    onPrimary = Color.White,
    primaryContainer = NaturalMintSoft,
    onPrimaryContainer = NaturalForestDark,
    secondary = Color(0xFFB26A00),
    onSecondary = Color.White,
    secondaryContainer = NaturalAmberSoft,
    onSecondaryContainer = Color(0xFF4E2A00),
    background = NaturalBg,
    onBackground = NaturalInk,
    surface = NaturalSurface,
    onSurface = NaturalInk,
    surfaceVariant = Color(0xFFF1EFE8),
    onSurfaceVariant = NaturalMuted,
    outline = NaturalOutline,
    error = NaturalDiscountRed,
    onError = Color.White
)

private val LuxeGoldColorScheme = darkColorScheme(
    primary = GoldMid,
    onPrimary = GoldOnMetallic,
    primaryContainer = Color(0xFF2B2412),
    onPrimaryContainer = GoldLight,
    secondary = GoldHeading,
    onSecondary = GoldOnMetallic,
    secondaryContainer = GoldSurfaceElevated,
    onSecondaryContainer = GoldInk,
    background = GoldBg,
    onBackground = GoldInk,
    surface = GoldSurface,
    onSurface = GoldInk,
    surfaceVariant = GoldSurfaceElevated,
    onSurfaceVariant = GoldMuted,
    outline = GoldBorder,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0606)
)

private val SilverMonochromeColorScheme = darkColorScheme(
    primary = SilverLight,
    onPrimary = SilverOnMetallic,
    primaryContainer = SilverSurfaceElevated,
    onPrimaryContainer = SilverLight,
    secondary = SilverMid,
    onSecondary = SilverOnMetallic,
    secondaryContainer = SilverSurface,
    onSecondaryContainer = SilverInk,
    background = SilverBgBottom,
    onBackground = SilverInk,
    surface = SilverSurface,
    onSurface = SilverInk,
    surfaceVariant = SilverSurfaceElevated,
    onSurfaceVariant = SilverMuted,
    outline = SilverBorder,
    error = Color(0xFFFF7A7A),
    onError = Color(0xFF2B0606)
)

@Composable
fun SweetyTheme(
    themeMode: AppThemeMode = AppThemeMode.NATURAL_GREEN,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val tokens = tokensFor(themeMode)
    val colorScheme = when (themeMode) {
        AppThemeMode.NATURAL_GREEN -> NaturalColorScheme
        AppThemeMode.LUXE_GOLD -> LuxeGoldColorScheme
        AppThemeMode.SILVER_MONOCHROME -> SilverMonochromeColorScheme
    }
    val typography = buildSweetyTypography(language)
    val strings = stringsFor(language)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !tokens.isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !tokens.isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalSweetyTokens provides tokens,
        LocalSweetyStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
