package com.zayansd.payra.presentation.transfer

import com.zayansd.payra.domain.transfer.model.Recipient
import com.zayansd.payra.domain.transfer.model.TransferResult

data class RecipientSelectionUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val recipients: List<Recipient> = emptyList(),
    val errorMessage: String? = null
)

data class TransferAmountUiState(
    val recipient: Recipient? = null,
    val amountInput: String = "",
    val note: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

data class TransferSuccessUiState(
    val result: TransferResult? = null
)
