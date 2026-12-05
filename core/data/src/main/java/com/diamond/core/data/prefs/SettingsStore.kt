package com.diamond.core.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("diamond_settings")

class SettingsStore(private val context: Context) {
    private val darkKey = booleanPreferencesKey("dark_theme")
    private val amoledKey = booleanPreferencesKey("amoled")
    private val pillSizeKey = intPreferencesKey("pill_size")
    private val languageKey = stringPreferencesKey("language")
    private val pinLengthKey = intPreferencesKey("pin_length")

    val darkTheme: Flow<Boolean> = context.dataStore.data.map { it[darkKey] ?: false }
    val amoled: Flow<Boolean> = context.dataStore.data.map { it[amoledKey] ?: false }
    val pillSize: Flow<Int> = context.dataStore.data.map { it[pillSizeKey] ?: 1 }
    val language: Flow<String> = context.dataStore.data.map { it[languageKey] ?: "en" }
    val pinLength: Flow<Int> = context.dataStore.data.map { it[pinLengthKey] ?: 4 }

    suspend fun setDark(v: Boolean) = context.dataStore.edit { it[darkKey] = v }
    suspend fun setAmoled(v: Boolean) = context.dataStore.edit { it[amoledKey] = v }
    suspend fun setPillSize(v: Int) = context.dataStore.edit { it[pillSizeKey] = v }
    suspend fun setLanguage(v: String) = context.dataStore.edit { it[languageKey] = v }
    suspend fun setPinLength(v: Int) = context.dataStore.edit { it[pinLengthKey] = v }
}