package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.data.RamanathapuramCatalogSeed
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.SweetyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SweetyRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app launcher label matches Sweety`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Sweety", context.getString(R.string.app_name))
    }

    @Test
    fun `HomeScreen renders Natural Green theme with cart badge and featured products`() {
        composeTestRule.setContent {
            SweetyTheme(themeMode = AppThemeMode.NATURAL_GREEN, language = AppLanguage.ENGLISH) {
                HomeScreen(
                    areaLabel = "Ramanathapuram",
                    cartCount = 3,
                    wishlistIds = setOf("prod_cow_ghee"),
                    language = AppLanguage.ENGLISH,
                    themeMode = AppThemeMode.NATURAL_GREEN,
                    banners = RamanathapuramCatalogSeed.banners,
                    products = RamanathapuramCatalogSeed.products,
                    onLocationClick = {},
                    onWishlistClick = {},
                    onCartClick = {},
                    onSearchClick = {},
                    onVoiceSearchClick = {},
                    onSelectTheme = {},
                    onCategoryClick = {},
                    onProductClick = {},
                    onQuickAdd = {},
                    onViewAllDeals = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("location_selector_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cart_count_badge").assertIsDisplayed()
        composeTestRule.onNodeWithText("Shop by Category").assertIsDisplayed()
    }

    @Test
    fun `HomeScreen renders Luxe Gold dark theme and Tamil localization cleanly`() {
        composeTestRule.setContent {
            SweetyTheme(themeMode = AppThemeMode.LUXE_GOLD, language = AppLanguage.TAMIL) {
                HomeScreen(
                    areaLabel = "இராமநாதபுரம்",
                    cartCount = 1,
                    wishlistIds = emptySet(),
                    language = AppLanguage.TAMIL,
                    themeMode = AppThemeMode.LUXE_GOLD,
                    banners = RamanathapuramCatalogSeed.banners,
                    products = RamanathapuramCatalogSeed.products,
                    onLocationClick = {},
                    onWishlistClick = {},
                    onCartClick = {},
                    onSearchClick = {},
                    onVoiceSearchClick = {},
                    onSelectTheme = {},
                    onCategoryClick = {},
                    onProductClick = {},
                    onQuickAdd = {},
                    onViewAllDeals = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("சிறப்பு இனிப்புகள்").assertIsDisplayed()
    }
}
