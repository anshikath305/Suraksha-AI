package com.surakshaai.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository private constructor(private val dataStore: DataStore<Preferences>) {

    val userName: Flow<String> = dataStore.data.map { prefs ->
        prefs[USER_NAME] ?: ""
    }

    val emergencyMessage: Flow<String> = dataStore.data.map { prefs ->
        prefs[EMERGENCY_MESSAGE] ?: "I need help. Please reach me now."
    }

    val stealthMode: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[STEALTH_MODE] ?: false
    }

    suspend fun updateUserName(name: String) {
        dataStore.edit { prefs -> prefs[USER_NAME] = name }
    }

    suspend fun updateEmergencyMessage(message: String) {
        dataStore.edit { prefs -> prefs[EMERGENCY_MESSAGE] = message }
    }

    suspend fun updateStealthMode(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[STEALTH_MODE] = enabled }
    }

    companion object {
        private val Context.dataStore by preferencesDataStore(name = "surakshaai_settings")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val EMERGENCY_MESSAGE = stringPreferencesKey("emergency_message")
        private val STEALTH_MODE = booleanPreferencesKey("stealth_mode")

        fun from(context: Context): SettingsRepository = SettingsRepository(context.dataStore)
    }
}

