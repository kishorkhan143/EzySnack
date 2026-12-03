package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.InrMoneyFormatter
import com.example.domain.Order
import com.example.domain.OrderStatus
import com.example.ui.i18n.LocalSweetyStrings
import com.example.ui.theme.LocalSweetyTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun OrdersHistoryScreen(
    orders: List<Order>,
    language: AppLanguage,
    onTrackOrder: (String) -> Unit,
    onReorder: (Order) -> Unit,
    onExploreStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current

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
            Text(
                text = strings.tabOrders,
                style = MaterialTheme.typography.headlineMedium,
                color = tokens.headingColor,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            )

            if (orders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = tokens.mutedTextColor, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No orders placed yet", style = MaterialTheme.typography.headlineSmall, color = tokens.bodyColor)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Order fresh cow ghee, matka curd, or handcrafted palkova and track live updates here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.mutedTextColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(orders, key = { it.id }) { order ->
                        OrderSummaryCard(
                            order = order,
                            language = language,
                            onTrack = { onTrackOrder(order.id) },
                            onReorder = { onReorder(order) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryCard(
    order: Order,
    language: AppLanguage,
    onTrack: () -> Unit,
    onReorder: () -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    val status = order.parsedOrderStatus
    val statusColor = when (status) {
        OrderStatus.DELIVERED -> StatusSuccess
        OrderStatus.CANCELLED -> StatusError
        else -> StatusWarning
    }

    Surface(
        onClick = onTrack,
        shape = RoundedCornerShape(20.dp),
        color = tokens.surfaceCard,
        border = BorderStroke(1.dp, tokens.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (language == AppLanguage.TAMIL) status.labelTa else status.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            val itemsLine = order.items.joinToString(", ") { "${it.quantity}× ${if (language == AppLanguage.TAMIL) it.nameTa else it.nameEn}" }
            Text(itemsLine, style = MaterialTheme.typography.bodyMedium, color = tokens.bodyColor, maxLines = 2)
            Text("${order.deliverySlot} • ${order.pincode}", style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)

            if (order.refundStatus != "NONE") {
                Text(
                    text = "Refund Status: ${order.refundStatus}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusSuccess
                )
            }

            HorizontalDivider(color = tokens.cardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = InrMoneyFormatter.format(order.totalPaise),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.headingColor
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onReorder) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.reorder)
                    }
                    Button(
                        onClick = onTrack,
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent)
                    ) {
                        Text(strings.trackOrder)
                    }
                }
            }
        }
    }
}

@Composable
fun OrderTrackingScreen(
    order: Order?,
    language: AppLanguage,
    onBack: () -> Unit,
    onCancelOrder: (Order, String) -> Unit,
    onReorder: (Order) -> Unit
) {
    val tokens = LocalSweetyTokens.current
    val strings = LocalSweetyStrings.current
    var showCancelDialog by remember { mutableStateOf(false) }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("tracking_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tokens.bodyColor)
                }
                Text(order?.orderNumber ?: strings.trackOrder, style = MaterialTheme.typography.headlineSmall, color = tokens.headingColor)
            }

            if (order == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Order not found", color = tokens.mutedTextColor)
                }
            } else {
                val status = order.parsedOrderStatus
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live Ramanathapuram Route Map Preview Canvas
                    item {
                        RamanathapuramLiveRouteCard(order = order)
                    }

                    // 5-Step Status Timeline
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Live Order Status", style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                                if (status == OrderStatus.CANCELLED) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Cancel, contentDescription = null, tint = StatusError)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("Order Cancelled", style = MaterialTheme.typography.titleSmall, color = StatusError)
                                            if (!order.cancellationReason.isNullOrBlank()) {
                                                Text(order.cancellationReason, style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                                            }
                                            Text(
                                                text = "Refund Status: ${order.refundStatus} (${order.paymentStatus})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tokens.bodyColor
                                            )
                                        }
                                    }
                                } else {
                                    val timelineSteps = listOf(
                                        OrderStatus.PLACED,
                                        OrderStatus.CONFIRMED,
                                        OrderStatus.PACKED,
                                        OrderStatus.OUT_FOR_DELIVERY,
                                        OrderStatus.DELIVERED
                                    )
                                    timelineSteps.forEach { step ->
                                        val completed = status.stepIndex >= step.stepIndex
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(if (completed) StatusSuccess else tokens.surfaceElevated),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (completed) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = if (language == AppLanguage.TAMIL) step.labelTa else step.labelEn,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = if (completed) tokens.bodyColor else tokens.mutedTextColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Items & GST Receipt
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = tokens.surfaceCard,
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Items & Invoice Details", style = MaterialTheme.typography.titleMedium, color = tokens.headingColor)
                                order.items.forEach { item ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            text = "${item.quantity}× ${if (language == AppLanguage.TAMIL) item.nameTa else item.nameEn} (${item.variantLabel})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = tokens.bodyColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = InrMoneyFormatter.format(item.unitPricePaise * item.quantity),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = tokens.bodyColor
                                        )
                                    }
                                }
                                HorizontalDivider(color = tokens.cardBorder)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Delivery Address", style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                                    Text(order.addressSummary, style = MaterialTheme.typography.bodySmall, color = tokens.bodyColor, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GST (Included)", style = MaterialTheme.typography.bodySmall, color = tokens.mutedTextColor)
                                    Text(InrMoneyFormatter.format(order.gstPaise, alwaysShowPaise = true), style = MaterialTheme.typography.bodySmall, color = tokens.bodyColor)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total", style = MaterialTheme.typography.titleMedium, color = tokens.bodyColor)
                                    Text(InrMoneyFormatter.format(order.totalPaise), style = MaterialTheme.typography.titleLarge, color = tokens.headingColor)
                                }
                            }
                        }
                    }

                    // Actions
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (order.canCancel) {
                                OutlinedButton(
                                    onClick = { showCancelDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("cancel_order_button")
                                ) {
                                    Text(strings.cancelOrder, color = StatusError)
                                }
                            }
                            Button(
                                onClick = { onReorder(order) },
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSolid, contentColor = tokens.onAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reorder_button")
                            ) {
                                Text(strings.reorder)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCancelDialog && order != null) {
        var reason by remember { mutableStateOf("Changed delivery schedule") }
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel ${order.orderNumber}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Prepaid orders are refunded automatically to the original payment method within 3–5 business days.")
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelOrder(order, reason)
                        showCancelDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = Color.White)
                ) {
                    Text("Confirm Cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Keep Order") }
            }
        )
    }
}

