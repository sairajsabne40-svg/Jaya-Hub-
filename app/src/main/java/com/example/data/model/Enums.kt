package com.example.data.model

enum class AppLanguage(val code: String, val nativeLabel: String) {
  MR("mr", "मराठी"),
  EN("en", "EN");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: MR
  }
}

enum class ProductCategory(val key: String) {
  CLOTHING("clothing"),
  ACCESSORIES("accessories"),
  HOME("home"),
  ESSENTIALS("essentials");

  companion object {
    fun fromKey(key: String): ProductCategory =
      entries.firstOrNull { it.key == key } ?: CLOTHING
  }
}

enum class OrderStatus(val key: String) {
  PENDING("pending"),
  CONFIRMED("confirmed"),
  SHIPPED("shipped"),
  DELIVERED("delivered");

  fun next(): OrderStatus? = when (this) {
    PENDING -> CONFIRMED
    CONFIRMED -> SHIPPED
    SHIPPED -> DELIVERED
    DELIVERED -> null
  }

  companion object {
    fun fromKey(key: String): OrderStatus =
      entries.firstOrNull { it.key == key } ?: PENDING
  }
}
