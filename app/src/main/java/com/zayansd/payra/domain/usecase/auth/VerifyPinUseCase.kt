package com.zayansd.payra.domain.usecase.auth

import com.zayansd.payra.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyPinUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(pin: String): Result<Boolean> =
        authRepository.verifyPin(pin)
}
