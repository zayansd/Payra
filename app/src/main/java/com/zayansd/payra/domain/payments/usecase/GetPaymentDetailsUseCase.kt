package com.zayansd.payra.domain.payments.usecase

import com.zayansd.payra.domain.payments.model.PaymentDetails
import com.zayansd.payra.domain.payments.repository.PaymentsRepository
import javax.inject.Inject

class GetPaymentDetailsUseCase @Inject constructor(
    private val repository: PaymentsRepository
) {
    suspend operator fun invoke(transactionId: String): PaymentDetails? {
        return repository.getPaymentDetails(transactionId)
    }
}
