package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AppLanguage
import com.example.data.model.CartItemWithProduct
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.OrderWithItems
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.data.repository.StoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CatalogSort {
  POPULAR,
  PRICE_LOW,
  MARGIN_HIGH,
}

enum class MainTab {
  CATALOG,
  CART,
  ORDERS,
  INVENTORY,
}

data class CatalogFilterState(
  val query: String = "",
  val selectedCategory: ProductCategory? = null,
  val featuredOnly: Boolean = false,
  val inStockOnly: Boolean = false,
  val sort: CatalogSort = CatalogSort.POPULAR,
)

class StoreViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getInstance(application)
  private val repository = StoreRepository(database)
  private val prefs = PreferencesManager(application)

  val language: StateFlow<AppLanguage> = prefs.languageFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = AppLanguage.MR,
  )

  val sellerPhone: StateFlow<String> = prefs.sellerPhoneFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = "",
  )

  val sellerNote: StateFlow<String> = prefs.sellerNoteFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = "",
  )

  val products: StateFlow<List<ProductEntity>> = repository.productsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val cartItems: StateFlow<List<CartItemWithProduct>> = repository.cartItemsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val orders: StateFlow<List<OrderWithItems>> = repository.ordersFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  private val _currentTab = MutableStateFlow(MainTab.CATALOG)
  val currentTab: StateFlow<MainTab> = _currentTab

  private val _selectedProductId = MutableStateFlow<Long?>(null)
  val selectedProductId: StateFlow<Long?> = _selectedProductId

  private val _catalogFilter = MutableStateFlow(CatalogFilterState())
  val catalogFilter: StateFlow<CatalogFilterState> = _catalogFilter

  private val _orderStatusFilter = MutableStateFlow<OrderStatus?>(null)
  val orderStatusFilter: StateFlow<OrderStatus?> = _orderStatusFilter

  private val _inventoryQuery = MutableStateFlow("")
  val inventoryQuery: StateFlow<String> = _inventoryQuery

  val filteredProducts: StateFlow<List<ProductEntity>> = combine(
    products,
    catalogFilter,
  ) { list, filter ->
    val q = filter.query.trim().lowercase()
    val filtered = list.filter { p ->
      val matchesQuery = q.isEmpty() ||
        p.nameEn.lowercase().contains(q) ||
        p.nameMr.lowercase().contains(q) ||
        p.descriptionEn.lowercase().contains(q) ||
        p.descriptionMr.lowercase().contains(q) ||
        p.sku.lowercase().contains(q)
      val matchesCat = filter.selectedCategory == null || p.category == filter.selectedCategory
      val matchesFeatured = !filter.featuredOnly || p.isFeatured
      val matchesStock = !filter.inStockOnly || p.isAvailable
      matchesQuery && matchesCat && matchesFeatured && matchesStock
    }
    when (filter.sort) {
      CatalogSort.POPULAR -> filtered.sortedWith(compareByDescending<ProductEntity> { it.isFeatured }.thenByDescending { it.rating })
      CatalogSort.PRICE_LOW -> filtered.sortedBy { it.basePrice }
      CatalogSort.MARGIN_HIGH -> filtered.sortedByDescending { it.defaultMargin }
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val selectedProduct: StateFlow<ProductEntity?> = combine(
    products,
    selectedProductId,
  ) { list, id ->
    if (id == null) null else list.firstOrNull { it.id == id }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = null,
  )

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  fun setTab(tab: MainTab) {
    _currentTab.value = tab
    _selectedProductId.value = null
  }

  fun openProduct(productId: Long) {
    _selectedProductId.value = productId
  }

  fun closeProductDetail() {
    _selectedProductId.value = null
  }

  fun toggleLanguage() {
    viewModelScope.launch {
      val next = if (language.value == AppLanguage.MR) AppLanguage.EN else AppLanguage.MR
      prefs.setLanguage(next)
    }
  }

  fun setLanguage(lang: AppLanguage) {
    viewModelScope.launch {
      prefs.setLanguage(lang)
    }
  }

  fun saveSellerContact(phone: String, note: String) {
    viewModelScope.launch {
      prefs.setSellerPhone(phone.trim())
      prefs.setSellerNote(note.trim())
    }
  }

  fun updateSearchQuery(query: String) {
    _catalogFilter.value = _catalogFilter.value.copy(query = query)
  }

  fun selectCategory(category: ProductCategory?) {
    _catalogFilter.value = _catalogFilter.value.copy(selectedCategory = category)
  }

  fun toggleFeaturedOnly() {
    _catalogFilter.value = _catalogFilter.value.copy(featuredOnly = !_catalogFilter.value.featuredOnly)
  }

  fun toggleInStockOnly() {
    _catalogFilter.value = _catalogFilter.value.copy(inStockOnly = !_catalogFilter.value.inStockOnly)
  }

  fun setSort(sort: CatalogSort) {
    _catalogFilter.value = _catalogFilter.value.copy(sort = sort)
  }

  fun clearCatalogFilters() {
    _catalogFilter.value = CatalogFilterState()
  }

  fun setOrderStatusFilter(status: OrderStatus?) {
    _orderStatusFilter.value = status
  }

  fun updateInventoryQuery(query: String) {
    _inventoryQuery.value = query
  }

  fun addToCart(product: ProductEntity, sellingPrice: Int, qty: Int = 1) {
    viewModelScope.launch {
      repository.addOrUpdateCartItem(product.id, sellingPrice.coerceAtLeast(product.basePrice), qty)
    }
  }

  fun updateCartQty(item: CartItemWithProduct, newQty: Int) {
    viewModelScope.launch {
      repository.updateCartQuantity(item, newQty)
    }
  }

  fun removeCartItem(cartItemId: Long) {
    viewModelScope.launch {
      repository.removeCartItem(cartItemId)
    }
  }

  fun placeOrder(
    name: String,
    phone: String,
    address: String,
    onSuccess: (OrderEntity) -> Unit,
  ) {
    val currentCart = cartItems.value
    if (currentCart.isEmpty()) return
    viewModelScope.launch {
      val created = repository.placeOrder(name, phone, address, currentCart)
      onSuccess(created)
    }
  }

  fun updateOrderStatus(orderId: Long, status: OrderStatus) {
    viewModelScope.launch {
      repository.updateOrderStatus(orderId, status)
    }
  }

  fun saveProduct(product: ProductEntity, onSaved: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveProduct(product)
      onSaved()
    }
  }

  fun adjustStock(product: ProductEntity, delta: Int) {
    viewModelScope.launch {
      repository.adjustStock(product, delta)
    }
  }

  fun toggleOutOfStock(product: ProductEntity, outOfStock: Boolean) {
    viewModelScope.launch {
      repository.toggleOutOfStock(product, outOfStock)
    }
  }

  fun deleteProduct(product: ProductEntity, onDeleted: () -> Unit = {}) {
    viewModelScope.launch {
      repository.deleteProduct(product)
      if (_selectedProductId.value == product.id) {
        _selectedProductId.value = null
      }
      onDeleted()
    }
  }
}
