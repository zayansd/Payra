package com.zayansd.payra.domain.payments.usecase

import com.zayansd.payra.domain.payments.model.PaymentItem
import com.zayansd.payra.domain.payments.repository.PaymentsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObservePaymentsUseCase @Inject constructor(
    private val repository: PaymentsRepository
) {
    operator fun invoke(): Flow<List<PaymentItem>> = repository.observePayments()
}
