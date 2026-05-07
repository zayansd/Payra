package com.zayansd.payra.domain.usecase.transaction

import com.zayansd.payra.domain.model.Transaction
import com.zayansd.payra.domain.repository.AuthRepository
import com.zayansd.payra.domain.repository.TransactionRepository
import javax.inject.Inject

class SendMoneyUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        recipientId: String,
        amount: Double,
        note: String
    ): Result<Transaction> {
        val senderId = authRepository.getCurrentUserId()
            ?: return Result.failure(Exception("User not authenticated"))

        if (amount <= 0) return Result.failure(Exception("Amount must be greater than 0"))
        if (amount > 50000) return Result.failure(Exception("Amount exceeds transfer limit"))

        val balance = transactionRepository.getBalance(senderId)
        if (balance < amount) return Result.failure(Exception("Insufficient balance"))

        return transactionRepository.sendMoney(senderId, recipientId, amount, note)
    }
}
