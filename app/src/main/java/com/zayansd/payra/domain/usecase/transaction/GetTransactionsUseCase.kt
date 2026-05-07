package com.zayansd.payra.domain.usecase.transaction

import com.zayansd.payra.domain.model.Transaction
import com.zayansd.payra.domain.repository.AuthRepository
import com.zayansd.payra.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<List<Transaction>> {
        val userId = authRepository.getCurrentUserId() ?: return emptyFlow()
        return transactionRepository.getTransactions(userId)
    }
}
