package com.zayansd.payra.data.profile

import com.zayansd.payra.domain.profile.model.LinkedMethod
import com.zayansd.payra.domain.profile.model.ProfileData
import com.zayansd.payra.domain.profile.repository.ProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProfileRepositoryImpl @Inject constructor() : ProfileRepository {
    private val profileFlow = MutableStateFlow(
        ProfileData(
            userName = "Julian Thorne",
            memberSince = "Premium Member • Since 2022",
            pinActive = true,
            biometricEnabled = true,
            twoFactorEnabled = false,
            pushNotificationsEnabled = true,
            emailReportsEnabled = true,
            linkedMethods = listOf(
                LinkedMethod("bank_1", "Chase Bank Account", "Direct Deposit Linked"),
                LinkedMethod("card_1", "Visa ending in ••82", "Primary Card")
            )
        )
    )

    override fun observeProfile(): Flow<ProfileData> = profileFlow.asStateFlow()

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        profileFlow.update { it.copy(biometricEnabled = enabled) }
    }

    override suspend fun setTwoFactorEnabled(enabled: Boolean) {
        profileFlow.update { it.copy(twoFactorEnabled = enabled) }
    }

    override suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        profileFlow.update { it.copy(pushNotificationsEnabled = enabled) }
    }

    override suspend fun setEmailReportsEnabled(enabled: Boolean) {
        profileFlow.update { it.copy(emailReportsEnabled = enabled) }
    }
}
