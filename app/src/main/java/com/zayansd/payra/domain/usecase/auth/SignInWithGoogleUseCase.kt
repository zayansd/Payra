package com.zayansd.payra.domain.usecase.auth

import com.zayansd.payra.domain.model.User
import com.zayansd.payra.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<User> =
        authRepository.signInWithGoogle(idToken)
}
