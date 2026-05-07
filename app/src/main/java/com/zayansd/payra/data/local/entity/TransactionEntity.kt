package com.zayansd.payra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zayansd.payra.domain.model.Transaction
import com.zayansd.payra.domain.model.TransactionCategory
import com.zayansd.payra.domain.model.TransactionStatus
import com.zayansd.payra.domain.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val type: String,
    val status: String,
    val category: String,
    val timestamp: Long,
    val recipientId: String,
    val recipientName: String,
    val recipientPhoto: String,
    val senderId: String,
    val senderName: String,
    val note: String,
    val transactionRef: String,
    val bankName: String,
    val paymentMethod: String,
    val subtotal: Double,
    val vat: Double,
    val authCode: String,
    val merchantLocation: String,
    val isSynced: Boolean
) {
    fun toDomain(): Transaction = Transaction(
        id = id,
        title = title,
        subtitle = subtitle,
        amount = amount,
        type = TransactionType.valueOf(type),
        status = TransactionStatus.valueOf(status),
        category = TransactionCategory.valueOf(category),
        timestamp = timestamp,
        recipientId = recipientId,
        recipientName = recipientName,
        recipientPhoto = recipientPhoto,
        senderId = senderId,
        senderName = senderName,
        note = note,
        transactionRef = transactionRef,
        bankName = bankName,
        paymentMethod = paymentMethod,
        subtotal = subtotal,
        vat = vat,
        authCode = authCode,
        merchantLocation = merchantLocation,
        isSynced = isSynced
    )
}

fun Transaction.toEntity(userId: String) = TransactionEntity(
    id = id,
    userId = userId,
    title = title,
    subtitle = subtitle,
    amount = amount,
    type = type.name,
    status = status.name,
    category = category.name,
    timestamp = timestamp,
    recipientId = recipientId,
    recipientName = recipientName,
    recipientPhoto = recipientPhoto,
    senderId = senderId,
    senderName = senderName,
    note = note,
    transactionRef = transactionRef,
    bankName = bankName,
    paymentMethod = paymentMethod,
    subtotal = subtotal,
    vat = vat,
    authCode = authCode,
    merchantLocation = merchantLocation,
    isSynced = isSynced
)
