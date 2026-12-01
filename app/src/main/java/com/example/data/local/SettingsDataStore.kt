package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sakukuDataStore by preferencesDataStore(name = "sakuku_settings")

data class AppSettings(
    val monthlyLimit: Long = 3_000_000L,
    val dailyLimit: Long = 100_000L,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentId: String = "teal"
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val MONTHLY_LIMIT = longPreferencesKey("monthly_limit")
        val DAILY_LIMIT = longPreferencesKey("daily_limit")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_ID = stringPreferencesKey("accent_id")
    }

    val settingsFlow: Flow<AppSettings> = context.sakukuDataStore.data.map { prefs ->
        AppSettings(
            monthlyLimit = prefs[Keys.MONTHLY_LIMIT] ?: 3_000_000L,
            dailyLimit = prefs[Keys.DAILY_LIMIT] ?: 100_000L,
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: "light"),
            accentId = prefs[Keys.ACCENT_ID] ?: "teal"
        )
    }

    suspend fun updateBudgets(monthlyLimit: Long, dailyLimit: Long) {
        context.sakukuDataStore.edit { prefs ->
            prefs[Keys.MONTHLY_LIMIT] = monthlyLimit.coerceAtLeast(0L)
            prefs[Keys.DAILY_LIMIT] = dailyLimit.coerceAtLeast(0L)
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.sakukuDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.key
        }
    }

    suspend fun updateAccentId(accentId: String) {
        context.sakukuDataStore.edit { prefs ->
            prefs[Keys.ACCENT_ID] = accentId
        }
    }
}
