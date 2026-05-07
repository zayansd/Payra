package com.zayansd.payra.data.payments

import com.zayansd.payra.domain.payments.model.PaymentDetails
import com.zayansd.payra.domain.payments.model.PaymentDirection
import com.zayansd.payra.domain.payments.model.PaymentItem
import com.zayansd.payra.domain.payments.model.PaymentStatus
import com.zayansd.payra.domain.payments.repository.PaymentsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PaymentsRepositoryImpl @Inject constructor() : PaymentsRepository {
    private val items = listOf(
        PaymentItem("tx_1", "Apple Store", "Technology", "10:24 AM", -1299.00, PaymentDirection.OUTGOING, PaymentStatus.COMPLETED),
        PaymentItem("tx_2", "Salary Deposit", "Income", "08:00 AM", 5400.00, PaymentDirection.INCOMING, PaymentStatus.RECEIVED),
        PaymentItem("tx_3", "The Bistro Loft", "Dining", "8:45 PM", -84.20, PaymentDirection.OUTGOING, PaymentStatus.COMPLETED),
        PaymentItem("tx_4", "City Power & Light", "Utilities", "2:30 PM", -145.00, PaymentDirection.OUTGOING, PaymentStatus.PENDING),
        PaymentItem("tx_5", "Skyline Airways", "Travel", "11:15 AM", -642.50, PaymentDirection.OUTGOING, PaymentStatus.COMPLETED)
    )

    private val paymentsFlow = MutableStateFlow(items)

    override fun observePayments(): Flow<List<PaymentItem>> = paymentsFlow.asStateFlow()

    override suspend fun getPaymentDetails(transactionId: String): PaymentDetails? {
        val payment = items.firstOrNull { it.id == transactionId } ?: return null
        val total = kotlin.math.abs(payment.amount)
        return PaymentDetails(
            id = payment.id,
            merchantName = payment.title,
            merchantLocation = "New York, NY",
            dateTime = "Oct 24, 2023 10:45 AM EST",
            category = "Electronics Tech & Gadgets",
            paymentMethodMasked = "Visa Signature •••• 9012",
            subtotal = total - 110.0,
            vat = 110.0,
            totalAmount = total,
            authorizationCode = "658190"
        )
    }

    override suspend fun filterPayments(query: String, direction: PaymentDirection): List<PaymentItem> {
        val normalized = query.trim().lowercase()
        return items.filter { item ->
            val queryMatch = normalized.isBlank() ||
                item.title.lowercase().contains(normalized) ||
                item.category.lowercase().contains(normalized)
            val directionMatch = direction == PaymentDirection.ALL || item.direction == direction
            queryMatch && directionMatch
        }
    }
}
