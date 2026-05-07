package com.zayansd.payra.presentation.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.domain.qr.usecase.GenerateQrUseCase
import com.zayansd.payra.domain.qr.usecase.ObserveMyQrUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MyQrViewModel @Inject constructor(
    observeMyQrUseCase: ObserveMyQrUseCase,
    private val generateQrUseCase: GenerateQrUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(MyQrUiState())
    val state: StateFlow<MyQrUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeMyQrUseCase().collect { qr ->
                _state.update { it.copy(isLoading = false, qrData = qr, errorMessage = null) }
                // Auto-generate bitmap when QR data loads
                generateQrBitmap(qr.encodedPayload)
            }
        }
    }

    fun generateQrBitmap(payload: String) {
        if (payload.isBlank()) {
            _state.update { it.copy(errorMessage = "Cannot generate QR code: No data provided.") }
            return
        }
        
        viewModelScope.launch {
            try {
                generateQrUseCase(payload)
                    .onSuccess { bitmap ->
                        _state.update { it.copy(qrBitmap = bitmap, errorMessage = null) }
                    }
                    .onFailure { error ->
                        val errorMessage = when {
                            error.message?.contains("too large", ignoreCase = true) == true -> 
                                "QR code data too large. Please try again."
                            error.message?.contains("invalid", ignoreCase = true) == true -> 
                                "Invalid QR code data format."
                            else -> "Failed to generate QR code: ${error.message ?: "Unknown error"}"
                        }
                        _state.update { it.copy(errorMessage = errorMessage) }
                    }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = "QR generation failed. Please try again.") }
            }
        }
    }
}
