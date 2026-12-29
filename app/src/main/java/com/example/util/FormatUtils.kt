package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
  private val indianLocale = Locale.forLanguageTag("en-IN")

  fun formatRupees(amount: Int): String {
    val negative = amount < 0
    val digits = kotlin.math.abs(amount.toLong()).toString()
    val formatted = if (digits.length <= 3) {
      digits
    } else {
      val lastThree = digits.takeLast(3)
      val rest = digits.dropLast(3)
      val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
      "$groupedRest,$lastThree"
    }
    return if (negative) "-₹$formatted" else "₹$formatted"
  }

  fun formatDate(timestampMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", indianLocale)
    return sdf.format(Date(timestampMillis))
  }

  fun marginPercent(basePrice: Int, sellingPrice: Int): Int {
    if (basePrice <= 0) return 0
    return (((sellingPrice - basePrice).toFloat() / basePrice.toFloat()) * 100f).toInt().coerceAtLeast(0)
  }
}
