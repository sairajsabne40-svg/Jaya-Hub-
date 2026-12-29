package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.CartItemEntity
import com.example.data.model.CartItemWithProduct
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.OrderWithItems
import com.example.data.model.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
  // Products
  @Query("SELECT * FROM products ORDER BY isFeatured DESC, createdAt DESC")
  fun observeProducts(): Flow<List<ProductEntity>>

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  fun observeProduct(id: Long): Flow<ProductEntity?>

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  suspend fun getProductById(id: Long): ProductEntity?

  @Query("SELECT COUNT(*) FROM products")
  suspend fun countProducts(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProduct(product: ProductEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProducts(products: List<ProductEntity>): List<Long>

  @Update
  suspend fun updateProduct(product: ProductEntity)

  @Delete
  suspend fun deleteProduct(product: ProductEntity)

  @Query("UPDATE products SET stockQty = :stockQty, markedOutOfStock = :outOfStock WHERE id = :id")
  suspend fun updateStock(id: Long, stockQty: Int, outOfStock: Boolean)

  @Query("UPDATE products SET stockQty = MAX(0, stockQty - :delta), markedOutOfStock = CASE WHEN stockQty - :delta <= 0 THEN 1 ELSE markedOutOfStock END WHERE id = :id")
  suspend fun decrementStock(id: Long, delta: Int)

  // Cart
  @Transaction
  @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
  fun observeCartItems(): Flow<List<CartItemWithProduct>>

  @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
  suspend fun getCartItemByProductId(productId: Long): CartItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCartItem(item: CartItemEntity): Long

  @Update
  suspend fun updateCartItem(item: CartItemEntity)

  @Query("DELETE FROM cart_items WHERE id = :id")
  suspend fun deleteCartItemById(id: Long)

  @Query("DELETE FROM cart_items")
  suspend fun clearCart()

  // Orders
  @Transaction
  @Query("SELECT * FROM orders ORDER BY createdAt DESC")
  fun observeOrders(): Flow<List<OrderWithItems>>

  @Query("SELECT COUNT(*) FROM orders")
  suspend fun countOrders(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrderItems(items: List<OrderItemEntity>)

  @Query("UPDATE orders SET statusKey = :statusKey, updatedAt = :updatedAt WHERE id = :orderId")
  suspend fun updateOrderStatus(orderId: Long, statusKey: String, updatedAt: Long)

  @Query("DELETE FROM orders WHERE id = :orderId")
  suspend fun deleteOrder(orderId: Long)
}
