package com.zayansd.payra.presentation.payments

import com.zayansd.payra.domain.payments.model.PaymentDirection
import com.zayansd.payra.domain.payments.model.PaymentDetails
import com.zayansd.payra.domain.payments.model.PaymentItem

data class PaymentsUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedDirection: PaymentDirection = PaymentDirection.ALL,
    val items: List<PaymentItem> = emptyList(),
    val errorMessage: String? = null
)

data class PaymentDetailsUiState(
    val isLoading: Boolean = true,
    val details: PaymentDetails? = null,
    val errorMessage: String? = null
)