@Composable
private fun RamanathapuramLiveRouteCard(order: Order) {
    val tokens = LocalSweetyTokens.current
    val accent = tokens.headingColor
    val gridColor = tokens.cardBorder.copy(alpha = 0.45f)
    val progress = when (order.parsedOrderStatus) {
        OrderStatus.PLACED -> 0.15f
        OrderStatus.CONFIRMED -> 0.35f
        OrderStatus.PACKED -> 0.55f
        OrderStatus.OUT_FOR_DELIVERY -> 0.78f
        OrderStatus.DELIVERED -> 1.0f
        OrderStatus.CANCELLED -> 0.0f
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = tokens.surfaceCard,
        border = BorderStroke(1.dp, tokens.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = tokens.headingColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ramanathapuram Live Route", style = MaterialTheme.typography.titleSmall, color = tokens.headingColor)
                }
                Text("PIN ${order.pincode}", style = MaterialTheme.typography.labelSmall, color = tokens.mutedTextColor)
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.surfaceElevated)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Subtle street grid
                    for (i in 1..4) {
                        val y = size.height * i / 5f
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    }
                    for (i in 1..5) {
                        val x = size.width * i / 6f
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
                    }
                    val start = Offset(size.width * 0.14f, size.height * 0.62f)
                    val mid = Offset(size.width * 0.50f, size.height * 0.35f)
                    val end = Offset(size.width * 0.86f, size.height * 0.58f)

                    drawLine(
                        color = gridColor,
                        start = start,
                        end = mid,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                    drawLine(
                        color = gridColor,
                        start = mid,
                        end = end,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                    val riderX = start.x + (end.x - start.x) * progress
                    val riderY = if (progress <= 0.5f) {
                        start.y + (mid.y - start.y) * (progress * 2f)
                    } else {
                        mid.y + (end.y - mid.y) * ((progress - 0.5f) * 2f)
                    }
                    drawCircle(accent, radius = 8.dp.toPx(), center = start)
                    drawCircle(StatusSuccess, radius = 8.dp.toPx(), center = end)
                    if (progress > 0f) {
                        drawCircle(Color.White, radius = 10.dp.toPx(), center = Offset(riderX, riderY))
                        drawCircle(accent, radius = 6.dp.toPx(), center = Offset(riderX, riderY))
                    }
                }
                Text(
                    text = "Sweety Hub (Kenikarai)",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.bodyColor,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
                Text(
                    text = "Your Doorstep",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.bodyColor,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                )
            }
        }
    }
}
