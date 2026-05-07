package com.zayansd.payra.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

enum class TransactionType { SEND, RECEIVE, TOP_UP, QR_PAYMENT }
enum class TransactionStatus { COMPLETED, PENDING, FAILED, PROCESSING }
enum class TransactionCategory {
    FOOD_DINING, SHOPPING, TRAVEL, UTILITIES, ENTERTAINMENT,
    INCOME, TRANSFER, HEALTHCARE, EDUCATION, OTHER
}

@Parcelize
data class Transaction(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val amount: Double = 0.0,
    val type: TransactionType = TransactionType.SEND,
    val status: TransactionStatus = TransactionStatus.COMPLETED,
    val category: TransactionCategory = TransactionCategory.OTHER,
    val timestamp: Long = System.currentTimeMillis(),
    val recipientId: String = "",
    val recipientName: String = "",
    val recipientPhoto: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val note: String = "",
    val transactionRef: String = "",
    val bankName: String = "",
    val paymentMethod: String = "",
    val subtotal: Double = 0.0,
    val vat: Double = 0.0,
    val authCode: String = "",
    val merchantLocation: String = "",
    val isSynced: Boolean = true
) : Parcelable {
    val isIncoming: Boolean get() = type == TransactionType.RECEIVE || type == TransactionType.TOP_UP
    val displayAmount: String get() = if (isIncoming) "+$${"%.2f".format(amount)}" else "-$${"%.2f".format(amount)}"
}
