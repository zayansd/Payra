package com.zayansd.payra.presentation.payments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.domain.payments.usecase.GetPaymentDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PaymentDetailsViewModel @Inject constructor(
    private val getPaymentDetailsUseCase: GetPaymentDetailsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow(PaymentDetailsUiState())
    val state: StateFlow<PaymentDetailsUiState> = _state.asStateFlow()

    init {
        val txId = savedStateHandle.get<String>("txId")
        if (txId == null) {
            _state.update { it.copy(isLoading = false, errorMessage = "Invalid transaction.") }
        } else {
            viewModelScope.launch {
                val details = getPaymentDetailsUseCase(txId)
                _state.update {
                    if (details == null) {
                        it.copy(isLoading = false, errorMessage = "Transaction not found.")
                    } else {
                        it.copy(isLoading = false, details = details, errorMessage = null)
                    }
                }
            }
        }
    }
}
