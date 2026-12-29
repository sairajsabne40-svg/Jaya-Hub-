package com.example

import com.example.data.model.OrderStatus
import com.example.data.model.SeedData
import com.example.util.FormatUtils
import com.example.util.ShareMessageLanguage
import com.example.util.WhatsAppShareHelper
import com.example.util.WhatsAppShareOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JayaHubLogicTest {

  @Test
  fun formatRupees_usesIndianGrouping() {
    assertEquals("₹640", FormatUtils.formatRupees(640))
    assertEquals("₹1,299", FormatUtils.formatRupees(1299))
    assertEquals("₹1,25,000", FormatUtils.formatRupees(125000))
  }

  @Test
  fun marginPercent_calculatesCorrectly() {
    assertEquals(25, FormatUtils.marginPercent(basePrice = 400, sellingPrice = 500))
    assertEquals(0, FormatUtils.marginPercent(basePrice = 400, sellingPrice = 350))
    assertEquals(0, FormatUtils.marginPercent(basePrice = 0, sellingPrice = 200))
  }

  @Test
  fun whatsappMessage_includesSellingPriceAndLanguageContent() {
    val kurta = SeedData.products.first()
    val customSellingPrice = kurta.basePrice + 300

    val marathiMsg = WhatsAppShareHelper.buildProductMessage(
      product = kurta,
      sellingPrice = customSellingPrice,
      options = WhatsAppShareOptions(
        language = ShareMessageLanguage.MARATHI,
        includeStockStatus = true,
        includeOrderCta = true,
        sellerPhone = "9822001122",
        sellerNote = "पुण्यात मोफत डिलिव्हरी",
      ),
    )
    assertTrue(marathiMsg.contains(kurta.nameMr))
    assertTrue(marathiMsg.contains("₹940"))
    assertTrue(marathiMsg.contains("9822001122"))
    assertTrue(marathiMsg.contains("पुण्यात मोफत डिलिव्हरी"))
    assertTrue(marathiMsg.contains("जया हब"))

    val englishMsg = WhatsAppShareHelper.buildProductMessage(
      product = kurta,
      sellingPrice = customSellingPrice,
      options = WhatsAppShareOptions(
        language = ShareMessageLanguage.ENGLISH,
        includeStockStatus = false,
        includeOrderCta = true,
      ),
    )
    assertTrue(englishMsg.contains(kurta.nameEn))
    assertTrue(englishMsg.contains("₹940"))
    assertFalse(englishMsg.contains("In Stock"))
    assertTrue(englishMsg.contains("Jaya Hub"))
  }

  @Test
  fun orderStatusProgression_followsExpectedWorkflow() {
    assertEquals(OrderStatus.CONFIRMED, OrderStatus.PENDING.next())
    assertEquals(OrderStatus.SHIPPED, OrderStatus.CONFIRMED.next())
    assertEquals(OrderStatus.DELIVERED, OrderStatus.SHIPPED.next())
    assertEquals(null, OrderStatus.DELIVERED.next())
  }
}
