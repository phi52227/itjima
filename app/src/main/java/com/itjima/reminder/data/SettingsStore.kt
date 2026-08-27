package com.itjima.reminder.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("hasSeenPermissionOnboarding")
        val ALARM_ID_COUNTER = intPreferencesKey("alarmIdCounter")
    }

    val hasSeenOnboarding: Flow<Boolean> =
        context.settingsDataStore.data.map { it[Keys.HAS_SEEN_ONBOARDING] ?: false }

    suspend fun setSeenOnboarding() {
        context.settingsDataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = true }
    }

    suspend fun nextAlarmId(): Int {
        var next = 0
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.ALARM_ID_COUNTER] ?: 1
            next = current
            prefs[Keys.ALARM_ID_COUNTER] = current + 1
        }
        return next
    }
}
