package com.zayansd.payra.domain.security.repository

interface SecurityRepository {
    suspend fun ensureDefaultPin()
    suspend fun verifyPin(pin: String): Boolean
    suspend fun isBiometricEnabled(): Boolean
    suspend fun setBiometricEnabled(enabled: Boolean)
}
