package com.zayansd.payra.domain.profile.model

data class LinkedMethod(
    val id: String,
    val title: String,
    val subtitle: String
)

data class ProfileData(
    val userName: String,
    val memberSince: String,
    val pinActive: Boolean,
    val biometricEnabled: Boolean,
    val twoFactorEnabled: Boolean,
    val pushNotificationsEnabled: Boolean,
    val emailReportsEnabled: Boolean,
    val linkedMethods: List<LinkedMethod>
)
