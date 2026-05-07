package com.zayansd.payra.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "payra_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHOTO = stringPreferencesKey("user_photo")
        val USER_PAYRA_ID = stringPreferencesKey("user_payra_id")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val IS_PIN_SET = booleanPreferencesKey("is_pin_set")
        val IS_BIOMETRIC_ENABLED = booleanPreferencesKey("is_biometric_enabled")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val BALANCE = doublePreferencesKey("balance")
        val MEMBER_SINCE = stringPreferencesKey("member_since")
    }

    val userIdFlow: Flow<String?> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[USER_ID] }

    val isLoggedInFlow: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[IS_LOGGED_IN] ?: false }

    val isPinSetFlow: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[IS_PIN_SET] ?: false }

    val isBiometricEnabledFlow: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[IS_BIOMETRIC_ENABLED] ?: false }

    val isDarkModeFlow: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[IS_DARK_MODE] ?: false }

    val onboardingDoneFlow: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[ONBOARDING_DONE] ?: false }

    val balanceFlow: Flow<Double> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[BALANCE] ?: 0.0 }

    suspend fun saveUserId(userId: String) = dataStore.edit { it[USER_ID] = userId }
    suspend fun saveUserName(name: String) = dataStore.edit { it[USER_NAME] = name }
    suspend fun saveUserEmail(email: String) = dataStore.edit { it[USER_EMAIL] = email }
    suspend fun saveUserPhoto(photo: String) = dataStore.edit { it[USER_PHOTO] = photo }
    suspend fun savePayraId(payraId: String) = dataStore.edit { it[USER_PAYRA_ID] = payraId }
    suspend fun savePinHash(hash: String) = dataStore.edit { it[PIN_HASH] = hash }
    suspend fun setIsPinSet(value: Boolean) = dataStore.edit { it[IS_PIN_SET] = value }
    suspend fun setBiometricEnabled(value: Boolean) = dataStore.edit { it[IS_BIOMETRIC_ENABLED] = value }
    suspend fun setDarkMode(value: Boolean) = dataStore.edit { it[IS_DARK_MODE] = value }
    suspend fun setLoggedIn(value: Boolean) = dataStore.edit { it[IS_LOGGED_IN] = value }
    suspend fun setOnboardingDone(value: Boolean) = dataStore.edit { it[ONBOARDING_DONE] = value }
    suspend fun saveBalance(balance: Double) = dataStore.edit { it[BALANCE] = balance }
    suspend fun saveMemberSince(date: String) = dataStore.edit { it[MEMBER_SINCE] = date }

    suspend fun getPinHash(): String? = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[PIN_HASH] }
        .let { flow ->
            var result: String? = null
            flow.collect { result = it }
            result
        }

    suspend fun clearAll() = dataStore.edit { it.clear() }
}
