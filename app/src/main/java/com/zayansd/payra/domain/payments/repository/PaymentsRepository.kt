package com.zayansd.payra.domain.payments.repository

import com.zayansd.payra.domain.payments.model.PaymentDetails
import com.zayansd.payra.domain.payments.model.PaymentDirection
import com.zayansd.payra.domain.payments.model.PaymentItem
import kotlinx.coroutines.flow.Flow

interface PaymentsRepository {
    fun observePayments(): Flow<List<PaymentItem>>
    suspend fun getPaymentDetails(transactionId: String): PaymentDetails?
    suspend fun filterPayments(query: String, direction: PaymentDirection): List<PaymentItem>
}
