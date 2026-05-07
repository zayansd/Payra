package com.zayansd.payra.presentation.transfer

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.domain.security.usecase.EnsureDefaultPinUseCase
import com.zayansd.payra.domain.security.usecase.IsBiometricEnabledUseCase
import com.zayansd.payra.domain.security.usecase.VerifyPinUseCase
import com.zayansd.payra.domain.transfer.model.TransferDraft
import com.zayansd.payra.domain.transfer.model.TransferResult
import com.zayansd.payra.domain.transfer.usecase.SearchRecipientsUseCase
import com.zayansd.payra.domain.transfer.usecase.SendMoneyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransactionAuthUiState(
    val recipientId: String = "",
    val amount: String = "",
    val note: String = "",
    val pinInput: String = "",
    val biometricEnabled: Boolean = false,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val successResult: TransferResult? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class TransactionAuthViewModel @Inject constructor(
    private val ensureDefaultPinUseCase: EnsureDefaultPinUseCase,
    private val verifyPinUseCase: VerifyPinUseCase,
    private val isBiometricEnabledUseCase: IsBiometricEnabledUseCase,
    private val searchRecipientsUseCase: SearchRecipientsUseCase,
    private val sendMoneyUseCase: SendMoneyUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow(TransactionAuthUiState())
    val state: StateFlow<TransactionAuthUiState> = _state.asStateFlow()

    init {
        val recipientId = Uri.decode(savedStateHandle.get<String>("recipientId").orEmpty())
        val amount = Uri.decode(savedStateHandle.get<String>("amount").orEmpty())
        val note = Uri.decode(savedStateHandle.get<String>("note").orEmpty())
        _state.update { it.copy(recipientId = recipientId, amount = amount, note = note) }
        viewModelScope.launch {
            ensureDefaultPinUseCase()
            _state.update {
                it.copy(
                    biometricEnabled = isBiometricEnabledUseCase(),
                    isLoading = false
                )
            }
        }
    }

    fun onPinChange(value: String) {
        _state.update { it.copy(pinInput = value.filter(Char::isDigit).take(6), errorMessage = null) }
    }

    fun init(recipientId: String, amount: String, note: String) {
        _state.update { it.copy(recipientId = recipientId, amount = amount, note = note) }
    }

    fun authenticateWithPin() {
        viewModelScope.launch {
            val isValid = verifyPinUseCase(state.value.pinInput)
            if (!isValid) {
                _state.update { it.copy(errorMessage = "Invalid transaction PIN.") }
                return@launch
            }
            executeTransfer()
        }
    }

    fun authenticateWithBiometricSuccess() {
        viewModelScope.launch { executeTransfer() }
    }

    private suspend fun executeTransfer() {
        val amountValue = state.value.amount.toDoubleOrNull()
        val recipientId = state.value.recipientId
        
        when {
            amountValue == null || amountValue <= 0.0 -> {
                _state.update { it.copy(errorMessage = "Invalid amount. Please check and try again.") }
                return
            }
            amountValue > 1000000.0 -> {
                _state.update { it.copy(errorMessage = "Amount exceeds maximum transfer limit.") }
                return
            }
            recipientId.isBlank() -> {
                _state.update { it.copy(errorMessage = "Recipient information missing.") }
                return
            }
        }
        
        _state.update { it.copy(isSubmitting = true, errorMessage = null) }
        
        try {
            val recipient = searchRecipientsUseCase("").firstOrNull { it.id == recipientId }
            if (recipient == null) {
                _state.update { it.copy(isSubmitting = false, errorMessage = "Recipient not found. Please select again.") }
                return
            }
            
            sendMoneyUseCase(
                TransferDraft(recipient = recipient, amount = amountValue, note = state.value.note)
            ).onSuccess { result ->
                _state.update { it.copy(isSubmitting = false, successResult = result, errorMessage = null) }
            }.onFailure { error ->
                val errorMessage = when {
                    error.message?.contains("insufficient", ignoreCase = true) == true -> 
                        "Insufficient balance. Please check your account."
                    error.message?.contains("limit", ignoreCase = true) == true -> 
                        "Transfer limit exceeded. Please try a smaller amount."
                    error.message?.contains("network", ignoreCase = true) == true -> 
                        "Network error. Please check your connection and try again."
                    else -> error.message ?: "Transfer failed. Please try again."
                }
                _state.update { it.copy(isSubmitting = false, errorMessage = errorMessage) }
            }
        } catch (e: Exception) {
            _state.update { it.copy(isSubmitting = false, errorMessage = "Unexpected error occurred. Please try again.") }
        }
    }
}
