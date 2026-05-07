package com.zayansd.payra.domain.auth.usecase

import com.zayansd.payra.domain.auth.model.AuthUser
import com.zayansd.payra.domain.auth.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): Flow<AuthUser?> = repository.observeCurrentUser()
}
