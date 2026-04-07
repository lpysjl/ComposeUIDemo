package com.example.mydemo.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    val expiryThresholdDays: Flow<Int> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_THRESHOLD] ?: DEFAULT_THRESHOLD
    }

    suspend fun setExpiryThresholdDays(days: Int) {
        context.settingsDataStore.edit { it[KEY_THRESHOLD] = days.coerceIn(1, 60) }
    }

    companion object {
        const val DEFAULT_THRESHOLD = 3
        private val KEY_THRESHOLD = intPreferencesKey("expiry_threshold_days")
    }
}
