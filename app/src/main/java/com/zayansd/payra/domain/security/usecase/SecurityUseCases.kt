package com.zayansd.payra.domain.security.usecase

import com.zayansd.payra.domain.security.repository.SecurityRepository
import javax.inject.Inject

class EnsureDefaultPinUseCase @Inject constructor(
    private val repository: SecurityRepository
) {
    suspend operator fun invoke() = repository.ensureDefaultPin()
}

class VerifyPinUseCase @Inject constructor(
    private val repository: SecurityRepository
) {
    suspend operator fun invoke(pin: String): Boolean = repository.verifyPin(pin)
}

class IsBiometricEnabledUseCase @Inject constructor(
    private val repository: SecurityRepository
) {
    suspend operator fun invoke(): Boolean = repository.isBiometricEnabled()
}
