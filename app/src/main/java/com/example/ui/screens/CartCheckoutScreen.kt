package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItemWithProduct
import com.example.data.model.OrderEntity
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ProductImage
import com.example.ui.components.ProfitPill
import com.example.ui.components.QuantityStepper
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenLight
import com.example.util.FormatUtils

@Composable
fun CartCheckoutScreen(
  cartItems: List<CartItemWithProduct>,
  onToggleLanguage: () -> Unit,
  onBrowseCatalog: () -> Unit,
  onUpdateQty: (CartItemWithProduct, Int) -> Unit,
  onRemoveItem: (Long) -> Unit,
  onPlaceOrder: (name: String, phone: String, address: String, onSuccess: (OrderEntity) -> Unit) -> Unit,
  onViewOrders: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current

  var customerName by remember { mutableStateOf("") }
  var customerPhone by remember { mutableStateOf("") }
  var deliveryAddress by remember { mutableStateOf("") }

  var nameError by remember { mutableStateOf<String?>(null) }
  var phoneError by remember { mutableStateOf<String?>(null) }
  var addressError by remember { mutableStateOf<String?>(null) }
  var confirmedOrder by remember { mutableStateOf<OrderEntity?>(null) }

  val subtotal = cartItems.sumOf { it.lineTotal }
  val totalProfit = cartItems.sumOf { it.lineProfit }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Top Header
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.cartTitle,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        LanguageTogglePill(language = language, onToggle = onToggleLanguage)
      }
    }

    if (cartItems.isEmpty()) {
      item {
        EmptyStatePanel(
          icon = Icons.Rounded.ShoppingBag,
          title = strings.emptyCartTitle,
          subtitle = strings.emptyCartHint,
          actionLabel = strings.browseCatalog,
          onAction = onBrowseCatalog,
        )
      }
    } else {
      // Cart Items
      items(cartItems, key = { it.cartItem.id }) { item ->
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.product.id}"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ProductImage(
              imageUri = item.product.imageUri,
              contentDescription = item.product.localizedName(language),
              modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Text(
                  text = item.product.localizedName(language),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { onRemoveItem(item.cartItem.id) },
                  modifier = Modifier.testTag("remove_cart_${item.product.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove item",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${strings.sellingPriceShort}: ${FormatUtils.formatRupees(item.cartItem.sellingPrice)}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                ProfitPill(
                  text = "${strings.profitShort} +${FormatUtils.formatRupees(item.lineProfit)}"
                )
              }
              Spacer(Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                QuantityStepper(
                  quantity = item.cartItem.quantity,
                  onDecrement = { onUpdateQty(item, item.cartItem.quantity - 1) },
                  onIncrement = { onUpdateQty(item, item.cartItem.quantity + 1) },
                  incrementEnabled = item.cartItem.quantity < item.product.stockQty.coerceAtLeast(1),
                )
                Text(
                  text = FormatUtils.formatRupees(item.lineTotal),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      // Customer Delivery Details Form
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = strings.deliveryDetailsTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            OutlinedTextField(
              value = customerName,
              onValueChange = {
                customerName = it
                nameError = null
              },
              label = { Text(strings.customerNameLabel) },
              leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
              isError = nameError != null,
              supportingText = nameError?.let { err -> { Text(err) } },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_name_input"),
            )
            OutlinedTextField(
              value = customerPhone,
              onValueChange = { raw ->
                customerPhone = raw.filter { it.isDigit() }.take(10)
                phoneError = null
              },
              label = { Text(strings.customerPhoneLabel) },
              leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
              isError = phoneError != null,
              supportingText = phoneError?.let { err -> { Text(err) } },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_phone_input"),
            )
            OutlinedTextField(
              value = deliveryAddress,
              onValueChange = {
                deliveryAddress = it
                addressError = null
              },
              label = { Text(strings.deliveryAddressLabel) },
              leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
              isError = addressError != null,
              supportingText = addressError?.let { err -> { Text(err) } },
              minLines = 2,
              maxLines = 4,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_address_input"),
            )
          }
        }
      }

      // Order Summary Card
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.orderSummaryTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            SummaryRow(label = strings.subtotalLabel, value = FormatUtils.formatRupees(subtotal))
            SummaryRow(
              label = strings.deliveryFeeLabel,
              value = strings.freeLabel,
              valueColor = WhatsAppGreen,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.totalAmountLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = FormatUtils.formatRupees(subtotal),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = WhatsAppGreenLight,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = strings.totalProfitLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = WhatsAppGreen,
                )
                Text(
                  text = "+${FormatUtils.formatRupees(totalProfit)}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = WhatsAppGreen,
                )
              }
            }
          }
        }
      }

      // Place Order CTA
      item {
        Button(
          onClick = {
            var valid = true
            if (customerName.trim().length < 2) {
              nameError = strings.errNameRequired
              valid = false
            }
            if (customerPhone.filter { it.isDigit() }.length != 10) {
              phoneError = strings.errPhoneInvalid
              valid = false
            }
            if (deliveryAddress.trim().length < 6) {
              addressError = strings.errAddressRequired
              valid = false
            }
            if (valid) {
              onPlaceOrder(customerName, customerPhone, deliveryAddress) { order ->
                confirmedOrder = order
                customerName = ""
                customerPhone = ""
                deliveryAddress = ""
              }
            }
          },
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("place_order_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ShoppingCartCheckout,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "${strings.placeOrderCta} • ${FormatUtils.formatRupees(subtotal)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }

  confirmedOrder?.let { order ->
    AlertDialog(
      onDismissRequest = { confirmedOrder = null },
      icon = {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = WhatsAppGreen,
          modifier = Modifier.size(40.dp),
        )
      },
      title = {
        Text(text = strings.orderSuccessTitle, fontWeight = FontWeight.Bold)
      },
      text = {
        Text(
          text = strings.orderSuccessBodyFmt.format(
            order.orderCode,
            FormatUtils.formatRupees(order.totalProfit),
          )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            confirmedOrder = null
            onViewOrders()
          },
          modifier = Modifier.testTag("dialog_view_orders_button"),
        ) {
          Text(strings.viewOrders)
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            confirmedOrder = null
            onBrowseCatalog()
          },
        ) {
          Text(strings.continueShopping)
        }
      },
    )
  }
}

@Composable
private fun SummaryRow(
  label: String,
  value: String,
  valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      color = valueColor,
    )
  }
}
