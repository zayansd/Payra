package com.zayansd.payra.domain.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val payraId: String = "",
    val balance: Double = 0.0,
    val isPinSet: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val memberSince: String = "",
    val tier: String = "Standard",
    val isIdentityVerified: Boolean = false
)
