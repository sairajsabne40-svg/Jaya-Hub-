package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ProductEntity
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.categoryLabel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ProductImage
import com.example.ui.components.StockStatusBadge
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MarigoldSecondary
import com.example.ui.theme.OnWhatsAppGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenLight
import com.example.util.FormatUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
  product: ProductEntity,
  sellerPhone: String,
  sellerNote: String,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onToggleLanguage: () -> Unit,
  onAddToCart: (sellingPrice: Int) -> Unit,
  onSaveSellerContact: (phone: String, note: String) -> Unit,
  onGenericShare: (sellingPrice: Int) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  BackHandler(onBack = onBack)

  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current

  var sellingPrice by remember(product.id) { mutableIntStateOf(product.suggestedSellingPrice) }
  var priceInput by remember(product.id) { mutableStateOf(product.suggestedSellingPrice.toString()) }
  var showWhatsAppSheet by remember { mutableStateOf(false) }

  val effectivePrice = sellingPrice.coerceAtLeast(product.basePrice)
  val profit = effectivePrice - product.basePrice
  val marginPct = FormatUtils.marginPercent(product.basePrice, effectivePrice)
  val belowBase = (priceInput.toIntOrNull() ?: 0) < product.basePrice

  val pagerState = rememberPagerState(pageCount = { 3 })
  val highlights = product.localizedHighlights(language)

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 1.dp,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("detail_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.back,
              )
            }
            Text(
              text = strings.productDetails,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            IconButton(
              onClick = { onGenericShare(effectivePrice) },
              modifier = Modifier.testTag("detail_share_top_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = strings.shareProduct,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Button(
            onClick = { showWhatsAppSheet = true },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = WhatsAppGreen,
              contentColor = OnWhatsAppGreen,
            ),
            contentPadding = PaddingValues(horizontal = 14.dp),
            modifier = Modifier
              .heightIn(min = 52.dp)
              .testTag("detail_whatsapp_bottom_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Chat,
              contentDescription = strings.shareOnWhatsApp,
              modifier = Modifier.size(20.dp),
            )
          }
          Button(
            onClick = { onAddToCart(effectivePrice) },
            enabled = product.isAvailable,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
              .testTag("detail_add_to_cart_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddShoppingCart,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = if (product.isAvailable) {
                strings.addToCartAtFmt.format(FormatUtils.formatRupees(effectivePrice))
              } else {
                strings.currentlyOutOfStock
              },
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState()),
    ) {
      // Multi-photo Swipeable Gallery
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        HorizontalPager(
          state = pagerState,
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(22.dp)),
        ) { page ->
          when (page) {
            0 -> {
              ProductImage(
                imageUri = product.imageUri,
                contentDescription = product.localizedName(language),
                modifier = Modifier.fillMaxSize(),
              )
            }
            1 -> {
              Box(modifier = Modifier.fillMaxSize()) {
                ProductImage(
                  imageUri = product.imageUri,
                  contentDescription = product.localizedName(language),
                  modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                      scaleX = 1.32f
                      scaleY = 1.32f
                    },
                )
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                      )
                    )
                    .padding(18.dp),
                  contentAlignment = Alignment.BottomStart,
                ) {
                  Column {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = Color(0xFFFFE082),
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = strings.trustedQualitySlideTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                      )
                    }
                    Text(
                      text = strings.trustedQualitySlideSub,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color.White.copy(alpha = 0.9f),
                    )
                  }
                }
              }
            }
            else -> {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    Brush.linearGradient(
                      listOf(EmeraldPrimary, Color(0xFF147A63), WhatsAppGreen)
                    )
                  )
                  .padding(18.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                  modifier = Modifier.fillMaxSize(),
                ) {
                  ProductImage(
                    imageUri = product.imageUri,
                    contentDescription = product.localizedName(language),
                    modifier = Modifier
                      .size(120.dp)
                      .clip(RoundedCornerShape(16.dp)),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Surface(
                      color = Color.White.copy(alpha = 0.22f),
                      shape = RoundedCornerShape(8.dp),
                    ) {
                      Text(
                        text = strings.readyToShareSlideTitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                      text = FormatUtils.formatRupees(effectivePrice),
                      style = MaterialTheme.typography.headlineMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                      text = strings.readyToShareSlideSub,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color.White.copy(alpha = 0.92f),
                    )
                  }
                }
              }
            }
          }
        }

        // Photo count chip
        Surface(
          color = Color.Black.copy(alpha = 0.6f),
          shape = CircleShape,
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(12.dp),
        ) {
          Text(
            text = strings.photoSlideLabelFmt.format(pagerState.currentPage + 1, 3),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      // Page Indicator Dots
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(3) { index ->
          val active = pagerState.currentPage == index
          Box(
            modifier = Modifier
              .padding(horizontal = 4.dp)
              .height(7.dp)
              .width(if (active) 22.dp else 7.dp)
              .clip(CircleShape)
              .background(
                if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline
              ),
          )
        }
      }

      // Core Product Header
      Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = strings.categoryLabel(product.category),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            StockStatusBadge(product = product)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = MarigoldSecondary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(3.dp))
            Text(
              text = "%.1f".format(product.rating),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Spacer(Modifier.height(10.dp))
        Text(
          text = product.localizedName(language),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (product.sku.isNotBlank()) {
          Spacer(Modifier.height(2.dp))
          Text(
            text = "SKU: ${product.sku}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(Modifier.height(16.dp))

        // Reseller Margin & Selling Price Calculator Card
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.resellerMarginTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = strings.resellerMarginSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = WhatsAppGreenLight,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = WhatsAppGreen,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = strings.marginPercentFmt.format(marginPct),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = WhatsAppGreen,
                  )
                }
              }
            }

            Spacer(Modifier.height(14.dp))

            // Wholesale vs Selling Price vs Profit Comparison
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = strings.baseWholesalePrice,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = FormatUtils.formatRupees(product.basePrice),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = strings.yourSellingPrice,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = FormatUtils.formatRupees(effectivePrice),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = strings.yourProfit,
                  style = MaterialTheme.typography.labelSmall,
                  color = WhatsAppGreen,
                )
                Text(
                  text = "+${FormatUtils.formatRupees(profit)}",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = WhatsAppGreen,
                )
              }
            }

            Spacer(Modifier.height(12.dp))

            // Quick Margin Preset Chips
            Text(
              text = strings.quickMargin,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf(50, 100, 150, 200, 300).forEach { margin ->
                val target = product.basePrice + margin
                FilterChip(
                  selected = effectivePrice == target,
                  onClick = {
                    sellingPrice = target
                    priceInput = target.toString()
                  },
                  label = { Text("+₹$margin", fontWeight = FontWeight.SemiBold) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                  ),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("margin_chip_$margin"),
                )
              }
            }

            Spacer(Modifier.height(10.dp))

            // Custom Selling Price Input + Stepper
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
              ) {
                IconButton(
                  onClick = {
                    val next = (effectivePrice - 20).coerceAtLeast(product.basePrice)
                    sellingPrice = next
                    priceInput = next.toString()
                  },
                  enabled = effectivePrice > product.basePrice,
                ) {
                  Icon(Icons.Rounded.Remove, contentDescription = "Decrease price")
                }
              }
              OutlinedTextField(
                value = priceInput,
                onValueChange = { raw ->
                  val digits = raw.filter { it.isDigit() }.take(6)
                  priceInput = digits
                  val parsed = digits.toIntOrNull()
                  if (parsed != null && parsed >= product.basePrice) {
                    sellingPrice = parsed
                  }
                },
                label = { Text(strings.customPriceHint) },
                prefix = { Text("₹ ") },
                isError = belowBase,
                supportingText = if (belowBase) {
                  { Text("${strings.priceBelowBaseError} (${FormatUtils.formatRupees(product.basePrice)})") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                  .weight(1f)
                  .testTag("custom_selling_price_input"),
              )
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
              ) {
                IconButton(
                  onClick = {
                    val next = effectivePrice + 20
                    sellingPrice = next
                    priceInput = next.toString()
                  },
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Increase price")
                }
              }
            }
          }
        }

        Spacer(Modifier.height(14.dp))

        // Prominent WhatsApp & General Share Buttons
        Button(
          onClick = { showWhatsAppSheet = true },
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = WhatsAppGreen,
            contentColor = OnWhatsAppGreen,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .testTag("share_whatsapp_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Chat,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(10.dp))
          Text(
            text = strings.shareOnWhatsApp,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
          onClick = { onGenericShare(effectivePrice) },
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("share_product_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = strings.shareProduct,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        Spacer(Modifier.height(20.dp))

        // Highlights
        if (highlights.isNotEmpty()) {
          Text(
            text = strings.highlightsTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Spacer(Modifier.height(8.dp))
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              highlights.forEach { bullet ->
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = bullet,
                    style = MaterialTheme.typography.bodyMedium,
                  )
                }
              }
            }
          }
          Spacer(Modifier.height(16.dp))
        }

        // Description
        Text(
          text = strings.descriptionTitle,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = product.localizedDescription(language),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
      }
    }
  }

  if (showWhatsAppSheet) {
    WhatsAppShareSheet(
      product = product,
      sellingPrice = effectivePrice,
      initialSellerPhone = sellerPhone,
      initialSellerNote = sellerNote,
      onDismiss = { showWhatsAppSheet = false },
      onSaveSellerContact = onSaveSellerContact,
      onShowMessage = onShowMessage,
    )
  }
}
