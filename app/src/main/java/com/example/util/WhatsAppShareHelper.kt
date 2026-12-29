package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import com.example.data.model.OrderWithItems
import com.example.data.model.ProductEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class ShareMessageLanguage {
  MARATHI,
  ENGLISH,
  BOTH,
}

data class WhatsAppShareOptions(
  val language: ShareMessageLanguage = ShareMessageLanguage.BOTH,
  val includeImage: Boolean = true,
  val includeStockStatus: Boolean = true,
  val includeOrderCta: Boolean = true,
  val sellerPhone: String = "",
  val sellerNote: String = "",
)

enum class ShareLaunchResult {
  LAUNCHED_WHATSAPP,
  LAUNCHED_CHOOSER_FALLBACK,
  FAILED,
}

object WhatsAppShareHelper {
  fun buildProductMessage(
    product: ProductEntity,
    sellingPrice: Int,
    options: WhatsAppShareOptions,
  ): String {
    val priceFormatted = FormatUtils.formatRupees(sellingPrice)
    val lines = mutableListOf<String>()

    when (options.language) {
      ShareMessageLanguage.MARATHI -> {
        lines.add("🛍️ *${product.localizedName(AppLanguage.MR)}*")
        lines.add("💰 *किंमत: $priceFormatted*")
        if (options.includeStockStatus) {
          val stockText = when {
            !product.isAvailable -> "❌ सध्या स्टॉक संपला आहे"
            product.isLowStock -> "⚡ मर्यादित स्टॉक (${product.stockQty} शिल्लक)"
            else -> "✅ स्टॉकमध्ये उपलब्ध"
          }
          lines.add(stockText)
        }
        lines.add("")
        lines.add(product.localizedDescription(AppLanguage.MR))
        val highlights = product.localizedHighlights(AppLanguage.MR)
        if (highlights.isNotEmpty()) {
          lines.add("")
          lines.add("✨ *ठळक वैशिष्ट्ये:*")
          highlights.forEach { lines.add("• $it") }
        }
        if (options.sellerNote.isNotBlank()) {
          lines.add("")
          lines.add("📦 ${options.sellerNote.trim()}")
        }
        if (options.includeOrderCta) {
          lines.add("")
          val contactSuffix = if (options.sellerPhone.isNotBlank()) " — ${options.sellerPhone.trim()}" else ""
          lines.add("📩 ऑर्डर करण्यासाठी या मेसेजला रिप्लाय करा$contactSuffix")
          lines.add("— *जया हब*")
        }
      }

      ShareMessageLanguage.ENGLISH -> {
        lines.add("🛍️ *${product.localizedName(AppLanguage.EN)}*")
        lines.add("💰 *Price: $priceFormatted*")
        if (options.includeStockStatus) {
          val stockText = when {
            !product.isAvailable -> "❌ Currently Out of Stock"
            product.isLowStock -> "⚡ Limited Stock (${product.stockQty} left)"
            else -> "✅ In Stock & Ready to Ship"
          }
          lines.add(stockText)
        }
        lines.add("")
        lines.add(product.localizedDescription(AppLanguage.EN))
        val highlights = product.localizedHighlights(AppLanguage.EN)
        if (highlights.isNotEmpty()) {
          lines.add("")
          lines.add("✨ *Highlights:*")
          highlights.forEach { lines.add("• $it") }
        }
        if (options.sellerNote.isNotBlank()) {
          lines.add("")
          lines.add("📦 ${options.sellerNote.trim()}")
        }
        if (options.includeOrderCta) {
          lines.add("")
          val contactSuffix = if (options.sellerPhone.isNotBlank()) " — ${options.sellerPhone.trim()}" else ""
          lines.add("📩 Reply here to place your order$contactSuffix")
          lines.add("— *Jaya Hub*")
        }
      }

      ShareMessageLanguage.BOTH -> {
        lines.add("🛍️ *${product.localizedName(AppLanguage.MR)}*")
        lines.add("*${product.localizedName(AppLanguage.EN)}*")
        lines.add("💰 *किंमत / Price: $priceFormatted*")
        if (options.includeStockStatus) {
          val stockText = when {
            !product.isAvailable -> "❌ स्टॉक संपला / Out of Stock"
            product.isLowStock -> "⚡ फक्त ${product.stockQty} शिल्लक / Only ${product.stockQty} left"
            else -> "✅ उपलब्ध / In Stock"
          }
          lines.add(stockText)
        }
        lines.add("")
        lines.add(product.localizedDescription(AppLanguage.MR))
        lines.add("")
        lines.add(product.localizedDescription(AppLanguage.EN))
        val highlightsMr = product.localizedHighlights(AppLanguage.MR)
        if (highlightsMr.isNotEmpty()) {
          lines.add("")
          lines.add("✨ *वैशिष्ट्ये:* ${highlightsMr.joinToString(" • ")}")
        }
        if (options.sellerNote.isNotBlank()) {
          lines.add("")
          lines.add("📦 ${options.sellerNote.trim()}")
        }
        if (options.includeOrderCta) {
          lines.add("")
          val contactSuffix = if (options.sellerPhone.isNotBlank()) " — ${options.sellerPhone.trim()}" else ""
          lines.add("📩 ऑर्डर करण्यासाठी रिप्लाय करा / Reply to order$contactSuffix")
          lines.add("— *Jaya Hub • जया हब*")
        }
      }
    }
    return lines.joinToString("\n")
  }

  fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
  }

  suspend fun shareToWhatsApp(
    context: Context,
    product: ProductEntity,
    message: String,
    includeImage: Boolean,
    preferWhatsApp: Boolean = true,
  ): ShareLaunchResult {
    return try {
      val imageUri = if (includeImage) {
        withContext(Dispatchers.IO) { exportShareableImageUri(context, product) }
      } else {
        null
      }

      val baseIntent = Intent(Intent.ACTION_SEND).apply {
        if (imageUri != null) {
          type = "image/jpeg"
          putExtra(Intent.EXTRA_STREAM, imageUri)
          clipData = ClipData.newRawUri("product_image", imageUri)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
          type = "text/plain"
        }
        putExtra(Intent.EXTRA_TEXT, message)
      }

      if (preferWhatsApp) {
        val waPackage = findInstalledWhatsAppPackage(context)
        if (waPackage != null) {
          val waIntent = Intent(baseIntent).apply {
            setPackage(waPackage)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          context.startActivity(waIntent)
          return ShareLaunchResult.LAUNCHED_WHATSAPP
        }
      }

      val chooser = Intent.createChooser(baseIntent, product.nameEn).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
      if (preferWhatsApp) ShareLaunchResult.LAUNCHED_CHOOSER_FALLBACK else ShareLaunchResult.LAUNCHED_WHATSAPP
    } catch (_: Exception) {
      ShareLaunchResult.FAILED
    }
  }

  fun openCustomerWhatsApp(context: Context, orderWithItems: OrderWithItems, language: AppLanguage) {
    val phoneDigits = orderWithItems.order.customerPhone.filter { it.isDigit() }
    val e164 = if (phoneDigits.length == 10) "91$phoneDigits" else phoneDigits
    val totalStr = FormatUtils.formatRupees(orderWithItems.order.totalAmount)
    val text = if (language == AppLanguage.MR) {
      "नमस्कार ${orderWithItems.order.customerName}, जया हबमधून तुमची ऑर्डर *${orderWithItems.order.orderCode}* ($totalStr) ची स्थिती अपडेट करत आहोत. धन्यवाद!"
    } else {
      "Hello ${orderWithItems.order.customerName}, updating you on your Jaya Hub order *${orderWithItems.order.orderCode}* ($totalStr). Thank you!"
    }
    try {
      val uri = Uri.parse("https://wa.me/$e164?text=${Uri.encode(text)}")
      val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    } catch (_: Exception) {
      val fallback = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(Intent.createChooser(fallback, orderWithItems.order.customerName))
    }
  }

  private fun findInstalledWhatsAppPackage(context: Context): String? {
    val pm = context.packageManager
    val candidates = listOf("com.whatsapp", "com.whatsapp.w4b")
    return candidates.firstOrNull { pkg ->
      try {
        pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES)
        true
      } catch (_: Exception) {
        false
      }
    }
  }

  private fun exportShareableImageUri(context: Context, product: ProductEntity): Uri? {
    return try {
      val cacheFolder = File(context.cacheDir, "shared_products").apply { mkdirs() }
      val targetFile = File(cacheFolder, "jaya_hub_product_${product.id}.jpg")

      val bitmap: Bitmap? = if (product.imageUri.startsWith("drawable:")) {
        val resName = product.imageUri.removePrefix("drawable:")
        val resId = resolveDrawableResId(resName)
        BitmapFactory.decodeResource(context.resources, resId)
      } else {
        val parsed = Uri.parse(product.imageUri)
        context.contentResolver.openInputStream(parsed)?.use { input ->
          BitmapFactory.decodeStream(input)
        }
      }

      if (bitmap == null) return null

      // Downscale large images to max 1080px for fast WhatsApp sending on budget devices
      val maxDim = 1080
      val scaled = if (bitmap.width > maxDim || bitmap.height > maxDim) {
        val ratio = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(bitmap, w, h, true)
      } else {
        bitmap
      }

      FileOutputStream(targetFile).use { out ->
        scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
      }
      if (scaled !== bitmap) scaled.recycle()
      bitmap.recycle()

      FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        targetFile,
      )
    } catch (_: Exception) {
      null
    }
  }

  fun resolveDrawableResId(resName: String): Int = when (resName) {
    "img_clothing_kurti" -> com.example.R.drawable.img_clothing_kurti
    "img_accessories_watch" -> com.example.R.drawable.img_accessories_watch
    "img_home_copper" -> com.example.R.drawable.img_home_copper
    "img_essentials_kit" -> com.example.R.drawable.img_essentials_kit
    else -> com.example.R.drawable.img_clothing_kurti
  }
}
