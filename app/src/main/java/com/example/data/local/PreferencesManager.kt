package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore(name = "jayahub_prefs")

class PreferencesManager(private val context: Context) {
  private object Keys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val SELLER_PHONE = stringPreferencesKey("seller_phone")
    val SELLER_NOTE = stringPreferencesKey("seller_note")
  }

  val languageFlow: Flow<AppLanguage> = context.appDataStore.data.map { prefs ->
    AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.MR.code)
  }

  val sellerPhoneFlow: Flow<String> = context.appDataStore.data.map { prefs ->
    prefs[Keys.SELLER_PHONE] ?: ""
  }

  val sellerNoteFlow: Flow<String> = context.appDataStore.data.map { prefs ->
    prefs[Keys.SELLER_NOTE] ?: ""
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.appDataStore.edit { it[Keys.LANGUAGE] = language.code }
  }

  suspend fun setSellerPhone(phone: String) {
    context.appDataStore.edit { it[Keys.SELLER_PHONE] = phone }
  }

  suspend fun setSellerNote(note: String) {
    context.appDataStore.edit { it[Keys.SELLER_NOTE] = note }
  }
}
