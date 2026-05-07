package com.zayansd.payra.domain.payments.model

enum class PaymentDirection { ALL, INCOMING, OUTGOING }

enum class PaymentStatus { COMPLETED, RECEIVED, PENDING }

data class PaymentItem(
    val id: String,
    val title: String,
    val category: String,
    val timeLabel: String,
    val amount: Double,
    val direction: PaymentDirection,
    val status: PaymentStatus
)

data class PaymentDetails(
    val id: String,
    val merchantName: String,
    val merchantLocation: String,
    val dateTime: String,
    val category: String,
    val paymentMethodMasked: String,
    val subtotal: Double,
    val vat: Double,
    val totalAmount: Double,
    val authorizationCode: String
)
