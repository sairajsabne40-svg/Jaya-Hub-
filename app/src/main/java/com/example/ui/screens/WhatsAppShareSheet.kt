package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ProductEntity
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.ProductImage
import com.example.ui.theme.OnWhatsAppGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenLight
import com.example.util.FormatUtils
import com.example.util.ShareLaunchResult
import com.example.util.ShareMessageLanguage
import com.example.util.WhatsAppShareHelper
import com.example.util.WhatsAppShareOptions
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppShareSheet(
  product: ProductEntity,
  sellingPrice: Int,
  initialSellerPhone: String,
  initialSellerNote: String,
  onDismiss: () -> Unit,
  onSaveSellerContact: (phone: String, note: String) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val appLanguage = LocalAppLanguage.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var msgLang by remember {
    mutableStateOf(
      if (appLanguage == AppLanguage.MR) ShareMessageLanguage.BOTH else ShareMessageLanguage.ENGLISH
    )
  }
  var includeImage by remember { mutableStateOf(true) }
  var includeStock by remember { mutableStateOf(true) }
  var includeOrderCta by remember { mutableStateOf(true) }
  var sellerPhone by remember { mutableStateOf(initialSellerPhone) }
  var sellerNote by remember { mutableStateOf(initialSellerNote) }
  var isSending by remember { mutableStateOf(false) }

  val shareOptions = remember(msgLang, includeImage, includeStock, includeOrderCta, sellerPhone, sellerNote) {
    WhatsAppShareOptions(
      language = msgLang,
      includeImage = includeImage,
      includeStockStatus = includeStock,
      includeOrderCta = includeOrderCta,
      sellerPhone = sellerPhone,
      sellerNote = sellerNote,
    )
  }
  val formattedMessage = remember(product, sellingPrice, shareOptions) {
    WhatsAppShareHelper.buildProductMessage(product, sellingPrice, shareOptions)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column {
        Text(
          text = strings.waSheetTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = strings.waSheetSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Message Language Selector
      Text(
        text = strings.waMessageLang,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
          ShareMessageLanguage.MARATHI to strings.waLangMarathi,
          ShareMessageLanguage.ENGLISH to strings.waLangEnglish,
          ShareMessageLanguage.BOTH to strings.waLangBoth,
        ).forEach { (langOption, label) ->
          FilterChip(
            selected = msgLang == langOption,
            onClick = { msgLang = langOption },
            label = { Text(label, fontWeight = FontWeight.SemiBold) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = WhatsAppGreenLight,
              selectedLabelColor = WhatsAppGreen,
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("wa_lang_${langOption.name.lowercase()}"),
          )
        }
      }

      // WhatsApp Chat Bubble Preview
      Text(
        text = strings.waPreviewLabel,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = WhatsAppGreenLight.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          if (includeImage) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(8.dp),
            ) {
              ProductImage(
                imageUri = product.imageUri,
                contentDescription = product.localizedName(appLanguage),
                modifier = Modifier
                  .size(64.dp)
                  .clip(RoundedCornerShape(10.dp)),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = product.localizedName(appLanguage),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 2,
                )
                Text(
                  text = FormatUtils.formatRupees(sellingPrice),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = WhatsAppGreen,
                )
              }
            }
            Spacer(Modifier.height(10.dp))
          }
          Text(
            text = formattedMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // Options Toggles
      ToggleOptionRow(
        label = strings.waIncludeImage,
        checked = includeImage,
        onCheckedChange = { includeImage = it },
      )
      ToggleOptionRow(
        label = strings.waIncludeStock,
        checked = includeStock,
        onCheckedChange = { includeStock = it },
      )
      ToggleOptionRow(
        label = strings.waIncludeOrderCta,
        checked = includeOrderCta,
        onCheckedChange = { includeOrderCta = it },
      )

      // Optional Seller Phone & Delivery Note
      OutlinedTextField(
        value = sellerPhone,
        onValueChange = { sellerPhone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(14) },
        label = { Text(strings.waSellerPhoneHint) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = sellerNote,
        onValueChange = { sellerNote = it.take(120) },
        label = { Text(strings.waSellerNoteHint) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      // Action Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            onSaveSellerContact(sellerPhone, sellerNote)
            WhatsAppShareHelper.copyToClipboard(context, product.nameEn, formattedMessage)
            onShowMessage(strings.waCopiedSnack)
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.45f)
            .heightIn(min = 52.dp)
            .testTag("wa_copy_text_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(strings.waCopyText, maxLines = 1)
        }
        Button(
          onClick = {
            if (!isSending) {
              isSending = true
              onSaveSellerContact(sellerPhone, sellerNote)
              scope.launch {
                val result = WhatsAppShareHelper.shareToWhatsApp(
                  context = context,
                  product = product,
                  message = formattedMessage,
                  includeImage = includeImage,
                  preferWhatsApp = true,
                )
                isSending = false
                when (result) {
                  ShareLaunchResult.LAUNCHED_WHATSAPP -> onDismiss()
                  ShareLaunchResult.LAUNCHED_CHOOSER_FALLBACK -> {
                    onShowMessage(strings.waNotInstalledFallback)
                    onDismiss()
                  }
                  ShareLaunchResult.FAILED -> onShowMessage(strings.waShareFailed)
                }
              }
            }
          },
          enabled = !isSending,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = WhatsAppGreen,
            contentColor = OnWhatsAppGreen,
          ),
          modifier = Modifier
            .weight(0.55f)
            .heightIn(min = 52.dp)
            .testTag("wa_send_now_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Chat,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(strings.waSendNow, fontWeight = FontWeight.Bold, maxLines = 1)
        }
      }
    }
  }
}

@Composable
private fun ToggleOptionRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.weight(1f),
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = OnWhatsAppGreen,
        checkedTrackColor = WhatsAppGreen,
      ),
    )
  }
}
