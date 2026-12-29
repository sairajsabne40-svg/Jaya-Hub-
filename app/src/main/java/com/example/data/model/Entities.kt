package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val nameEn: String,
  val nameMr: String,
  val categoryKey: String,
  val basePrice: Int,
  val defaultMargin: Int,
  val stockQty: Int,
  val markedOutOfStock: Boolean = false,
  val isFeatured: Boolean = false,
  val descriptionEn: String,
  val descriptionMr: String,
  val highlightsEn: String,
  val highlightsMr: String,
  val imageUri: String,
  val sku: String = "",
  val rating: Float = 4.6f,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val category: ProductCategory
    get() = ProductCategory.fromKey(categoryKey)

  val isAvailable: Boolean
    get() = !markedOutOfStock && stockQty > 0

  val isLowStock: Boolean
    get() = isAvailable && stockQty in 1..5

  val suggestedSellingPrice: Int
    get() = basePrice + defaultMargin

  fun localizedName(language: AppLanguage): String =
    if (language == AppLanguage.MR && nameMr.isNotBlank()) nameMr else nameEn

  fun localizedDescription(language: AppLanguage): String =
    if (language == AppLanguage.MR && descriptionMr.isNotBlank()) descriptionMr else descriptionEn

  fun localizedHighlights(language: AppLanguage): List<String> {
    val raw = if (language == AppLanguage.MR && highlightsMr.isNotBlank()) highlightsMr else highlightsEn
    return raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }
  }
}

@Entity(
  tableName = "cart_items",
  foreignKeys = [
    ForeignKey(
      entity = ProductEntity::class,
      parentColumns = ["id"],
      childColumns = ["productId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["productId"], unique = true)],
)
data class CartItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val productId: Long,
  val quantity: Int,
  val sellingPrice: Int,
  val addedAt: Long = System.currentTimeMillis(),
)

data class CartItemWithProduct(
  @Embedded val cartItem: CartItemEntity,
  @Relation(
    parentColumn = "productId",
    entityColumn = "id",
  )
  val product: ProductEntity,
) {
  val unitProfit: Int
    get() = cartItem.sellingPrice - product.basePrice

  val lineTotal: Int
    get() = cartItem.sellingPrice * cartItem.quantity

  val lineProfit: Int
    get() = unitProfit * cartItem.quantity
}

@Entity(tableName = "orders")
data class OrderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val orderCode: String,
  val customerName: String,
  val customerPhone: String,
  val deliveryAddress: String,
  val statusKey: String = OrderStatus.PENDING.key,
  val totalAmount: Int,
  val totalBaseCost: Int,
  val totalProfit: Int,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
) {
  val status: OrderStatus
    get() = OrderStatus.fromKey(statusKey)
}

@Entity(
  tableName = "order_items",
  foreignKeys = [
    ForeignKey(
      entity = OrderEntity::class,
      parentColumns = ["id"],
      childColumns = ["orderId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index("orderId")],
)
data class OrderItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val orderId: Long,
  val productId: Long,
  val productNameEn: String,
  val productNameMr: String,
  val imageUri: String,
  val quantity: Int,
  val basePrice: Int,
  val sellingPrice: Int,
) {
  val lineTotal: Int
    get() = sellingPrice * quantity

  val lineProfit: Int
    get() = (sellingPrice - basePrice) * quantity

  fun localizedName(language: AppLanguage): String =
    if (language == AppLanguage.MR && productNameMr.isNotBlank()) productNameMr else productNameEn
}

data class OrderWithItems(
  @Embedded val order: OrderEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "orderId",
  )
  val items: List<OrderItemEntity>,
)
