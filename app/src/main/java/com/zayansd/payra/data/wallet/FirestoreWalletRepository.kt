package com.zayansd.payra.data.wallet

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.firestore.ktx.toObjects
import com.zayansd.payra.domain.wallet.model.Recipient
import com.zayansd.payra.domain.wallet.model.Transaction
import com.zayansd.payra.domain.wallet.model.TransactionStatus
import com.zayansd.payra.domain.wallet.model.TransactionType
import com.zayansd.payra.domain.wallet.model.Wallet
import com.zayansd.payra.domain.wallet.repository.WalletRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreWalletRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : WalletRepository {

    override suspend fun getWallet(userId: String): Result<Wallet> {
        return try {
            val document = firestore.collection("wallets").document(userId).get().await()
            val wallet = document.toObject<Wallet>() ?: Wallet(userId = userId, balance = 1000.0) // Default balance
            Result.success(wallet)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateBalance(userId: String, newBalance: Double): Result<Unit> {
        return try {
            firestore.collection("wallets").document(userId).update(
                mapOf(
                    "balance" to newBalance,
                    "lastUpdated" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeWallet(userId: String): Flow<Wallet> = callbackFlow {
        val listener = firestore.collection("wallets").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val wallet = snapshot?.toObject<Wallet>() ?: Wallet(userId = userId, balance = 1000.0)
                trySend(wallet)
            }
        
        awaitClose { listener.remove() }
    }

    override suspend fun sendMoney(fromUserId: String, toUserId: String, amount: Double, description: String): Result<Transaction> {
        return try {
            // Create transaction record
            val transaction = Transaction(
                id = UUID.randomUUID().toString(),
                fromUserId = fromUserId,
                toUserId = toUserId,
                amount = amount,
                type = TransactionType.SEND,
                status = TransactionStatus.COMPLETED,
                description = description,
                timestamp = System.currentTimeMillis()
            )

            // Save transaction
            firestore.collection("transactions").document(transaction.id).set(transaction).await()

            // Update sender balance
            firestore.runTransaction { transaction ->
                val senderWalletRef = firestore.collection("wallets").document(fromUserId)
                val receiverWalletRef = firestore.collection("wallets").document(toUserId)

                val senderWallet = transaction.get(senderWalletRef).toObject<Wallet>()
                val receiverWallet = transaction.get(receiverWalletRef).toObject<Wallet>()

                if (senderWallet != null && senderWallet.balance >= amount) {
                    // Deduct from sender
                    transaction.update(senderWalletRef, "balance", FieldValue.increment(-amount))
                    // Add to receiver
                    transaction.update(receiverWalletRef, "balance", FieldValue.increment(amount))
                } else {
                    throw Exception("Insufficient balance")
                }
            }.await()

            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTransactionHistory(userId: String): Result<List<Transaction>> {
        return try {
            // Get transactions where user is either sender or receiver
            val sentTransactions = firestore.collection("transactions")
                .whereEqualTo("fromUserId", userId)
                .get()
                .await()
                .toObjects<Transaction>()
            
            val receivedTransactions = firestore.collection("transactions")
                .whereEqualTo("toUserId", userId)
                .get()
                .await()
                .toObjects<Transaction>()
            
            // Combine and sort by timestamp
            val allTransactions = (sentTransactions + receivedTransactions)
                .sortedByDescending { it.timestamp }
            
            Result.success(allTransactions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeTransactions(userId: String): Flow<List<Transaction>> = callbackFlow {
        // Listen to sent transactions
        val sentListener = firestore.collection("transactions")
            .whereEqualTo("fromUserId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val sentTransactions = snapshot?.toObjects<Transaction>() ?: emptyList()
                trySend(sentTransactions)
            }
        
        // Listen to received transactions
        val receivedListener = firestore.collection("transactions")
            .whereEqualTo("toUserId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val receivedTransactions = snapshot?.toObjects<Transaction>() ?: emptyList()
                trySend(receivedTransactions)
            }
        
        awaitClose { 
            sentListener.remove()
            receivedListener.remove()
        }
    }

    override suspend fun getTransactionDetails(transactionId: String): Result<Transaction> {
        return try {
            val document = firestore.collection("transactions").document(transactionId).get().await()
            val transaction = document.toObject<Transaction>()
            if (transaction != null) {
                Result.success(transaction)
            } else {
                Result.failure(Exception("Transaction not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchUsers(query: String): Result<List<Recipient>> {
        return try {
            // Search users by display name or email
            val users = firestore.collection("users")
                .whereGreaterThanOrEqualTo("displayName", query)
                .whereLessThanOrEqualTo("displayName", query + "\uf8ff")
                .limit(10)
                .get()
                .await()
                .toObjects<com.zayansd.payra.domain.wallet.model.UserProfile>()
                .map { user ->
                    Recipient(
                        uid = user.uid,
                        displayName = user.displayName,
                        email = user.email,
                        photoUrl = user.photoUrl,
                        isPayraUser = true
                    )
                }
            
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserProfile(userId: String): Result<Recipient> {
        return try {
            val document = firestore.collection("users").document(userId).get().await()
            val user = document.toObject<com.zayansd.payra.domain.wallet.model.UserProfile>()
            if (user != null) {
                Result.success(
                    Recipient(
                        uid = user.uid,
                        displayName = user.displayName,
                        email = user.email,
                        photoUrl = user.photoUrl,
                        isPayraUser = true
                    )
                )
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateQrPayload(userId: String): Result<String> {
        return try {
            val qrPayload = "payra://user/$userId"
            Result.success(qrPayload)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun validateQrPayload(qrData: String): Result<Recipient> {
        return try {
            // Parse QR data: payra://user/{userId}
            if (qrData.startsWith("payra://user/")) {
                val userId = qrData.substring("payra://user/".length)
                getUserProfile(userId)
            } else {
                Result.failure(Exception("Invalid QR code format"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
