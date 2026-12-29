package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.screens.AdminInventoryScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.JayaHubTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.StoreViewModel
import com.example.util.ShareMessageLanguage
import com.example.util.WhatsAppShareHelper
import com.example.util.WhatsAppShareOptions
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val viewModel: StoreViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val language by viewModel.language.collectAsStateWithLifecycle()
      val appStrings = remember(language) { stringsFor(language) }

      CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAppStrings provides appStrings,
      ) {
        JayaHubTheme(isMarathi = language == AppLanguage.MR) {
          JayaHubApp(viewModel = viewModel)
        }
      }
    }
  }
}

private data class NavDestination(
  val tab: MainTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
private fun JayaHubApp(viewModel: StoreViewModel) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val products by viewModel.products.collectAsStateWithLifecycle()
  val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
  val filterState by viewModel.catalogFilter.collectAsStateWithLifecycle()
  val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()
  val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
  val orders by viewModel.orders.collectAsStateWithLifecycle()
  val orderStatusFilter by viewModel.orderStatusFilter.collectAsStateWithLifecycle()
  val inventoryQuery by viewModel.inventoryQuery.collectAsStateWithLifecycle()
  val sellerPhone by viewModel.sellerPhone.collectAsStateWithLifecycle()
  val sellerNote by viewModel.sellerNote.collectAsStateWithLifecycle()

  val totalCartCount = cartItems.sumOf { it.cartItem.quantity }

  val showSnack: (String) -> Unit = { msg ->
    scope.launch {
      snackbarHostState.showSnackbar(msg)
    }
  }

  val destinations = remember(strings) {
    listOf(
      NavDestination(MainTab.CATALOG, strings.navCatalog, Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_catalog"),
      NavDestination(MainTab.CART, strings.navCart, Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_cart"),
      NavDestination(MainTab.ORDERS, strings.navOrders, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
      NavDestination(MainTab.INVENTORY, strings.navInventory, Icons.Rounded.Inventory2, Icons.Outlined.Inventory2, "nav_inventory"),
    )
  }

  val detailProduct = selectedProduct
  if (detailProduct != null) {
    ProductDetailScreen(
      product = detailProduct,
      sellerPhone = sellerPhone,
      sellerNote = sellerNote,
      snackbarHostState = snackbarHostState,
      onBack = { viewModel.closeProductDetail() },
      onToggleLanguage = { viewModel.toggleLanguage() },
      onAddToCart = { sellingPrice ->
        viewModel.addToCart(detailProduct, sellingPrice)
        showSnack(strings.addedToCart)
      },
      onSaveSellerContact = { phone, note ->
        viewModel.saveSellerContact(phone, note)
      },
      onGenericShare = { sellingPrice ->
        val msgLang = if (language == AppLanguage.MR) ShareMessageLanguage.BOTH else ShareMessageLanguage.ENGLISH
        val text = WhatsAppShareHelper.buildProductMessage(
          product = detailProduct,
          sellingPrice = sellingPrice,
          options = WhatsAppShareOptions(
            language = msgLang,
            includeImage = true,
            sellerPhone = sellerPhone,
            sellerNote = sellerNote,
          ),
        )
        scope.launch {
          WhatsAppShareHelper.shareToWhatsApp(
            context = context,
            product = detailProduct,
            message = text,
            includeImage = true,
            preferWhatsApp = false,
          )
        }
      },
      onShowMessage = showSnack,
    )
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    if (useNavRail) {
      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            destinations.forEach { dest ->
              val selected = currentTab == dest.tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.setTab(dest.tab) },
                icon = {
                  NavIconWithBadge(
                    icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    label = dest.label,
                    badgeCount = if (dest.tab == MainTab.CART) totalCartCount else 0,
                  )
                },
                label = { Text(dest.label, maxLines = 1) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
          Box(modifier = Modifier.weight(1f)) {
            MainTabContent(
              currentTab = currentTab,
              products = products,
              filteredProducts = filteredProducts,
              filterState = filterState,
              cartItems = cartItems,
              orders = orders,
              orderStatusFilter = orderStatusFilter,
              inventoryQuery = inventoryQuery,
              viewModel = viewModel,
              onShowMessage = showSnack,
            )
          }
        }
      }
    } else {
      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
          ) {
            destinations.forEach { dest ->
              val selected = currentTab == dest.tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.setTab(dest.tab) },
                icon = {
                  NavIconWithBadge(
                    icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    label = dest.label,
                    badgeCount = if (dest.tab == MainTab.CART) totalCartCount else 0,
                  )
                },
                label = { Text(dest.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          MainTabContent(
            currentTab = currentTab,
            products = products,
            filteredProducts = filteredProducts,
            filterState = filterState,
            cartItems = cartItems,
            orders = orders,
            orderStatusFilter = orderStatusFilter,
            inventoryQuery = inventoryQuery,
            viewModel = viewModel,
            onShowMessage = showSnack,
          )
        }
      }
    }
  }
}

@Composable
private fun NavIconWithBadge(
  icon: ImageVector,
  label: String,
  badgeCount: Int,
) {
  if (badgeCount > 0) {
    BadgedBox(
      badge = {
        Badge {
          Text(if (badgeCount > 99) "99+" else badgeCount.toString())
        }
      }
    ) {
      Icon(imageVector = icon, contentDescription = label)
    }
  } else {
    Icon(imageVector = icon, contentDescription = label)
  }
}

@Composable
private fun MainTabContent(
  currentTab: MainTab,
  products: List<com.example.data.model.ProductEntity>,
  filteredProducts: List<com.example.data.model.ProductEntity>,
  filterState: com.example.ui.viewmodel.CatalogFilterState,
  cartItems: List<com.example.data.model.CartItemWithProduct>,
  orders: List<com.example.data.model.OrderWithItems>,
  orderStatusFilter: com.example.data.model.OrderStatus?,
  inventoryQuery: String,
  viewModel: StoreViewModel,
  onShowMessage: (String) -> Unit,
) {
  val strings = LocalAppStrings.current
  when (currentTab) {
    MainTab.CATALOG -> CatalogScreen(
      products = filteredProducts,
      allProducts = products,
      filterState = filterState,
      onToggleLanguage = { viewModel.toggleLanguage() },
      onSearchChange = { viewModel.updateSearchQuery(it) },
      onSelectCategory = { viewModel.selectCategory(it) },
      onToggleFeaturedOnly = { viewModel.toggleFeaturedOnly() },
      onToggleInStockOnly = { viewModel.toggleInStockOnly() },
      onSelectSort = { viewModel.setSort(it) },
      onClearFilters = { viewModel.clearCatalogFilters() },
      onProductClick = { viewModel.openProduct(it.id) },
      onQuickAdd = { product ->
        viewModel.addToCart(product, product.suggestedSellingPrice)
        onShowMessage(strings.addedToCart)
      },
    )

    MainTab.CART -> CartCheckoutScreen(
      cartItems = cartItems,
      onToggleLanguage = { viewModel.toggleLanguage() },
      onBrowseCatalog = { viewModel.setTab(MainTab.CATALOG) },
      onUpdateQty = { item, newQty -> viewModel.updateCartQty(item, newQty) },
      onRemoveItem = { viewModel.removeCartItem(it) },
      onPlaceOrder = { name, phone, address, onSuccess ->
        viewModel.placeOrder(name, phone, address, onSuccess)
      },
      onViewOrders = { viewModel.setTab(MainTab.ORDERS) },
    )

    MainTab.ORDERS -> OrdersScreen(
      allOrders = orders,
      statusFilter = orderStatusFilter,
      onToggleLanguage = { viewModel.toggleLanguage() },
      onSelectStatusFilter = { viewModel.setOrderStatusFilter(it) },
      onUpdateStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
    )

    MainTab.INVENTORY -> AdminInventoryScreen(
      products = products,
      query = inventoryQuery,
      onToggleLanguage = { viewModel.toggleLanguage() },
      onQueryChange = { viewModel.updateInventoryQuery(it) },
      onSaveProduct = { product, onSaved -> viewModel.saveProduct(product, onSaved) },
      onAdjustStock = { product, delta -> viewModel.adjustStock(product, delta) },
      onToggleOutOfStock = { product, outOfStock -> viewModel.toggleOutOfStock(product, outOfStock) },
      onDeleteProduct = { product, onDeleted -> viewModel.deleteProduct(product, onDeleted) },
      onShowMessage = onShowMessage,
    )
  }
}
