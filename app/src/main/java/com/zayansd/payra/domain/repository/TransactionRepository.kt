package com.zayansd.payra.domain.repository

import com.zayansd.payra.domain.model.Transaction
import com.zayansd.payra.domain.model.TransactionStatus
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getTransactions(userId: String): Flow<List<Transaction>>
    fun getRecentTransactions(userId: String, limit: Int = 5): Flow<List<Transaction>>
    suspend fun getTransactionById(id: String): Transaction?
    suspend fun sendMoney(
        senderId: String,
        recipientId: String,
        amount: Double,
        note: String
    ): Result<Transaction>
    suspend fun processQrPayment(
        senderId: String,
        qrData: String,
        amount: Double
    ): Result<Transaction>
    suspend fun syncPendingTransactions(userId: String)
    fun searchTransactions(userId: String, query: String): Flow<List<Transaction>>
    suspend fun getBalance(userId: String): Double
    fun observeBalance(userId: String): Flow<Double>
}
