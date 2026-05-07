package com.zayansd.payra.data.security

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zayansd.payra.domain.security.repository.SecurityRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.securityDataStore by preferencesDataStore(name = "payra_security")

class SecurityRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SecurityRepository {

    private object Keys {
        val PIN_HASH: Preferences.Key<String> = stringPreferencesKey("pin_hash")
        val BIOMETRIC_ENABLED: Preferences.Key<Boolean> = booleanPreferencesKey("biometric_enabled")
    }

    override suspend fun ensureDefaultPin() {
        val preferences = context.securityDataStore.data.first()
        if (preferences[Keys.PIN_HASH].isNullOrBlank()) {
            context.securityDataStore.edit { prefs ->
                prefs[Keys.PIN_HASH] = sha256("1234")
                if (prefs[Keys.BIOMETRIC_ENABLED] == null) {
                    prefs[Keys.BIOMETRIC_ENABLED] = true
                }
            }
        }
    }

    override suspend fun verifyPin(pin: String): Boolean {
        val hash = context.securityDataStore.data.map { prefs ->
            prefs[Keys.PIN_HASH]
        }.first() ?: return false
        return sha256(pin) == hash
    }

    override suspend fun isBiometricEnabled(): Boolean {
        return context.securityDataStore.data.map { prefs ->
            prefs[Keys.BIOMETRIC_ENABLED] ?: true
        }.first()
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENABLED] = enabled
        }
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
