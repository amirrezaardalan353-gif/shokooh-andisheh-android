package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface SessionPreferencesStore {
    val loggedInMobile: Flow<String?>
    val notifyClassStart: Flow<Boolean>
    val notifyDeadline: Flow<Boolean>
    suspend fun setLoggedInMobile(mobile: String?)
    suspend fun setNotifyClassStart(enabled: Boolean)
    suspend fun setNotifyDeadline(enabled: Boolean)
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shokooh_prefs")

class PreferencesManager(private val context: Context) : SessionPreferencesStore {

    private object Keys {
        val LOGGED_IN_MOBILE = stringPreferencesKey("logged_in_mobile")
        val NOTIFY_CLASS_START = booleanPreferencesKey("notify_class_start")
        val NOTIFY_DEADLINE = booleanPreferencesKey("notify_deadline")
    }

    override val loggedInMobile: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_MOBILE]
    }

    override val notifyClassStart: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFY_CLASS_START] ?: true
    }

    override val notifyDeadline: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFY_DEADLINE] ?: true
    }

    override suspend fun setLoggedInMobile(mobile: String?) {
        context.dataStore.edit { prefs ->
            if (mobile == null) {
                prefs.remove(Keys.LOGGED_IN_MOBILE)
            } else {
                prefs[Keys.LOGGED_IN_MOBILE] = mobile
            }
        }
    }

    override suspend fun setNotifyClassStart(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFY_CLASS_START] = enabled
        }
    }

    override suspend fun setNotifyDeadline(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFY_DEADLINE] = enabled
        }
    }
}
