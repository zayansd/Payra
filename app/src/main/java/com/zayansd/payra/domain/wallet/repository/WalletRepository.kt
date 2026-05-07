package com.zayansd.payra.domain.wallet.repository

import com.zayansd.payra.domain.wallet.model.Transaction
import com.zayansd.payra.domain.wallet.model.Wallet
import com.zayansd.payra.domain.wallet.model.Recipient
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    // Wallet operations
    suspend fun getWallet(userId: String): Result<Wallet>
    suspend fun updateBalance(userId: String, newBalance: Double): Result<Unit>
    fun observeWallet(userId: String): Flow<Wallet>
    
    // Transaction operations
    suspend fun sendMoney(fromUserId: String, toUserId: String, amount: Double, description: String): Result<Transaction>
    suspend fun getTransactionHistory(userId: String): Result<List<Transaction>>
    fun observeTransactions(userId: String): Flow<List<Transaction>>
    suspend fun getTransactionDetails(transactionId: String): Result<Transaction>
    
    // User search
    suspend fun searchUsers(query: String): Result<List<Recipient>>
    suspend fun getUserProfile(userId: String): Result<Recipient>
    
    // QR code operations
    suspend fun generateQrPayload(userId: String): Result<String>
    suspend fun validateQrPayload(qrData: String): Result<Recipient>
}
