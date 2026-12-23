package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.BackgroundPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zakhrafa_keys_prefs")

data class ClipboardItem(
    val id: String,
    val text: String,
    val timestampMs: Long
)

data class UserPreferences(
    val accentPreset: AccentPreset = AccentPreset.CYAN,
    val backgroundPreset: BackgroundPreset = BackgroundPreset.MIDNIGHT,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val activeLanguageId: String = "ar",
    val clipboardHistory: List<ClipboardItem> = emptyList()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ACCENT = stringPreferencesKey("accent_preset")
        val BACKGROUND = stringPreferencesKey("background_preset")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val HAPTIC = booleanPreferencesKey("haptic_enabled")
        val LANGUAGE = stringPreferencesKey("active_language")
        val CLIPBOARD_JSON = stringPreferencesKey("clipboard_history_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            accentPreset = AccentPreset.fromId(prefs[Keys.ACCENT]),
            backgroundPreset = BackgroundPreset.fromId(prefs[Keys.BACKGROUND]),
            soundEnabled = prefs[Keys.SOUND] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC] ?: true,
            activeLanguageId = prefs[Keys.LANGUAGE] ?: "ar",
            clipboardHistory = parseClipboardHistory(prefs[Keys.CLIPBOARD_JSON])
        )
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.dataStore.edit { it[Keys.ACCENT] = preset.id }
    }

    suspend fun setBackgroundPreset(preset: BackgroundPreset) {
        context.dataStore.edit { it[Keys.BACKGROUND] = preset.id }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC] = enabled }
    }

    suspend fun setActiveLanguage(languageId: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = languageId }
    }

    suspend fun saveClipboardHistory(items: List<ClipboardItem>) {
        val trimmed = items.take(MAX_CLIPBOARD_ITEMS)
        context.dataStore.edit { it[Keys.CLIPBOARD_JSON] = encodeClipboardHistory(trimmed) }
    }

    private fun parseClipboardHistory(json: String?): List<ClipboardItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val text = obj.optString("text")
                    val ts = obj.optLong("ts", 0L)
                    if (id.isNotBlank() && text.isNotEmpty()) {
                        add(ClipboardItem(id = id, text = text, timestampMs = ts))
                    }
                }
            }.take(MAX_CLIPBOARD_ITEMS)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeClipboardHistory(items: List<ClipboardItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("text", item.text)
                .put("ts", item.timestampMs)
            array.put(obj)
        }
        return array.toString()
    }

    companion object {
        const val MAX_CLIPBOARD_ITEMS = 10
    }
}
