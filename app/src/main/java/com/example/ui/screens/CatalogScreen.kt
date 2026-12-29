package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.categoryLabel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ProductImage
import com.example.ui.components.ProfitPill
import com.example.ui.components.StockStatusBadge
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MarigoldSecondary
import com.example.ui.viewmodel.CatalogFilterState
import com.example.ui.viewmodel.CatalogSort
import com.example.util.FormatUtils

@Composable
fun CatalogScreen(
  products: List<ProductEntity>,
  allProducts: List<ProductEntity>,
  filterState: CatalogFilterState,
  onToggleLanguage: () -> Unit,
  onSearchChange: (String) -> Unit,
  onSelectCategory: (ProductCategory?) -> Unit,
  onToggleFeaturedOnly: () -> Unit,
  onToggleInStockOnly: () -> Unit,
  onSelectSort: (CatalogSort) -> Unit,
  onClearFilters: () -> Unit,
  onProductClick: (ProductEntity) -> Unit,
  onQuickAdd: (ProductEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val featuredDeals = allProducts.filter { it.isFeatured && it.isAvailable }.take(5)
  val showHero = filterState.query.isBlank() && filterState.selectedCategory == null && !filterState.featuredOnly && featuredDeals.isNotEmpty()

  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 162.dp),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = modifier.fillMaxSize(),
  ) {
    // Brand Header
    item(span = { GridItemSpan(maxLineSpan) }) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val logoPreviewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.ic_jayahub_logo)
          } else null
          Surface(
            color = Color.Black,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.size(46.dp),
          ) {
            AsyncImage(
              model = R.drawable.ic_jayahub_logo,
              contentDescription = strings.appName,
              placeholder = logoPreviewPainter,
              error = logoPreviewPainter,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Column {
            Text(
              text = strings.appName,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = strings.tagline,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        LanguageTogglePill(language = language, onToggle = onToggleLanguage)
      }
    }

    // Search Bar
    item(span = { GridItemSpan(maxLineSpan) }) {
      OutlinedTextField(
        value = filterState.query,
        onValueChange = onSearchChange,
        placeholder = {
          Text(
            text = strings.searchHint,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          if (filterState.query.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("catalog_search_input"),
      )
    }

    // Category Chips Row
    item(span = { GridItemSpan(maxLineSpan) }) {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        item {
          CategoryPill(
            label = strings.allCategories,
            icon = Icons.Rounded.ShoppingBag,
            selected = filterState.selectedCategory == null,
            onClick = { onSelectCategory(null) },
            testTag = "category_all",
          )
        }
        items(ProductCategory.entries) { category ->
          CategoryPill(
            label = strings.categoryLabel(category),
            icon = categoryIcon(category),
            selected = filterState.selectedCategory == category,
            onClick = {
              onSelectCategory(if (filterState.selectedCategory == category) null else category)
            },
            testTag = "category_${category.key}",
          )
        }
      }
    }

    // Featured Deals Hero Banner + Horizontal Cards
    if (showHero) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          FeaturedHeroBanner(
            title = strings.featuredDeals,
            subtitle = strings.featuredSubtitle,
            ctaLabel = strings.shopNow,
            featuredCount = featuredDeals.size,
            onExploreClick = onToggleFeaturedOnly,
          )
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(featuredDeals, key = { "feat_${it.id}" }) { product ->
              FeaturedDealMiniCard(
                product = product,
                language = language,
                onClick = { onProductClick(product) },
              )
            }
          }
        }
      }
    }

    // Filter & Sort Strip
    item(span = { GridItemSpan(maxLineSpan) }) {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        item {
          FilterChip(
            selected = filterState.featuredOnly,
            onClick = onToggleFeaturedOnly,
            label = { Text(strings.filterFeatured) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.LocalOffer,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
              selectedLeadingIconColor = MaterialTheme.colorScheme.secondary,
            ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("filter_deals_chip"),
          )
        }
        item {
          FilterChip(
            selected = filterState.inStockOnly,
            onClick = onToggleInStockOnly,
            label = { Text(strings.filterInStock) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("filter_instock_chip"),
          )
        }
        items(CatalogSort.entries) { sort ->
          val label = when (sort) {
            CatalogSort.POPULAR -> strings.sortPopular
            CatalogSort.PRICE_LOW -> strings.sortPriceLow
            CatalogSort.MARGIN_HIGH -> strings.sortMarginHigh
          }
          FilterChip(
            selected = filterState.sort == sort,
            onClick = { onSelectSort(sort) },
            label = { Text(label) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
    }

    // Product Grid
    if (products.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        EmptyStatePanel(
          icon = Icons.Rounded.SearchOff,
          title = strings.noProductsMatch,
          subtitle = strings.noProductsMatchHint,
          actionLabel = strings.clearFilters,
          onAction = onClearFilters,
        )
      }
    } else {
      items(products, key = { it.id }) { product ->
        ProductGridCard(
          product = product,
          language = language,
          onClick = { onProductClick(product) },
          onQuickAdd = { onQuickAdd(product) },
        )
      }
    }
  }
}

@Composable
private fun CategoryPill(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = if (selected) 2.dp else 0.dp,
    modifier = Modifier
      .heightIn(min = 48.dp)
      .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun FeaturedHeroBanner(
  title: String,
  subtitle: String,
  ctaLabel: String,
  featuredCount: Int,
  onExploreClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(
            EmeraldPrimary,
            Color(0xFF147560),
            MarigoldSecondary.copy(alpha = 0.92f),
          )
        )
      )
      .clickable(onClick = onExploreClick)
      .padding(horizontal = 18.dp, vertical = 16.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Surface(
          color = Color.White.copy(alpha = 0.2f),
          shape = CircleShape,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = Color(0xFFFFE082),
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "$featuredCount ${LocalAppStrings.current.dealBadge}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
        Spacer(Modifier.height(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.9f),
        )
      }
      Spacer(Modifier.width(12.dp))
      Surface(
        onClick = onExploreClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
          Text(
            text = ctaLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun FeaturedDealMiniCard(
  product: ProductEntity,
  language: AppLanguage,
  onClick: () -> Unit,
) {
  val strings = LocalAppStrings.current
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .width(210.dp)
      .testTag("featured_card_${product.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(8.dp),
    ) {
      ProductImage(
        imageUri = product.imageUri,
        contentDescription = product.localizedName(language),
        modifier = Modifier
          .size(68.dp)
          .clip(RoundedCornerShape(12.dp)),
      )
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = product.localizedName(language),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = FormatUtils.formatRupees(product.basePrice),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(2.dp))
        ProfitPill(text = "${strings.earnBadgePrefix} +${FormatUtils.formatRupees(product.defaultMargin)}")
      }
    }
  }
}

@Composable
private fun ProductGridCard(
  product: ProductEntity,
  language: AppLanguage,
  onClick: () -> Unit,
  onQuickAdd: () -> Unit,
) {
  val strings = LocalAppStrings.current
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("product_card_${product.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(4f / 3f),
      ) {
        ProductImage(
          imageUri = product.imageUri,
          contentDescription = product.localizedName(language),
          modifier = Modifier.fillMaxSize(),
        )
        if (product.isFeatured) {
          Surface(
            color = MarigoldSecondary,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(8.dp),
          ) {
            Text(
              text = strings.dealBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }
        }
        Surface(
          color = Color.Black.copy(alpha = 0.62f),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = Color(0xFFFFD54F),
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = "%.1f".format(product.rating),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Column(modifier = Modifier.padding(10.dp)) {
        StockStatusBadge(product = product)
        Spacer(Modifier.height(6.dp))
        Text(
          text = product.localizedName(language),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          minLines = 2,
        )
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text = strings.wholesaleLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = FormatUtils.formatRupees(product.basePrice),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          ProfitPill(text = "+${FormatUtils.formatRupees(product.defaultMargin)}")
        }
        Spacer(Modifier.height(8.dp))
        Button(
          onClick = onQuickAdd,
          enabled = product.isAvailable,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("quick_add_${product.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AddShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (product.isAvailable) strings.addShort else strings.outOfStock,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }
      }
    }
  }
}

private fun categoryIcon(category: ProductCategory): ImageVector = when (category) {
  ProductCategory.CLOTHING -> Icons.Rounded.Checkroom
  ProductCategory.ACCESSORIES -> Icons.Rounded.Watch
  ProductCategory.HOME -> Icons.Rounded.Home
  ProductCategory.ESSENTIALS -> Icons.Rounded.Inventory2
}
