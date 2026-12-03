package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.LocalPreferences
import com.example.data.PreferencesStore
import com.example.data.RamanathapuramCatalogSeed
import com.example.data.SweetyFirestoreRepository
import com.example.data.authStateFlow
import com.example.data.performGoogleSignOut
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.ProductCategory
import com.example.domain.RamanathapuramServiceability
import com.example.ui.components.BottomTab
import com.example.ui.components.SweetyBottomBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AddressesScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersHistoryScreen
import com.example.ui.screens.PaymentResultScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StaticPolicyScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.LocalSweetyTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SweetyTheme
import com.example.viewmodel.SweetyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SweetyRootApp()
        }
    }
}

@Composable
fun SweetyRootApp() {
    val context = LocalContext.current
    val preferencesStore = remember(context) { PreferencesStore(context.applicationContext) }
    val localPrefs by preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = LocalPreferences())
    val scope = rememberCoroutineScope()

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    if (!localPrefs.onboardingCompleted) {
        SweetyTheme(themeMode = localPrefs.themeMode, language = localPrefs.language) {
            OnboardingScreen(
                selectedTheme = localPrefs.themeMode,
                onSelectTheme = { mode -> scope.launch { preferencesStore.setThemeMode(mode) } },
                onComplete = { scope.launch { preferencesStore.markOnboardingCompleted() } }
            )
        }
    } else if (currentUser == null) {
        SweetyTheme(themeMode = localPrefs.themeMode, language = localPrefs.language) {
            AuthScreen(
                selectedTheme = localPrefs.themeMode,
                onSelectTheme = { mode -> scope.launch { preferencesStore.setThemeMode(mode) } },
                onAuthSuccess = { /* AuthStateListener reactively updates currentUser */ }
            )
        }
    } else {
        val user = currentUser!!
        val uid = user.uid
        // Key composition & ViewModel by uid so signing out or switching accounts disposes listeners cleanly
        key(uid) {
            val viewModel: SweetyViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SweetyViewModel(
                            repository = SweetyFirestoreRepository(db),
                            preferencesStore = PreferencesStore(app.applicationContext),
                            currentUserId = uid,
                            initialDisplayName = user.displayName ?: "Sweety Customer",
                            initialEmail = user.email
                        )
                    }
                }
            )
            AuthenticatedSweetyApp(
                viewModel = viewModel,
                fallbackEmail = user.email
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedSweetyApp(
    viewModel: SweetyViewModel,
    fallbackEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val localPrefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val effectiveTheme by viewModel.effectiveThemeMode.collectAsStateWithLifecycle()
    val seasonalConfig by viewModel.seasonalConfig.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartTotalQuantity.collectAsStateWithLifecycle()
    val priceBreakdown by viewModel.priceBreakdown.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val supportTickets by viewModel.supportTickets.collectAsStateWithLifecycle()
    val checkoutDraft by viewModel.checkoutDraft.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var voiceSearchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf<ProductCategory?>(null) }
    var showLocationSheet by remember { mutableStateOf(false) }

    // Zero-permission Android Speech Recognizer Intent launcher
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spoken.isNotBlank()) {
                voiceSearchQuery = spoken
                viewModel.recordRecentSearch(spoken)
                navController.navigate("search") { launchSingleTop = true }
            }
        }
    }

    fun launchVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (localPrefs.language == AppLanguage.TAMIL) "ta-IN" else "en-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search ghee, curd, palkova…")
        }
        try {
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
            viewModel.showToast("Voice input unavailable on this device — use keyboard search.")
            navController.navigate("search") { launchSingleTop = true }
        }
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeToast()
    }

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: BottomTab.HOME.route
    val showBottomBar = currentRoute in setOf(
        BottomTab.HOME.route,
        BottomTab.CATEGORIES.route,
        BottomTab.ORDERS.route,
        BottomTab.ACCOUNT.route
    )

    val activeAreaLabel = addresses.firstOrNull()?.city?.ifBlank { localPrefs.selectedAreaLabel }
        ?: localPrefs.selectedAreaLabel

    SweetyTheme(themeMode = effectiveTheme, language = localPrefs.language) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (showBottomBar) 88.dp else 16.dp)
                )
            }
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = BottomTab.HOME.route
                ) {
                    composable(BottomTab.HOME.route) {
                        HomeScreen(
                            areaLabel = activeAreaLabel,
                            cartCount = cartCount,
                            wishlistIds = wishlistIds,
                            language = localPrefs.language,
                            themeMode = effectiveTheme,
                            banners = viewModel.banners,
                            products = viewModel.catalog,
                            onLocationClick = { showLocationSheet = true },
                            onWishlistClick = { navController.navigate("wishlist") },
                            onCartClick = { navController.navigate("cart") },
                            onSearchClick = {
                                voiceSearchQuery = ""
                                navController.navigate("search")
                            },
                            onVoiceSearchClick = { launchVoiceSearch() },
                            onSelectTheme = { viewModel.setThemeMode(it) },
                            onCategoryClick = { cat ->
                                selectedCategoryFilter = cat
                                navController.navigate(BottomTab.CATEGORIES.route) {
                                    launchSingleTop = true
                                }
                            },
                            onProductClick = { productId -> navController.navigate("product/$productId") },
                            onQuickAdd = { product -> viewModel.addToCart(product) },
                            onViewAllDeals = {
                                selectedCategoryFilter = null
                                navController.navigate(BottomTab.CATEGORIES.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(BottomTab.CATEGORIES.route) {
                        CategoriesScreen(
                            initialCategory = selectedCategoryFilter,
                            products = viewModel.catalog,
                            wishlistIds = wishlistIds,
                            language = localPrefs.language,
                            onProductClick = { productId -> navController.navigate("product/$productId") },
                            onQuickAdd = { product -> viewModel.addToCart(product) },
                            onToggleWishlist = { viewModel.toggleWishlist(it) }
                        )
                    }

                    composable(BottomTab.ORDERS.route) {
                        OrdersHistoryScreen(
                            orders = orders,
                            language = localPrefs.language,
                            onTrackOrder = { orderId -> navController.navigate("order_tracking/$orderId") },
                            onReorder = { order ->
                                viewModel.reorderFromOrder(order)
                                navController.navigate("cart")
                            },
                            onExploreStore = {
                                navController.navigate(BottomTab.HOME.route) { launchSingleTop = true }
                            }
                        )
                    }

                    composable(BottomTab.ACCOUNT.route) {
                        val unreadCount = notifications.count { !it.readFlag }
                        AccountScreen(
                            userProfile = userProfile,
                            fallbackEmail = fallbackEmail,
                            selectedTheme = localPrefs.themeMode,
                            followSeasonalTheme = localPrefs.followSeasonalTheme,
                            seasonalConfig = seasonalConfig,
                            language = localPrefs.language,
                            unreadNotifications = unreadCount,
                            onSelectTheme = { viewModel.setThemeMode(it) },
                            onToggleSeasonal = { viewModel.setFollowSeasonalTheme(it) },
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onUpdateProfile = { name, phone -> viewModel.updateProfile(name, phone) },
                            onOpenAddresses = { navController.navigate("addresses") },
                            onOpenWishlist = { navController.navigate("wishlist") },
                            onOpenNotifications = { navController.navigate("notifications") },
                            onOpenSupport = { navController.navigate("support") },
                            onOpenPolicy = { type -> navController.navigate("policy/$type") },
                            onDeleteAccountData = {
                                viewModel.requestDataErasure {
                                    performGoogleSignOut(credentialManager, scope)
                                }
                            },
                            onSignOut = {
                                performGoogleSignOut(credentialManager, scope)
                            }
                        )
                    }

                    composable("search") {
                        SearchScreen(
                            initialQuery = voiceSearchQuery,
                            products = viewModel.catalog,
                            recentSearches = localPrefs.recentSearches,
                            wishlistIds = wishlistIds,
                            language = localPrefs.language,
                            onBack = { navController.popBackStack() },
                            onVoiceSearchClick = { launchVoiceSearch() },
                            onRecordSearch = { viewModel.recordRecentSearch(it) },
                            onClearRecentSearches = { viewModel.clearRecentSearches() },
                            onProductClick = { productId -> navController.navigate("product/$productId") },
                            onQuickAdd = { viewModel.addToCart(it) },
                            onToggleWishlist = { viewModel.toggleWishlist(it) }
                        )
                    }

                    composable(
                        route = "product/{productId}",
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val productId = entry.arguments?.getString("productId").orEmpty()
                        val product = RamanathapuramCatalogSeed.findById(productId) ?: viewModel.catalog.first()
                        val reviews by remember(product.id) {
                            viewModel.observeProductReviews(product.id)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())

                        ProductDetailScreen(
                            product = product,
                            language = localPrefs.language,
                            isWishlisted = wishlistIds.contains(product.id),
                            reviews = reviews,
                            onBack = { navController.popBackStack() },
                            onToggleWishlist = { viewModel.toggleWishlist(product.id) },
                            onAddToCart = { variant, qty -> viewModel.addToCart(product, variant, qty) },
                            onSubmitReview = { rating, comment -> viewModel.submitReview(product.id, rating, comment) }
                        )
                    }

                    composable("cart") {
                        CartScreen(
                            cartItems = cartItems,
                            breakdown = priceBreakdown,
                            language = localPrefs.language,
                            onBack = { navController.popBackStack() },
                            onUpdateQuantity = { id, qty -> viewModel.updateCartQuantity(id, qty) },
                            onApplyCoupon = { viewModel.applyCoupon(it) },
                            onClearCoupon = { viewModel.clearCoupon() },
                            onProceedToCheckout = { navController.navigate("checkout") },
                            onExploreStore = {
                                navController.navigate(BottomTab.HOME.route) {
                                    popUpTo(BottomTab.HOME.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("checkout") {
                        CheckoutScreen(
                            addresses = addresses,
                            fallbackArea = localPrefs.selectedAreaLabel,
                            fallbackPincode = localPrefs.selectedPincode,
                            breakdown = priceBreakdown,
                            draft = checkoutDraft,
                            language = localPrefs.language,
                            onBack = { navController.popBackStack() },
                            onManageAddresses = { navController.navigate("addresses") },
                            onSelectAddress = { viewModel.selectCheckoutAddress(it) },
                            onSelectSlot = { viewModel.selectDeliverySlot(it) },
                            onSelectPayment = { viewModel.selectPaymentMethod(it) },
                            onPlaceOrder = {
                                viewModel.placeOrder { createdOrder ->
                                    navController.navigate("payment_result/${createdOrder.id}") {
                                        popUpTo("cart") { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = "payment_result/{orderId}",
                        arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                    ) { entry ->
                        val orderId = entry.arguments?.getString("orderId").orEmpty()
                        val resolvedOrder = orders.firstOrNull { it.id == orderId } ?: checkoutDraft.lastPlacedOrder
                        PaymentResultScreen(
                            order = resolvedOrder,
                            onTrackOrder = { id ->
                                navController.navigate("order_tracking/$id") {
                                    popUpTo(BottomTab.HOME.route)
                                }
                            },
                            onBackHome = {
                                navController.navigate(BottomTab.HOME.route) {
                                    popUpTo(BottomTab.HOME.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(
                        route = "order_tracking/{orderId}",
                        arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                    ) { entry ->
                        val orderId = entry.arguments?.getString("orderId").orEmpty()
                        val resolvedOrder = orders.firstOrNull { it.id == orderId } ?: checkoutDraft.lastPlacedOrder
                        OrderTrackingScreen(
                            order = resolvedOrder,
                            language = localPrefs.language,
                            onBack = { navController.popBackStack() },
                            onCancelOrder = { ord, reason -> viewModel.cancelOrder(ord, reason) },
                            onReorder = { ord ->
                                viewModel.reorderFromOrder(ord)
                                navController.navigate("cart")
                            }
                        )
                    }

                    composable("addresses") {
                        AddressesScreen(
                            addresses = addresses,
                            language = localPrefs.language,
                            onBack = { navController.popBackStack() },
                            onSaveAddress = { viewModel.saveAddress(it) },
                            onDeleteAddress = { viewModel.deleteAddress(it) },
                            onSelectQuickArea = { pin, area -> viewModel.selectQuickDeliveryArea(pin, area) }
                        )
                    }

                    composable("wishlist") {
                        WishlistScreen(
                            products = viewModel.catalog,
                            wishlistIds = wishlistIds,
                            language = localPrefs.language,
                            onBack = { navController.popBackStack() },
                            onProductClick = { productId -> navController.navigate("product/$productId") },
                            onQuickAdd = { viewModel.addToCart(it) },
                            onToggleWishlist = { viewModel.toggleWishlist(it) }
                        )
                    }

                    composable("notifications") {
                        NotificationsScreen(
                            notifications = notifications,
                            onBack = { navController.popBackStack() },
                            onMarkRead = { viewModel.markNotificationRead(it) }
                        )
                    }

                    composable("support") {
                        HelpSupportScreen(
                            tickets = supportTickets,
                            onBack = { navController.popBackStack() },
                            onSubmitTicket = { subj, msg -> viewModel.submitSupportTicket(subj, msg) }
                        )
                    }

                    composable(
                        route = "policy/{policyType}",
                        arguments = listOf(navArgument("policyType") { type = NavType.StringType })
                    ) { entry ->
                        StaticPolicyScreen(
                            policyType = entry.arguments?.getString("policyType") ?: "privacy",
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                // Floating Pill Bottom Navigation on primary tabs
                if (showBottomBar) {
                    val activeTab = BottomTab.entries.firstOrNull { it.route == currentRoute } ?: BottomTab.HOME
                    Box(modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)) {
                        SweetyBottomBar(
                            currentTab = activeTab,
                            onSelectTab = { tab ->
                                if (tab != activeTab) {
                                    if (tab == BottomTab.CATEGORIES) selectedCategoryFilter = null
                                    navController.navigate(tab.route) {
                                        popUpTo(BottomTab.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // Quick Ramanathapuram Pincode & Location Sheet
            if (showLocationSheet) {
                val tokens = LocalSweetyTokens.current
                var pinInput by remember { mutableStateOf(localPrefs.selectedPincode) }
                val check = remember(pinInput) { RamanathapuramServiceability.checkPincode(pinInput) }

                ModalBottomSheet(onDismissRequest = { showLocationSheet = false }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Delivering in Ramanathapuram District", style = MaterialTheme.typography.titleLarge, color = tokens.headingColor)
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { pinInput = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text("Check 6-digit pincode (e.g. 623501)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (localPrefs.language == AppLanguage.TAMIL) check.messageTa else check.messageEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (check.serviceable) StatusSuccess else StatusError
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.selectQuickDeliveryArea(pinInput, check.areaNameEn.ifBlank { "Ramanathapuram" })
                                    showLocationSheet = false
                                },
                                enabled = check.serviceable,
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Confirm Area")
                            }
                            TextButton(
                                onClick = {
                                    showLocationSheet = false
                                    navController.navigate("addresses")
                                }
                            ) {
                                Text("Manage Addresses")
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
