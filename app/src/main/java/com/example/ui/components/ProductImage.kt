package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.util.WhatsAppShareHelper

@Composable
fun ProductImage(
  imageUri: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val isDrawable = imageUri.startsWith("drawable:")
  val resId = if (isDrawable) {
    WhatsAppShareHelper.resolveDrawableResId(imageUri.removePrefix("drawable:"))
  } else {
    null
  }
  val previewPainter = if (LocalInspectionMode.current && resId != null) {
    painterResource(resId)
  } else {
    null
  }
  val model: Any? = if (isDrawable && resId != null) {
    resId
  } else if (imageUri.isNotBlank()) {
    Uri.parse(imageUri)
  } else {
    null
  }

  Box(
    modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
    contentAlignment = Alignment.Center,
  ) {
    if (model != null) {
      AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Icon(
        imageVector = Icons.Rounded.ShoppingBag,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
