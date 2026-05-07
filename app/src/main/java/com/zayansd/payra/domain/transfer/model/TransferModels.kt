package com.zayansd.payra.domain.transfer.model

data class Recipient(
    val id: String,
    val name: String,
    val handle: String
)

data class TransferDraft(
    val recipient: Recipient,
    val amount: Double,
    val note: String
)

data class TransferResult(
    val transactionId: String,
    val recipientName: String,
    val amount: Double,
    val timestamp: String
)
