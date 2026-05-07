package com.zayansd.payra.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.zayansd.payra.data.local.dao.TransactionDao
import com.zayansd.payra.data.local.datastore.UserPreferences
import com.zayansd.payra.data.local.entity.toEntity
import com.zayansd.payra.domain.model.*
import com.zayansd.payra.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val firestore: FirebaseFirestore,
    private val userPreferences: UserPreferences
) : TransactionRepository {

    override fun getTransactions(userId: String): Flow<List<Transaction>> =
        transactionDao.getTransactions(userId).map { list -> list.map { it.toDomain() } }

    override fun getRecentTransactions(userId: String, limit: Int): Flow<List<Transaction>> =
        transactionDao.getRecentTransactions(userId, limit).map { list -> list.map { it.toDomain() } }

    override suspend fun getTransactionById(id: String): Transaction? =
        transactionDao.getTransactionById(id)?.toDomain()

    override suspend fun sendMoney(
        senderId: String,
        recipientId: String,
        amount: Double,
        note: String
    ): Result<Transaction> = runCatching {
        val txId = "PAY-${UUID.randomUUID().toString().take(8).uppercase()}-TX"

        // Get recipient info from Firestore
        val recipientDoc = firestore.collection("users").document(recipientId).get().await()
        val recipientName = recipientDoc.getString("name") ?: "Unknown"
        val recipientPhoto = recipientDoc.getString("photoUrl") ?: ""

        // Get sender info
        val senderDoc = firestore.collection("users").document(senderId).get().await()
        val senderName = senderDoc.getString("name") ?: "Unknown"
        val currentBalance = (senderDoc.getDouble("balance") ?: 0.0)

        if (currentBalance < amount) throw Exception("Insufficient balance")

        val transaction = Transaction(
            id = txId,
            title = recipientName,
            subtitle = "Transfer",
            amount = amount,
            type = TransactionType.SEND,
            status = TransactionStatus.COMPLETED,
            category = TransactionCategory.TRANSFER,
            timestamp = System.currentTimeMillis(),
            recipientId = recipientId,
            recipientName = recipientName,
            recipientPhoto = recipientPhoto,
            senderId = senderId,
            senderName = senderName,
            note = note,
            transactionRef = txId,
            subtotal = amount,
            vat = 0.0,
            isSynced = false
        )

        // Save locally first (offline-first)
        transactionDao.insertTransaction(transaction.toEntity(senderId))

        // Update Firestore
        val batch = firestore.batch()
        val senderRef = firestore.collection("users").document(senderId)
        val recipientRef = firestore.collection("users").document(recipientId)
        val txRef = firestore.collection("transactions").document(txId)

        batch.update(senderRef, "balance", currentBalance - amount)
        batch.update(recipientRef, "balance", com.google.firebase.firestore.FieldValue.increment(amount))
        batch.set(txRef, mapOf(
            "id" to txId,
            "senderId" to senderId,
            "recipientId" to recipientId,
            "amount" to amount,
            "note" to note,
            "timestamp" to transaction.timestamp,
            "status" to "COMPLETED",
            "type" to "SEND"
        ))
        batch.commit().await()

        // Update local balance
        userPreferences.saveBalance(currentBalance - amount)
        transactionDao.markAsSynced(txId)

        transaction.copy(isSynced = true)
    }

    override suspend fun processQrPayment(
        senderId: String,
        qrData: String,
        amount: Double
    ): Result<Transaction> = runCatching {
        // Parse QR data to get recipient payraId
        val recipientPayraId = qrData.substringAfter("payraId=").substringBefore("&")
        val recipientDoc = firestore.collection("users")
            .whereEqualTo("payraId", recipientPayraId).get().await()

        if (recipientDoc.isEmpty) throw Exception("Invalid QR code")

        val recipient = recipientDoc.documents.first()
        sendMoney(senderId, recipient.id, amount, "QR Payment").getOrThrow()
    }

    override suspend fun syncPendingTransactions(userId: String) {
        val pending = transactionDao.getPendingTransactions(userId)
        pending.forEach { entity ->
            try {
                firestore.collection("transactions").document(entity.id).set(
                    mapOf(
                        "id" to entity.id,
                        "senderId" to entity.senderId,
                        "recipientId" to entity.recipientId,
                        "amount" to entity.amount,
                        "note" to entity.note,
                        "timestamp" to entity.timestamp,
                        "status" to entity.status,
                        "type" to entity.type
                    )
                ).await()
                transactionDao.markAsSynced(entity.id)
            } catch (e: Exception) {
                // Will retry next sync
            }
        }
    }

    override fun searchTransactions(userId: String, query: String): Flow<List<Transaction>> =
        transactionDao.searchTransactions(userId, query).map { list -> list.map { it.toDomain() } }

    override suspend fun getBalance(userId: String): Double {
        return try {
            val doc = firestore.collection("users").document(userId).get().await()
            (doc.getDouble("balance") ?: 0.0).also { userPreferences.saveBalance(it) }
        } catch (e: Exception) {
            userPreferences.balanceFlow.let { flow ->
                var result = 0.0
                flow.collect { result = it }
                result
            }
        }
    }

    override fun observeBalance(userId: String): Flow<Double> = userPreferences.balanceFlow
}
