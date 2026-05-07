package com.zayansd.payra.presentation.transfer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.domain.transfer.model.Recipient
import com.zayansd.payra.domain.transfer.usecase.SearchRecipientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransferAmountViewModel @Inject constructor(
    private val searchRecipientsUseCase: SearchRecipientsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow(TransferAmountUiState())
    val state: StateFlow<TransferAmountUiState> = _state.asStateFlow()

    init {
        val recipientId = savedStateHandle.get<String>("recipientId")
        if (recipientId != null) {
            viewModelScope.launch {
                val recipient = searchRecipientsUseCase("").firstOrNull { it.id == recipientId }
                _state.update { it.copy(recipient = recipient) }
            }
        }
    }

    fun loadRecipient(recipientId: String) {
        viewModelScope.launch {
            val recipient = searchRecipientsUseCase("").firstOrNull { it.id == recipientId }
            _state.update { it.copy(recipient = recipient) }
        }
    }

    fun onAmountInput(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }.take(10)
        _state.update { it.copy(amountInput = filtered, errorMessage = null) }
    }

    fun onNoteInput(value: String) {
        _state.update { it.copy(note = value.take(80)) }
    }

    fun submit(onContinueAuth: (recipientId: String, amount: String, note: String) -> Unit) {
        _state.update { it.copy(errorMessage = null) }
        val recipient = state.value.recipient
        val amountInput = state.value.amountInput
        val amount = amountInput.toDoubleOrNull()
        
        when {
            recipient == null -> {
                _state.update { it.copy(errorMessage = "Recipient not found. Please select a recipient.") }
            }
            amountInput.isBlank() -> {
                _state.update { it.copy(errorMessage = "Please enter an amount.") }
            }
            amount == null -> {
                _state.update { it.copy(errorMessage = "Invalid amount format.") }
            }
            amount <= 0.0 -> {
                _state.update { it.copy(errorMessage = "Amount must be greater than 0.") }
            }
            amount > 1000000.0 -> {
                _state.update { it.copy(errorMessage = "Amount exceeds maximum limit.") }
            }
            else -> {
                onContinueAuth(recipient.id, amountInput, state.value.note)
            }
        }
    }
}
