package com.zayansd.payra.domain.profile.usecase

import com.zayansd.payra.domain.profile.model.ProfileData
import com.zayansd.payra.domain.profile.repository.ProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    operator fun invoke(): Flow<ProfileData> = repository.observeProfile()
}

class SetBiometricEnabledUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setBiometricEnabled(enabled)
}

class SetTwoFactorEnabledUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setTwoFactorEnabled(enabled)
}

class SetPushNotificationsEnabledUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setPushNotificationsEnabled(enabled)
}

class SetEmailReportsEnabledUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setEmailReportsEnabled(enabled)
}
