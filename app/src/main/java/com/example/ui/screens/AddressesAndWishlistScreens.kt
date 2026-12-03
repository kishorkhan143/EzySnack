package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.Address
import com.example.domain.AppLanguage
import com.example.domain.Product
import com.example.domain.RamanathapuramServiceability
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.theme.LocalSweetyTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@Composable
fun AddressesScreen(
    addresses: List<Address>,
    language: AppLanguage,
    onBack: () -> Unit,
    onSaveAddress: (Address) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onSelectQuickArea: (String, String) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

    var showAddForm by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("Home") }
    var recipientName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var streetLine by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("623501") }
    var pinX by remember { mutableDoubleStateOf(0.5) }
    var pinY by remember { mutableDoubleStateOf(0.5) }

    val serviceability = remember(pincode) { RamanathapuramServiceability.checkPincode(pincode) }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("addresses_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                    }
                    Text(strings.addressesTitle, style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
                }
                Button(
                    onClick = { showAddForm = !showAddForm },
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("toggle_add_address_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showAddForm) "Close" else "Add New")
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick Ramanathapuram district serviceability zones
                item {
                    Text("Serviceable Ramanathapuram Zones", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RamanathapuramServiceability.quickAreas) { (pin, en, ta) ->
                            Surface(
                                onClick = {
                                    pincode = pin
                                    onSelectQuickArea(pin, if (language == AppLanguage.TAMIL) ta else en)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = tokens.surfaceCard,
                                border = BorderStroke(1.dp, tokens.cardBorder)
                            ) {
                                Text(
                                    text = "${if (language == AppLanguage.TAMIL) ta else en} ($pin)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.bodyColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                if (showAddForm) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Pin Location in Ramanathapuram", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)

                                // Interactive Tap-to-Pin District Map Canvas
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tokens.surfaceElevated)
                                        .pointerInput(Unit) {
                                            detectTapGestures { offset ->
                                                pinX = (offset.x / size.width).toDouble().coerceIn(0.08, 0.92)
                                                pinY = (offset.y / size.height).toDouble().coerceIn(0.08, 0.92)
                                            }
                                        }
                                ) {
                                    val gridColor = tokens.cardBorder.copy(alpha = 0.5f)
                                    val pinColor = tokens.headingColor
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        for (i in 1..4) {
                                            drawLine(gridColor, Offset(0f, size.height * i / 5f), Offset(size.width, size.height * i / 5f), 1.dp.toPx())
                                            drawLine(gridColor, Offset(size.width * i / 5f, 0f), Offset(size.width * i / 5f, size.height), 1.dp.toPx())
                                        }
                                        val px = (size.width * pinX).toFloat()
                                        val py = (size.height * pinY).toFloat()
                                        drawCircle(pinColor.copy(alpha = 0.22f), radius = 20.dp.toPx(), center = Offset(px, py))
                                        drawCircle(pinColor, radius = 8.dp.toPx(), center = Offset(px, py))
                                        drawCircle(Color.White, radius = 3.dp.toPx(), center = Offset(px, py))
                                    }
                                    Text(
                                        text = "Tap map to adjust delivery pin • %.4f, %.4f".format(
                                            9.32 + pinY * 0.10,
                                            78.79 + pinX * 0.10
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.bodyColor,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Home", "Work", "Family").forEach { tag ->
                                        Surface(
                                            onClick = { label = tag },
                                            shape = RoundedCornerShape(50),
                                            color = if (label == tag) tokens.accentSolid else tokens.surfaceElevated
                                        ) {
                                            Text(
                                                text = tag,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (label == tag) tokens.onAccent else tokens.bodyColor,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = recipientName,
                                    onValueChange = { recipientName = it },
                                    label = { Text("Recipient Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                                    label = { Text("10-Digit Mobile Number") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = streetLine,
                                    onValueChange = { streetLine = it },
                                    label = { Text("Door No., Street & Colony") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = landmark,
                                    onValueChange = { landmark = it },
                                    label = { Text("Landmark (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = pincode,
                                    onValueChange = { pincode = it.filter { c -> c.isDigit() }.take(6) },
                                    label = { Text("Pincode (Ramanathapuram 623xxx)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (serviceability.serviceable) Icons.Rounded.CheckCircle else Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = if (serviceability.serviceable) StatusSuccess else StatusError,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (language == AppLanguage.TAMIL) serviceability.messageTa else serviceability.messageEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (serviceability.serviceable) StatusSuccess else StatusError
                                    )
                                }

                                Button(
                                    onClick = {
                                        onSaveAddress(
                                            Address(
                                                label = label,
                                                recipientName = recipientName.ifBlank { "Customer" },
                                                phone = phone,
                                                streetLine = streetLine,
                                                landmark = landmark.takeIf { it.isNotBlank() },
                                                city = serviceability.areaNameEn.ifBlank { "Ramanathapuram" },
                                                pincode = pincode,
                                                latitude = 9.32 + pinY * 0.10,
                                                longitude = 78.79 + pinX * 0.10,
                                                defaultAddress = addresses.isEmpty()
                                            )
                                        )
                                        showAddForm = false
                                    },
                                    enabled = serviceability.serviceable && phone.length == 10 && streetLine.trim().length >= 3,
                                    colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("save_address_submit_button")
                                ) {
                                    Text("Save Address")
                                }
                            }
                        }
                    }
                }

                if (addresses.isEmpty() && !showAddForm) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No saved street addresses yet. Tap Add New above to pin your Ramanathapuram doorstep.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.mutedTextColor,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(addresses, key = { it.id }) { addr ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${addr.label} • ${addr.recipientName}", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                                    Text(addr.shortSummary(), style = MaterialTheme.typography.bodySmall, color = tokens.bodyColor)
                                    Text("Phone: ${addr.phone}", style = MaterialTheme.typography.labelSmall, color = tokens.mutedTextColor)
                                }
                                IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete address", tint = StatusError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WishlistScreen(
    products: List<Product>,
    wishlistIds: Set<String>,
    language: AppLanguage,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    val saved = remember(products, wishlistIds) { products.filter { wishlistIds.contains(it.id) } }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("wishlist_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                Text(strings.wishlistTitle, style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
            }

            if (saved.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = tokens.mutedTextColor, modifier = Modifier.size(60.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Your wishlist is empty", style = MaterialTheme.typography.titleMedium, color = tokens.bodyColor)
                        Text(
                            text = "Tap the heart on Pure Cow Ghee, Palkova, or Kaju Katli to save favourites here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedTextColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(saved, key = { it.id }) { product ->
                        CatalogProductRowCard(
                            product = product,
                            language = language,
                            isWishlisted = true,
                            onClick = { onProductClick(product.id) },
                            onQuickAdd = { onQuickAdd(product) },
                            onToggleWishlist = { onToggleWishlist(product.id) }
                        )
                    }
                }
            }
        }
    }
}
