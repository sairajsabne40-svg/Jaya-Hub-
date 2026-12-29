package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.OrderStatus
import com.example.data.model.ProductEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.orderStatusLabel
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MarigoldContainer
import com.example.ui.theme.MarigoldOnContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenLight

@Composable
fun LanguageTogglePill(
  language: AppLanguage,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onToggle,
    shape = CircleShape,
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
    modifier = modifier
      .heightIn(min = 48.dp)
      .testTag("language_toggle_button"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Translate,
        contentDescription = "Switch language",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = if (language == AppLanguage.MR) "मराठी" else "EN",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "|",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
      )
      Text(
        text = if (language == AppLanguage.MR) "EN" else "मराठी",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
      )
    }
  }
}

@Composable
fun StockStatusBadge(
  product: ProductEntity,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val (bg, fg, label) = when {
    !product.isAvailable -> Triple(ErrorContainer, ErrorRed, strings.outOfStock)
    product.isLowStock -> Triple(WarningContainer, WarningAmber, strings.lowStockFmt.format(product.stockQty))
    else -> Triple(WhatsAppGreenLight, WhatsAppGreen, strings.inStock)
  }
  Surface(
    color = bg,
    shape = RoundedCornerShape(8.dp),
    modifier = modifier,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun OrderStatusChip(
  status: OrderStatus,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val (bg, fg) = when (status) {
    OrderStatus.PENDING -> WarningContainer to WarningAmber
    OrderStatus.CONFIRMED -> MarigoldContainer to MarigoldOnContainer
    OrderStatus.SHIPPED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
    OrderStatus.DELIVERED -> WhatsAppGreenLight to WhatsAppGreen
  }
  Surface(
    color = bg,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier,
  ) {
    Text(
      text = strings.orderStatusLabel(status),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun QuantityStepper(
  quantity: Int,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  modifier: Modifier = Modifier,
  incrementEnabled: Boolean = true,
  decrementTag: String = "qty_decrement",
  incrementTag: String = "qty_increment",
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onDecrement,
        modifier = Modifier.testTag(decrementTag),
      ) {
        Icon(
          imageVector = Icons.Rounded.Remove,
          contentDescription = "Decrease quantity",
          modifier = Modifier.size(18.dp),
        )
      }
      Text(
        text = quantity.toString(),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 6.dp),
      )
      IconButton(
        onClick = onIncrement,
        enabled = incrementEnabled,
        modifier = Modifier.testTag(incrementTag),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = "Increase quantity",
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun ProfitPill(
  text: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = WhatsAppGreenLight,
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = WhatsAppGreen,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun EmptyStatePanel(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 32.dp, vertical = 48.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .size(72.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(34.dp),
      )
    }
    Spacer(Modifier.height(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      textAlign = TextAlign.Center,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(Modifier.height(20.dp))
      Button(
        onClick = onAction,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Text(text = actionLabel, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}
