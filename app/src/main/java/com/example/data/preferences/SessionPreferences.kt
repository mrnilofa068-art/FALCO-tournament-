package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "flco_session_prefs")

data class SessionState(
    val isInitialized: Boolean = false,
    val loggedInUserId: String? = null,
    val pendingRecoveryUserId: String? = null,
    val isAdminLoggedIn: Boolean = false
)

class SessionPreferences(private val context: Context) {
    companion object {
        private val KEY_LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        private val KEY_PENDING_RECOVERY_USER_ID = stringPreferencesKey("pending_recovery_user_id")
        private val KEY_IS_ADMIN_LOGGED_IN = booleanPreferencesKey("is_admin_logged_in")
        private val KEY_ADMIN_PASSWORD = stringPreferencesKey("admin_password")
        const val DEFAULT_ADMIN_PASSWORD = "sam1234"
    }

    val sessionFlow: Flow<SessionState> = context.sessionDataStore.data.map { prefs ->
        SessionState(
            isInitialized = true,
            loggedInUserId = prefs[KEY_LOGGED_IN_USER_ID],
            pendingRecoveryUserId = prefs[KEY_PENDING_RECOVERY_USER_ID],
            isAdminLoggedIn = prefs[KEY_IS_ADMIN_LOGGED_IN] ?: false
        )
    }

    suspend fun setLoggedInUser(userId: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_LOGGED_IN_USER_ID] = userId
            prefs.remove(KEY_PENDING_RECOVERY_USER_ID)
            prefs[KEY_IS_ADMIN_LOGGED_IN] = false
        }
    }

    suspend fun setPendingRecoveryUser(userId: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_PENDING_RECOVERY_USER_ID] = userId
            prefs.remove(KEY_LOGGED_IN_USER_ID)
            prefs[KEY_IS_ADMIN_LOGGED_IN] = false
        }
    }

    suspend fun setAdminLoggedIn(loggedIn: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_IS_ADMIN_LOGGED_IN] = loggedIn
            if (loggedIn) {
                prefs.remove(KEY_LOGGED_IN_USER_ID)
                prefs.remove(KEY_PENDING_RECOVERY_USER_ID)
            }
        }
    }

    suspend fun logoutAll() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(KEY_LOGGED_IN_USER_ID)
            prefs.remove(KEY_PENDING_RECOVERY_USER_ID)
            prefs[KEY_IS_ADMIN_LOGGED_IN] = false
        }
    }

    suspend fun getAdminPassword(): String {
        return context.sessionDataStore.data.first()[KEY_ADMIN_PASSWORD] ?: DEFAULT_ADMIN_PASSWORD
    }

    suspend fun setAdminPassword(newPassword: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ADMIN_PASSWORD] = newPassword
        }
    }
}
