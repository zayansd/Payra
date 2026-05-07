package com.zayansd.payra.domain.profile.repository

import com.zayansd.payra.domain.profile.model.ProfileData
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfile(): Flow<ProfileData>
    suspend fun setBiometricEnabled(enabled: Boolean)
    suspend fun setTwoFactorEnabled(enabled: Boolean)
    suspend fun setPushNotificationsEnabled(enabled: Boolean)
    suspend fun setEmailReportsEnabled(enabled: Boolean)
}
