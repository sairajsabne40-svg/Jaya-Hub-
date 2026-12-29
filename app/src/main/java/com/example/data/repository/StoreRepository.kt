package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.StoreDao
import com.example.data.model.CartItemEntity
import com.example.data.model.CartItemWithProduct
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.OrderStatus
import com.example.data.model.OrderWithItems
import com.example.data.model.ProductEntity
import com.example.data.model.SeedData
import kotlinx.coroutines.flow.Flow

class StoreRepository(
  private val database: AppDatabase,
  private val dao: StoreDao = database.storeDao(),
) {
  val productsFlow: Flow<List<ProductEntity>> = dao.observeProducts()
  val cartItemsFlow: Flow<List<CartItemWithProduct>> = dao.observeCartItems()
  val ordersFlow: Flow<List<OrderWithItems>> = dao.observeOrders()

  fun observeProduct(productId: Long): Flow<ProductEntity?> = dao.observeProduct(productId)

  suspend fun ensureSeeded() {
    if (dao.countProducts() == 0) {
      val insertedIds = dao.insertProducts(SeedData.products)
      val skuMap = SeedData.products.zip(insertedIds).associate { (product, id) ->
        product.sku to product.copy(id = id)
      }
      if (dao.countOrders() == 0) {
        SeedData.sampleOrders(skuMap).forEach { (order, items) ->
          val orderId = dao.insertOrder(order)
          dao.insertOrderItems(items.map { it.copy(orderId = orderId) })
        }
      }
    }
  }

  suspend fun addOrUpdateCartItem(productId: Long, sellingPrice: Int, addQty: Int = 1) {
    val existing = dao.getCartItemByProductId(productId)
    val product = dao.getProductById(productId) ?: return
    val maxQty = product.stockQty.coerceAtLeast(1)
    if (existing != null) {
      val updatedQty = (existing.quantity + addQty).coerceAtMost(maxQty)
      dao.updateCartItem(existing.copy(quantity = updatedQty, sellingPrice = sellingPrice))
    } else {
      dao.insertCartItem(
        CartItemEntity(
          productId = productId,
          quantity = addQty.coerceAtMost(maxQty),
          sellingPrice = sellingPrice,
        )
      )
    }
  }

  suspend fun updateCartQuantity(item: CartItemWithProduct, newQty: Int) {
    if (newQty <= 0) {
      dao.deleteCartItemById(item.cartItem.id)
    } else {
      val maxQty = item.product.stockQty.coerceAtLeast(1)
      dao.updateCartItem(item.cartItem.copy(quantity = newQty.coerceAtMost(maxQty)))
    }
  }

  suspend fun updateCartSellingPrice(item: CartItemWithProduct, newPrice: Int) {
    dao.updateCartItem(item.cartItem.copy(sellingPrice = newPrice.coerceAtLeast(item.product.basePrice)))
  }

  suspend fun removeCartItem(cartItemId: Long) {
    dao.deleteCartItemById(cartItemId)
  }

  suspend fun placeOrder(
    customerName: String,
    customerPhone: String,
    deliveryAddress: String,
    items: List<CartItemWithProduct>,
  ): OrderEntity {
    return database.withTransaction {
      val totalAmount = items.sumOf { it.lineTotal }
      val totalBase = items.sumOf { it.product.basePrice * it.cartItem.quantity }
      val totalProfit = totalAmount - totalBase
      val orderNumber = 2042 + dao.countOrders()
      val order = OrderEntity(
        orderCode = "JH-$orderNumber",
        customerName = customerName.trim(),
        customerPhone = customerPhone.trim(),
        deliveryAddress = deliveryAddress.trim(),
        statusKey = OrderStatus.PENDING.key,
        totalAmount = totalAmount,
        totalBaseCost = totalBase,
        totalProfit = totalProfit,
        createdAt = System.currentTimeMillis(),
        updatedAt = System.currentTimeMillis(),
      )
      val orderId = dao.insertOrder(order)
      val orderItems = items.map { cart ->
        OrderItemEntity(
          orderId = orderId,
          productId = cart.product.id,
          productNameEn = cart.product.nameEn,
          productNameMr = cart.product.nameMr,
          imageUri = cart.product.imageUri,
          quantity = cart.cartItem.quantity,
          basePrice = cart.product.basePrice,
          sellingPrice = cart.cartItem.sellingPrice,
        )
      }
      dao.insertOrderItems(orderItems)
      items.forEach { cart ->
        dao.decrementStock(cart.product.id, cart.cartItem.quantity)
      }
      dao.clearCart()
      order.copy(id = orderId)
    }
  }

  suspend fun updateOrderStatus(orderId: Long, status: OrderStatus) {
    dao.updateOrderStatus(orderId, status.key, System.currentTimeMillis())
  }

  suspend fun deleteOrder(orderId: Long) {
    dao.deleteOrder(orderId)
  }

  suspend fun saveProduct(product: ProductEntity): Long {
    return if (product.id == 0L) {
      dao.insertProduct(product)
    } else {
      dao.updateProduct(product)
      product.id
    }
  }

  suspend fun adjustStock(product: ProductEntity, delta: Int) {
    val newQty = (product.stockQty + delta).coerceAtLeast(0)
    val newOutOfStock = if (newQty == 0) true else product.markedOutOfStock && delta <= 0
    dao.updateStock(product.id, newQty, newOutOfStock)
  }

  suspend fun toggleOutOfStock(product: ProductEntity, outOfStock: Boolean) {
    val adjustedQty = if (!outOfStock && product.stockQty == 0) 5 else product.stockQty
    dao.updateStock(product.id, adjustedQty, outOfStock)
  }

  suspend fun deleteProduct(product: ProductEntity) {
    dao.deleteProduct(product)
  }
}
