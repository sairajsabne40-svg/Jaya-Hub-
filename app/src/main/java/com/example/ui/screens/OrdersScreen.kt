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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderStatus
import com.example.data.model.OrderWithItems
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.orderStatusLabel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.ProductImage
import com.example.ui.components.ProfitPill
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.WhatsAppGreen
import com.example.util.FormatUtils
import com.example.util.WhatsAppShareHelper

@Composable
fun OrdersScreen(
  allOrders: List<OrderWithItems>,
  statusFilter: OrderStatus?,
  onToggleLanguage: () -> Unit,
  onSelectStatusFilter: (OrderStatus?) -> Unit,
  onUpdateStatus: (orderId: Long, status: OrderStatus) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val context = LocalContext.current

  val filteredOrders = remember(allOrders, statusFilter) {
    if (statusFilter == null) allOrders else allOrders.filter { it.order.status == statusFilter }
  }
  val totalProfit = allOrders.sumOf { it.order.totalProfit }
  val totalSales = allOrders.sumOf { it.order.totalAmount }
  val deliveredCount = allOrders.count { it.order.status == OrderStatus.DELIVERED }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.ordersTitle,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        LanguageTogglePill(language = language, onToggle = onToggleLanguage)
      }
    }

    // Profit Dashboard Hero Card
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(EmeraldPrimary, Color(0xFF157A5C), WhatsAppGreen)
            )
          )
          .padding(18.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = strings.totalEarnedProfit,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
              )
              Text(
                text = FormatUtils.formatRupees(totalProfit),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
            Surface(
              color = Color.White.copy(alpha = 0.18f),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.TrendingUp,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                  .padding(12.dp)
                  .size(26.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StatGlassTile(
              label = strings.totalRevenue,
              value = FormatUtils.formatRupees(totalSales),
              modifier = Modifier.weight(1f),
            )
            StatGlassTile(
              label = strings.totalOrdersLabel,
              value = allOrders.size.toString(),
              modifier = Modifier.weight(0.65f),
            )
            StatGlassTile(
              label = strings.deliveredOrdersLabel,
              value = deliveredCount.toString(),
              modifier = Modifier.weight(0.65f),
            )
          }
        }
      }
    }

    // Status Filter Chips
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = statusFilter == null,
            onClick = { onSelectStatusFilter(null) },
            label = { Text("${strings.filterAll} (${allOrders.size})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
        items(OrderStatus.entries) { status ->
          val count = allOrders.count { it.order.status == status }
          FilterChip(
            selected = statusFilter == status,
            onClick = { onSelectStatusFilter(status) },
            label = { Text("${strings.orderStatusLabel(status)} ($count)") },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("order_filter_${status.key}"),
          )
        }
      }
    }

    if (filteredOrders.isEmpty()) {
      item {
        EmptyStatePanel(
          icon = Icons.Rounded.ReceiptLong,
          title = strings.emptyOrdersTitle,
          subtitle = strings.emptyOrdersHint,
        )
      }
    } else {
      items(filteredOrders, key = { it.order.id }) { orderWithItems ->
        OrderTrackingCard(
          orderWithItems = orderWithItems,
          onUpdateStatus = { newStatus -> onUpdateStatus(orderWithItems.order.id, newStatus) },
          onWhatsAppCustomer = {
            WhatsAppShareHelper.openCustomerWhatsApp(context, orderWithItems, language)
          },
        )
      }
    }
  }
}

@Composable
private fun StatGlassTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = Color.White.copy(alpha = 0.16f),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.85f),
        maxLines = 1,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun OrderTrackingCard(
  orderWithItems: OrderWithItems,
  onUpdateStatus: (OrderStatus) -> Unit,
  onWhatsAppCustomer: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val order = orderWithItems.order
  val nextStatus = order.status.next()
  var statusMenuExpanded by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("order_card_${order.orderCode}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Order ID & Status
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = order.orderCode,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${FormatUtils.formatDate(order.createdAt)} • ${strings.itemsCountFmt.format(orderWithItems.items.sumOf { it.quantity })}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OrderStatusChip(status = order.status)
      }

      // Customer Details
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = order.customerName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Phone,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Text(text = order.customerPhone, style = MaterialTheme.typography.bodySmall)
          }
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = order.deliveryAddress,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Line Items
      orderWithItems.items.forEach { line ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ProductImage(
            imageUri = line.imageUri,
            contentDescription = line.localizedName(language),
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(8.dp)),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${line.quantity}× ${line.localizedName(language)}",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
            )
            Text(
              text = "${strings.orderCostLabel} ${FormatUtils.formatRupees(line.basePrice)} → ${FormatUtils.formatRupees(line.sellingPrice)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          ProfitPill(text = "+${FormatUtils.formatRupees(line.lineProfit)}")
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Order Totals
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = strings.totalAmountLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = FormatUtils.formatRupees(order.totalAmount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = strings.orderProfitLabel,
            style = MaterialTheme.typography.labelSmall,
            color = WhatsAppGreen,
          )
          Text(
            text = "+${FormatUtils.formatRupees(order.totalProfit)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = WhatsAppGreen,
          )
        }
      }

      // Actions: WhatsApp Update, Status Dropdown, Quick Next Status
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onWhatsAppCustomer,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, WhatsAppGreen),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Chat,
            contentDescription = strings.customerWhatsAppMsg,
            tint = WhatsAppGreen,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(strings.customerWhatsAppMsg, color = WhatsAppGreen, maxLines = 1)
        }

        Box {
          OutlinedButton(
            onClick = { statusMenuExpanded = true },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("order_status_dropdown_${order.orderCode}"),
          ) {
            Text(strings.orderStatusLabel(order.status), maxLines = 1)
            Icon(
              imageVector = if (statusMenuExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          }
          DropdownMenu(
            expanded = statusMenuExpanded,
            onDismissRequest = { statusMenuExpanded = false },
          ) {
            OrderStatus.entries.forEach { st ->
              DropdownMenuItem(
                text = { Text(strings.orderStatusLabel(st)) },
                onClick = {
                  statusMenuExpanded = false
                  onUpdateStatus(st)
                },
              )
            }
          }
        }

        if (nextStatus != null) {
          Button(
            onClick = { onUpdateStatus(nextStatus) },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("order_next_status_${order.orderCode}"),
          ) {
            Text(
              text = strings.orderStatusLabel(nextStatus),
              maxLines = 1,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
}
