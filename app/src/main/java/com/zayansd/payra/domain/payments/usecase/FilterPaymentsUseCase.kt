package com.zayansd.payra.domain.payments.usecase

import com.zayansd.payra.domain.payments.model.PaymentDirection
import com.zayansd.payra.domain.payments.model.PaymentItem
import com.zayansd.payra.domain.payments.repository.PaymentsRepository
import javax.inject.Inject

class FilterPaymentsUseCase @Inject constructor(
    private val repository: PaymentsRepository
) {
    suspend operator fun invoke(query: String, direction: PaymentDirection): List<PaymentItem> {
        return repository.filterPayments(query = query, direction = direction)
    }
}
