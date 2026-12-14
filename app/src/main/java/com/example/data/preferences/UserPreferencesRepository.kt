package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.kalamoraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kalamora_preferences"
)

enum class TextSizeOption(val label: String, val scale: Float) {
    SMALL("Small", 0.90f),
    MEDIUM("Medium", 1.00f),
    LARGE("Large", 1.18f),
    EXTRA_LARGE("Extra Large", 1.35f);

    companion object {
        fun fromKey(key: String?): TextSizeOption =
            entries.firstOrNull { it.name == key } ?: MEDIUM
    }
}

data class UserPreferences(
    val isDarkTheme: Boolean = true,
    val defaultLanguage: String = "Hindi",
    val textSizeOption: TextSizeOption = TextSizeOption.MEDIUM,
    val penName: String = "Writer"
)

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.kalamoraDataStore)

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val PEN_NAME = stringPreferencesKey("pen_name")
    }

    val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
                defaultLanguage = prefs[Keys.DEFAULT_LANGUAGE] ?: "Hindi",
                textSizeOption = TextSizeOption.fromKey(prefs[Keys.TEXT_SIZE]),
                penName = prefs[Keys.PEN_NAME]?.ifBlank { "Writer" } ?: "Writer"
            )
        }

    suspend fun setDarkTheme(isDark: Boolean) {
        dataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setDefaultLanguage(language: String) {
        val trimmed = language.trim()
        if (trimmed.isNotEmpty()) {
            dataStore.edit { it[Keys.DEFAULT_LANGUAGE] = trimmed }
        }
    }

    suspend fun setTextSize(option: TextSizeOption) {
        dataStore.edit { it[Keys.TEXT_SIZE] = option.name }
    }

    suspend fun setPenName(name: String) {
        val sanitized = name.trim().ifEmpty { "Writer" }
        dataStore.edit { it[Keys.PEN_NAME] = sanitized }
    }
}
