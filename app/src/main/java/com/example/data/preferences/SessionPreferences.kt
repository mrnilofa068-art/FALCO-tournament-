package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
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

data class PaymentNumbers(
    val bkash: String = "",
    val nagad: String = "",
    val rocket: String = "",
    val binancePay: String = ""
) {
    fun forMethod(method: String): String = when (method) {
        "bKash" -> bkash
        "Nagad" -> nagad
        "Rocket" -> rocket
        "Binance Pay" -> binancePay
        else -> ""
    }
}

class SessionPreferences(private val context: Context) {
    companion object {
        private val KEY_LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        private val KEY_PENDING_RECOVERY_USER_ID = stringPreferencesKey("pending_recovery_user_id")
        private val KEY_IS_ADMIN_LOGGED_IN = booleanPreferencesKey("is_admin_logged_in")
        private val KEY_ADMIN_PASSWORD = stringPreferencesKey("admin_password_10digit")
        private val KEY_BKASH_NUMBER = stringPreferencesKey("pay_bkash_number")
        private val KEY_NAGAD_NUMBER = stringPreferencesKey("pay_nagad_number")
        private val KEY_ROCKET_NUMBER = stringPreferencesKey("pay_rocket_number")
        private val KEY_BINANCE_ID = stringPreferencesKey("pay_binance_id")
        private val KEY_LAST_USER_SEQUENCE = longPreferencesKey("last_user_sequence")
        const val DEFAULT_ADMIN_PASSWORD = "1122334455"
    }

    val lastUserSequenceFlow: Flow<Long> = context.sessionDataStore.data.map { prefs ->
        prefs[KEY_LAST_USER_SEQUENCE] ?: 0L
    }

    val sessionFlow: Flow<SessionState> = context.sessionDataStore.data.map { prefs ->
        SessionState(
            isInitialized = true,
            loggedInUserId = prefs[KEY_LOGGED_IN_USER_ID],
            pendingRecoveryUserId = prefs[KEY_PENDING_RECOVERY_USER_ID],
            isAdminLoggedIn = prefs[KEY_IS_ADMIN_LOGGED_IN] ?: false
        )
    }

    val paymentNumbersFlow: Flow<PaymentNumbers> = context.sessionDataStore.data.map { prefs ->
        PaymentNumbers(
            bkash = prefs[KEY_BKASH_NUMBER] ?: "",
            nagad = prefs[KEY_NAGAD_NUMBER] ?: "",
            rocket = prefs[KEY_ROCKET_NUMBER] ?: "",
            binancePay = prefs[KEY_BINANCE_ID] ?: ""
        )
    }

    suspend fun setPaymentNumbers(numbers: PaymentNumbers) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_BKASH_NUMBER] = numbers.bkash.trim()
            prefs[KEY_NAGAD_NUMBER] = numbers.nagad.trim()
            prefs[KEY_ROCKET_NUMBER] = numbers.rocket.trim()
            prefs[KEY_BINANCE_ID] = numbers.binancePay.trim()
        }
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

    suspend fun getLastUserSequence(): Long {
        return context.sessionDataStore.data.first()[KEY_LAST_USER_SEQUENCE] ?: 0L
    }

    suspend fun updateLastUserSequence(sequenceNumber: Long) {
        context.sessionDataStore.edit { prefs ->
            val current = prefs[KEY_LAST_USER_SEQUENCE] ?: 0L
            if (sequenceNumber > current) {
                prefs[KEY_LAST_USER_SEQUENCE] = sequenceNumber
            }
        }
    }
}
