package com.zayansd.payra.domain.usecase.auth

import com.zayansd.payra.domain.repository.AuthRepository
import javax.inject.Inject

class SetPinUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(pin: String): Result<Unit> =
        authRepository.setPin(pin)
}
