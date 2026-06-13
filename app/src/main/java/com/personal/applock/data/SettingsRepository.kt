package com.personal.applock.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "applock_settings")

/**
 * Non-secret app config + locked-app list in DataStore.
 * Locked set is read by the AccessibilityService on a hot in-memory cache (see LockState).
 */
class SettingsRepository(private val context: Context) {

    val lockedApps: Flow<Set<String>> =
        context.dataStore.data.map { it[LOCKED_APPS] ?: emptySet() }

    val fingerprintEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[FINGERPRINT] ?: true }

    val autoLockMode: Flow<AutoLockMode> =
        context.dataStore.data.map {
            AutoLockMode.entries.getOrElse(it[AUTO_LOCK] ?: 0) { AutoLockMode.IMMEDIATELY }
        }

    val lockNewApps: Flow<Boolean> =
        context.dataStore.data.map { it[LOCK_NEW_APPS] ?: false }

    suspend fun setLocked(pkg: String, locked: Boolean) {
        context.dataStore.edit { prefs ->
            val cur = (prefs[LOCKED_APPS] ?: emptySet()).toMutableSet()
            if (locked) cur.add(pkg) else cur.remove(pkg)
            prefs[LOCKED_APPS] = cur
        }
    }

    suspend fun setFingerprint(enabled: Boolean) {
        context.dataStore.edit { it[FINGERPRINT] = enabled }
    }

    suspend fun setAutoLockMode(mode: AutoLockMode) {
        context.dataStore.edit { it[AUTO_LOCK] = mode.ordinal }
    }

    suspend fun setLockNewApps(enabled: Boolean) {
        context.dataStore.edit { it[LOCK_NEW_APPS] = enabled }
    }

    companion object {
        private val LOCKED_APPS = stringSetPreferencesKey("locked_apps")
        private val FINGERPRINT = booleanPreferencesKey("fingerprint_enabled")
        private val AUTO_LOCK = intPreferencesKey("auto_lock_mode")
        private val LOCK_NEW_APPS = booleanPreferencesKey("lock_new_apps")
    }
}
