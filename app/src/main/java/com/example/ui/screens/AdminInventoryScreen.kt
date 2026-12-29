package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.categoryLabel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ProductImage
import com.example.ui.components.ProfitPill
import com.example.ui.components.StockStatusBadge
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.FormatUtils

@Composable
fun AdminInventoryScreen(
  products: List<ProductEntity>,
  query: String,
  onToggleLanguage: () -> Unit,
  onQueryChange: (String) -> Unit,
  onSaveProduct: (ProductEntity, () -> Unit) -> Unit,
  onAdjustStock: (ProductEntity, Int) -> Unit,
  onToggleOutOfStock: (ProductEntity, Boolean) -> Unit,
  onDeleteProduct: (ProductEntity, () -> Unit) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current

  var editorProduct by remember { mutableStateOf<ProductEntity?>(null) }
  var isEditorOpen by remember { mutableStateOf(false) }
  var productToDelete by remember { mutableStateOf<ProductEntity?>(null) }

  val filtered = remember(products, query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) products
    else products.filter {
      it.nameEn.lowercase().contains(q) ||
        it.nameMr.lowercase().contains(q) ||
        it.sku.lowercase().contains(q)
    }
  }

  val lowStockCount = products.count { it.isLowStock }
  val outCount = products.count { !it.isAvailable }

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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.inventoryTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = strings.savedOfflineNote,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        LanguageTogglePill(language = language, onToggle = onToggleLanguage)
      }
    }

    // Inventory Stats Row
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        InventoryStatCard(
          label = strings.totalProductsStat,
          value = products.size.toString(),
          bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          fg = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
        InventoryStatCard(
          label = strings.lowStockStat,
          value = lowStockCount.toString(),
          bg = WarningContainer,
          fg = WarningAmber,
          modifier = Modifier.weight(1f),
        )
        InventoryStatCard(
          label = strings.outOfStockStat,
          value = outCount.toString(),
          bg = ErrorContainer,
          fg = ErrorRed,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Add New Product Button
    item {
      Button(
        onClick = {
          editorProduct = null
          isEditorOpen = true
        },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("admin_add_product_button"),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(
          text = strings.addNewProduct,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    // Search Bar
    item {
      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(strings.searchInventoryHint) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_search_input"),
      )
    }

    // Inventory Product Cards
    items(filtered, key = { it.id }) { product ->
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_product_${product.id}"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ProductImage(
              imageUri = product.imageUri,
              contentDescription = product.localizedName(language),
              modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = product.localizedName(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(Modifier.height(4.dp))
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${strings.wholesaleLabel}: ${FormatUtils.formatRupees(product.basePrice)}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                )
                ProfitPill(text = "+${FormatUtils.formatRupees(product.defaultMargin)}")
              }
              Spacer(Modifier.height(4.dp))
              StockStatusBadge(product = product)
            }
          }

          // Quick Stock Controls & Edit/Delete
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onAdjustStock(product, -1) },
                  enabled = product.stockQty > 0,
                ) {
                  Icon(Icons.Rounded.Remove, contentDescription = "Decrease stock", modifier = Modifier.size(18.dp))
                }
                Text(
                  text = "${strings.stockLabel}: ${product.stockQty}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 4.dp),
                )
                IconButton(onClick = { onAdjustStock(product, 1) }) {
                  Icon(Icons.Rounded.Add, contentDescription = "Increase stock", modifier = Modifier.size(18.dp))
                }
              }
            }
            Row {
              IconButton(
                onClick = {
                  editorProduct = product
                  isEditorOpen = true
                },
                modifier = Modifier.testTag("admin_edit_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Edit,
                  contentDescription = strings.edit,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              IconButton(
                onClick = { productToDelete = product },
                modifier = Modifier.testTag("admin_delete_${product.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = strings.delete,
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }

          // Toggle Out of Stock
          OutlinedButton(
            onClick = { onToggleOutOfStock(product, product.isAvailable) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
              1.dp,
              if (product.isAvailable) ErrorRed.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("admin_toggle_stock_${product.id}"),
          ) {
            Text(
              text = if (product.isAvailable) strings.markOutOfStock else strings.markInStock,
              color = if (product.isAvailable) ErrorRed else MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }
  }

  if (isEditorOpen) {
    ProductEditorSheet(
      existing = editorProduct,
      onDismiss = { isEditorOpen = false },
      onSave = { product ->
        onSaveProduct(product) {
          isEditorOpen = false
          onShowMessage(strings.productSavedSnack)
        }
      },
    )
  }

  productToDelete?.let { prod ->
    AlertDialog(
      onDismissRequest = { productToDelete = null },
      title = { Text(strings.deleteConfirmTitle) },
      text = { Text(strings.deleteConfirmBody) },
      confirmButton = {
        Button(
          onClick = {
            productToDelete = null
            onDeleteProduct(prod) {
              onShowMessage(strings.productDeletedSnack)
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
        ) {
          Text(strings.delete)
        }
      },
      dismissButton = {
        TextButton(onClick = { productToDelete = null }) {
          Text(strings.cancel)
        }
      },
    )
  }
}

@Composable
private fun InventoryStatCard(
  label: String,
  value: String,
  bg: androidx.compose.ui.graphics.Color,
  fg: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = bg,
    shape = RoundedCornerShape(16.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = fg,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg.copy(alpha = 0.9f),
        maxLines = 1,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorSheet(
  existing: ProductEntity?,
  onDismiss: () -> Unit,
  onSave: (ProductEntity) -> Unit,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var nameEn by remember(existing) { mutableStateOf(existing?.nameEn ?: "") }
  var nameMr by remember(existing) { mutableStateOf(existing?.nameMr ?: "") }
  var category by remember(existing) { mutableStateOf(existing?.category ?: ProductCategory.CLOTHING) }
  var basePrice by remember(existing) { mutableStateOf(existing?.basePrice?.toString() ?: "") }
  var margin by remember(existing) { mutableStateOf(existing?.defaultMargin?.toString() ?: "100") }
  var stockQty by remember(existing) { mutableStateOf(existing?.stockQty?.toString() ?: "10") }
  var descEn by remember(existing) { mutableStateOf(existing?.descriptionEn ?: "") }
  var descMr by remember(existing) { mutableStateOf(existing?.descriptionMr ?: "") }
  var isFeatured by remember(existing) { mutableStateOf(existing?.isFeatured ?: false) }
  var imageUri by remember(existing) {
    mutableStateOf(existing?.imageUri ?: defaultDrawableForCategory(category))
  }
  var validationError by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      try {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      } catch (_: SecurityException) {
        // Picker URI still readable for current session if persistable not granted
      }
      imageUri = uri.toString()
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (existing == null) strings.addNewProduct else strings.editProduct,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      // Photo Picker Row
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ProductImage(
          imageUri = imageUri,
          contentDescription = "Selected product photo",
          modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
        )
        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (imageUri.startsWith("drawable:")) strings.pickPhoto else strings.changePhoto)
        }
      }

      // Preset Category Thumbnails
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
          "drawable:img_clothing_kurti",
          "drawable:img_accessories_watch",
          "drawable:img_home_copper",
          "drawable:img_essentials_kit",
        ).forEach { preset ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            border = if (imageUri == preset) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .size(52.dp)
              .clickable { imageUri = preset },
          ) {
            ProductImage(imageUri = preset, contentDescription = preset, modifier = Modifier.fillMaxSize())
          }
        }
      }

      OutlinedTextField(
        value = nameEn,
        onValueChange = {
          nameEn = it
          validationError = null
        },
        label = { Text(strings.prodNameEnLabel) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("editor_name_en"),
      )
      OutlinedTextField(
        value = nameMr,
        onValueChange = {
          nameMr = it
          validationError = null
        },
        label = { Text(strings.prodNameMrLabel) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("editor_name_mr"),
      )

      Text(
        text = strings.categoryLabel,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ProductCategory.entries.forEach { cat ->
          FilterChip(
            selected = category == cat,
            onClick = {
              category = cat
              if (existing == null && imageUri.startsWith("drawable:")) {
                imageUri = defaultDrawableForCategory(cat)
              }
            },
            label = { Text(strings.categoryLabel(cat)) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = basePrice,
          onValueChange = {
            basePrice = it.filter { ch -> ch.isDigit() }.take(6)
            validationError = null
          },
          label = { Text(strings.basePriceLabel) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("editor_base_price"),
        )
        OutlinedTextField(
          value = margin,
          onValueChange = { margin = it.filter { ch -> ch.isDigit() }.take(5) },
          label = { Text(strings.defaultMarginLabel) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = stockQty,
          onValueChange = { stockQty = it.filter { ch -> ch.isDigit() }.take(5) },
          label = { Text(strings.stockQtyLabel) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(0.85f),
        )
      }

      OutlinedTextField(
        value = descEn,
        onValueChange = { descEn = it },
        label = { Text(strings.descEnLabel) },
        minLines = 2,
        maxLines = 3,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = descMr,
        onValueChange = { descMr = it },
        label = { Text(strings.descMrLabel) },
        minLines = 2,
        maxLines = 3,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(text = strings.featuredDealToggle, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
      }

      validationError?.let { err ->
        Text(
          text = err,
          style = MaterialTheme.typography.bodySmall,
          color = ErrorRed,
          fontWeight = FontWeight.Medium,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.4f)
            .heightIn(min = 52.dp),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            val cleanEn = nameEn.trim().ifBlank { nameMr.trim() }
            val cleanMr = nameMr.trim().ifBlank { nameEn.trim() }
            val parsedBase = basePrice.toIntOrNull() ?: 0
            val parsedMargin = margin.toIntOrNull() ?: 100
            val parsedStock = stockQty.toIntOrNull() ?: 0

            if (cleanEn.isBlank()) {
              validationError = strings.errProductNameRequired
              return@Button
            }
            if (parsedBase <= 0) {
              validationError = strings.errPriceInvalid
              return@Button
            }

            val updated = ProductEntity(
              id = existing?.id ?: 0L,
              nameEn = cleanEn,
              nameMr = cleanMr,
              categoryKey = category.key,
              basePrice = parsedBase,
              defaultMargin = parsedMargin.coerceAtLeast(0),
              stockQty = parsedStock.coerceAtLeast(0),
              markedOutOfStock = parsedStock <= 0,
              isFeatured = isFeatured,
              descriptionEn = descEn.trim().ifBlank { descMr.trim().ifBlank { cleanEn } },
              descriptionMr = descMr.trim().ifBlank { descEn.trim().ifBlank { cleanMr } },
              highlightsEn = existing?.highlightsEn ?: "Quality Checked|Ready to Resell",
              highlightsMr = existing?.highlightsMr ?: "उत्तम गुणवत्ता|त्वरित डिलिव्हरी",
              imageUri = imageUri,
              sku = existing?.sku?.ifBlank { "JH-${(100..999).random()}" } ?: "JH-${(100..999).random()}",
              rating = existing?.rating ?: 4.7f,
              createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            )
            onSave(updated)
          },
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .weight(0.6f)
            .heightIn(min = 52.dp)
            .testTag("editor_save_button"),
        ) {
          Text(strings.saveProduct, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

private fun defaultDrawableForCategory(category: ProductCategory): String = when (category) {
  ProductCategory.CLOTHING -> "drawable:img_clothing_kurti"
  ProductCategory.ACCESSORIES -> "drawable:img_accessories_watch"
  ProductCategory.HOME -> "drawable:img_home_copper"
  ProductCategory.ESSENTIALS -> "drawable:img_essentials_kit"
}
