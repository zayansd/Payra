package com.zayansd.payra.domain.security.model

data class SecuritySettings(
    val isPinSet: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val pinHash: String? = null
)

data class AuthRequest(
    val pin: String,
    val useBiometric: Boolean = false
)

data class AuthResult(
    val success: Boolean,
    val errorMessage: String? = null
)
