package com.zayansd.payra.presentation.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.domain.payments.model.PaymentDirection
import com.zayansd.payra.domain.payments.usecase.FilterPaymentsUseCase
import com.zayansd.payra.domain.payments.usecase.ObservePaymentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val observePaymentsUseCase: ObservePaymentsUseCase,
    private val filterPaymentsUseCase: FilterPaymentsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PaymentsUiState())
    val state: StateFlow<PaymentsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observePaymentsUseCase().collect { list ->
                _state.update { it.copy(isLoading = false, items = list, errorMessage = null) }
            }
        }
    }

    fun onSearchChanged(query: String) {
        _state.update { it.copy(searchQuery = query) }
        filter()
    }

    fun onDirectionChanged(direction: PaymentDirection) {
        _state.update { it.copy(selectedDirection = direction) }
        filter()
    }

    private fun filter() {
        val query = state.value.searchQuery
        val direction = state.value.selectedDirection
        viewModelScope.launch {
            val filtered = filterPaymentsUseCase(query = query, direction = direction)
            _state.update { it.copy(items = filtered, isLoading = false) }
        }
    }
}
