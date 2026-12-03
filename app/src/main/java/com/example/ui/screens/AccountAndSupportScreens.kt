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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RamanathapuramCatalogSeed
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.NotificationItem
import com.example.domain.SeasonalThemeConfig
import com.example.domain.SupportTicket
import com.example.domain.UserProfile
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.theme.LocalSweetyTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@Composable
fun AccountScreen(
    userProfile: UserProfile?,
    fallbackEmail: String?,
    selectedTheme: AppThemeMode,
    followSeasonalTheme: Boolean,
    seasonalConfig: SeasonalThemeConfig,
    language: AppLanguage,
    unreadNotifications: Int,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleSeasonal: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenPolicy: (String) -> Unit,
    onDeleteAccountData: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    var showEditProfile by remember { mutableStateOf(false) }
    var showErasureDialog by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(strings.tabAccount, style = MaterialTheme.typography.headlineMedium, color = tokens.headingColor)
            }

            // Profile Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = tokens.surfaceCard,
                    border = BorderStroke(1.dp, tokens.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(tokens.trustStripBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile?.displayName?.ifBlank { "Sweety Customer" } ?: "Sweety Customer",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.bodyColor
                            )
                            Text(
                                text = userProfile?.email ?: fallbackEmail ?: "Signed in with Google",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.mutedTextColor
                            )
                            if (!userProfile?.phone.isNullOrBlank()) {
                                Text(
                                    text = "+91 ${userProfile?.phone}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.headingColor
                                )
                            }
                        }
                        TextButton(onClick = { showEditProfile = true }) { Text("Edit") }
                    }
                }
            }

            // Runtime 3-Theme Switcher + Seasonal Remote Config Flag
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = tokens.surfaceCard,
                    border = BorderStroke(1.dp, tokens.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.themeTitle, style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                AppThemeMode.NATURAL_GREEN to "Natural\nGreen",
                                AppThemeMode.LUXE_GOLD to "Luxe\nGold",
                                AppThemeMode.SILVER_MONOCHROME to "Silver\nDark"
                            ).forEach { (mode, title) ->
                                val selected = !followSeasonalTheme && selectedTheme == mode
                                Surface(
                                    onClick = { onSelectTheme(mode) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) tokens.accentSolid else tokens.surfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) tokens.accentSolid else tokens.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("account_theme_${mode.wireName.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) tokens.onAccent else tokens.bodyColor,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = tokens.cardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.seasonalThemeLabel, style = MaterialTheme.typography.titleSmall, color = tokens.bodyColor)
                                }
                                Text(
                                    text = if (seasonalConfig.enabled) {
                                        "Active remote event: ${if (language == AppLanguage.TAMIL) seasonalConfig.festivalLabelTa else seasonalConfig.festivalLabelEn}"
                                    } else {
                                        "Automatically switches for Diwali Gold & Pongal Green"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.mutedTextColor
                                )
                            }
                            Switch(
                                checked = followSeasonalTheme,
                                onCheckedChange = onToggleSeasonal,
                                modifier = Modifier.testTag("seasonal_theme_switch")
                            )
                        }
                    }
                }
            }

            // Language Switcher (English / Tamil ta-IN)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = tokens.surfaceCard,
                    border = BorderStroke(1.dp, tokens.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.languageTitle, style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(AppLanguage.ENGLISH to "English (IN)", AppLanguage.TAMIL to "தமிழ் (ta-IN)").forEach { (lang, label) ->
                                val active = language == lang
                                Surface(
                                    onClick = { onSelectLanguage(lang) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) tokens.accentSolid else tokens.surfaceElevated,
                                    border = BorderStroke(1.dp, if (active) tokens.accentSolid else tokens.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("lang_${lang.code}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) tokens.onAccent else tokens.bodyColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Account Actions List
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = tokens.surfaceCard,
                    border = BorderStroke(1.dp, tokens.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        AccountMenuRow(Icons.Rounded.LocationOn, strings.addressesTitle, onClick = onOpenAddresses, testTag = "menu_addresses")
                        HorizontalDivider(color = tokens.cardBorder)
                        AccountMenuRow(Icons.Rounded.Favorite, strings.wishlistTitle, onClick = onOpenWishlist, testTag = "menu_wishlist")
                        HorizontalDivider(color = tokens.cardBorder)
                        AccountMenuRow(
                            icon = Icons.Rounded.Notifications,
                            title = if (unreadNotifications > 0) "${strings.notificationsTitle} ($unreadNotifications)" else strings.notificationsTitle,
                            onClick = onOpenNotifications,
                            testTag = "menu_notifications"
                        )
                        HorizontalDivider(color = tokens.cardBorder)
                        AccountMenuRow(Icons.Rounded.SupportAgent, strings.helpSupportTitle, onClick = onOpenSupport, testTag = "menu_support")
                    }
                }
            }

            // Legal, DPDP Act 2023 & Policies
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = tokens.surfaceCard,
                    border = BorderStroke(1.dp, tokens.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        AccountMenuRow(Icons.Rounded.PrivacyTip, strings.privacyPolicy, onClick = { onOpenPolicy("privacy") }, testTag = "menu_privacy")
                        HorizontalDivider(color = tokens.cardBorder)
                        AccountMenuRow(Icons.Rounded.Gavel, strings.termsOfService, onClick = { onOpenPolicy("terms") }, testTag = "menu_terms")
                        HorizontalDivider(color = tokens.cardBorder)
                        AccountMenuRow(Icons.Rounded.Gavel, strings.refundPolicy, onClick = { onOpenPolicy("refund") }, testTag = "menu_refund")
                        HorizontalDivider(color = tokens.cardBorder)
                        AccountMenuRow(
                            icon = Icons.Rounded.DeleteForever,
                            title = "Erase My Personal Data (DPDP Act 2023)",
                            tint = StatusError,
                            onClick = { showErasureDialog = true },
                            testTag = "menu_dpdp_erase"
                        )
                    }
                }
            }

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("account_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = StatusError)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOut, color = StatusError, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(userProfile?.displayName.orEmpty()) }
        var phone by remember { mutableStateOf(userProfile?.phone.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Update Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true)
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("Mobile Number") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, phone)
                    showEditProfile = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) { Text("Cancel") }
            }
        )
    }

    if (showErasureDialog) {
        AlertDialog(
            onDismissRequest = { showErasureDialog = false },
            title = { Text("Erase Personal Data?") },
            text = {
                Text("Under India's Digital Personal Data Protection Act, 2023, this removes your saved profile, addresses, cart, wishlist, and notifications from Sweety and signs you out. Statutory GST order invoices are retained per tax law.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showErasureDialog = false
                        onDeleteAccountData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = Color.White)
                ) { Text("Erase & Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showErasureDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    tint: Color? = null,
    onClick: () -> Unit,
    testTag: String
) {
    val tokens = LocalSweetyTokens.current
    val resolvedTint = tint ?: tokens.headingColor
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = resolvedTint, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = tint ?: tokens.bodyColor,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = tokens.mutedTextColor)
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                Text(strings.notificationsTitle, style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
            }

            if (notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("All caught up! Order & festival updates appear here.", color = tokens.mutedTextColor)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notifications, key = { it.id }) { notif ->
                        Surface(
                            onClick = { if (!notif.readFlag) onMarkRead(notif.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (notif.readFlag) tokens.surfaceCard else tokens.trustStripBg,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                                    if (!notif.readFlag) {
                                        Text("NEW", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = tokens.bodyColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(
    tickets: List<SupportTicket>,
    onBack: () -> Unit,
    onSubmitTicket: (String, String) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                Text(strings.helpSupportTitle, style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
            }

            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Message Sweety Ramanathapuram Support", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                            Text(
                                text = "Store Desk: Kenikarai Main Road, Ramanathapuram • Daily 6:30 AM – 9:30 PM\nFSSAI Lic: ${RamanathapuramCatalogSeed.STORE_FSSAI}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.mutedTextColor
                            )
                            OutlinedTextField(
                                value = subject,
                                onValueChange = { subject = it },
                                label = { Text("Subject (e.g., Order delivery, Ghee batch)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = message,
                                onValueChange = { message = it },
                                label = { Text("How can we help?") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onSubmitTicket(subject, message)
                                    subject = ""
                                    message = ""
                                },
                                enabled = subject.trim().length >= 2 && message.trim().length >= 2,
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Send to Support Desk")
                            }
                        }
                    }
                }

                if (tickets.isNotEmpty()) {
                    item {
                        Text("Your Recent Support Conversations", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                    }
                    items(tickets, key = { it.id }) { ticket ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = tokens.bodyColor)
                                    Text(ticket.status, style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                                }
                                Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaticPolicyScreen(
    policyType: String,
    onBack: () -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val (title, body) = remember(policyType) {
        when (policyType) {
            "terms" -> "Terms of Service" to """
                Welcome to Sweety — Pure & Natural, crafted in Ramanathapuram.

                1. Service Area: Orders are fulfilled across serviceable Ramanathapuram district pincodes (623xxx).
                2. Food Safety & Expiry Protection: All dairy and mithai carry live batch numbers, packed-on dates, best-before dates, and FSSAI License ${RamanathapuramCatalogSeed.STORE_FSSAI}. Expired batches are automatically blocked from purchase.
                3. Pricing & Taxes: All prices are displayed in Indian Rupees (₹) with itemized GST and HSN codes under GSTIN ${RamanathapuramCatalogSeed.STORE_GSTIN}.
                4. Cash on Delivery: COD orders are capped at ₹2,000 per order.
            """.trimIndent()
            "refund" -> "Cancellation & Refund Policy" to """
                1. Easy Early Cancellation: Orders in 'Placed' or 'Store Confirmed' status may be cancelled directly from the Order Tracking screen.
                2. Refund Method & Timeline: Refunds for prepaid UPI, Card, Net Banking, and Wallet orders are automatically initiated to the original payment method within 3–5 business days.
                3. Perishable Quality Guarantee: If any fresh dairy or mithai item arrives damaged or short of quality, contact Sweety Support within 6 hours of delivery for an instant replacement or full refund.
            """.trimIndent()
            else -> "Privacy Policy & DPDP Act 2023" to """
                Sweety respects your privacy under India's Digital Personal Data Protection (DPDP) Act, 2023.

                1. Data Minimization: We collect only your Google Sign-In profile, delivery addresses, and order details necessary to fulfill Ramanathapuram deliveries and generate statutory GST invoices.
                2. Payment Security (PCI SAQ-A): Sweety never collects or stores raw credit/debit card numbers or CVV codes.
                3. Data Principal Rights: You may access, correct, or erase your personal profile, addresses, cart, and wishlist at any time from Account → Erase My Personal Data.
                4. Grievance Officer: Grievance Officer, Sweety Foods Ramanathapuram (Kenikarai Main Rd, Ramanathapuram 623501) — response within 72 hours.
            """.trimIndent()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.screenBackgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                Text(title, style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
            }
            LazyColumn(contentPadding = PaddingValues(16.dp)) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = tokens.surfaceCard,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.bodyColor,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }
        }
    }
}
