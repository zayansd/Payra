package com.zayansd.payra.domain.wallet.model

data class Wallet(
    val userId: String,
    val balance: Double,
    val currency: String = "USD",
    val lastUpdated: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

data class Transaction(
    val id: String = "",
    val fromUserId: String,
    val toUserId: String,
    val amount: Double,
    val currency: String = "USD",
    val type: TransactionType,
    val status: TransactionStatus,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val metadata: Map<String, Any> = emptyMap()
)

enum class TransactionType {
    SEND,
    RECEIVE,
    DEPOSIT,
    WITHDRAWAL
}

enum class TransactionStatus {
    PENDING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val phoneNumber: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis(),
    val isEmailVerified: Boolean = false
)

data class Recipient(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val isPayraUser: Boolean = true
)
