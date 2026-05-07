package com.zayansd.payra.presentation.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.domain.qr.usecase.ParseScannedCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ScanQrViewModel @Inject constructor(
    private val parseScannedCodeUseCase: ParseScannedCodeUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ScanQrUiState())
    val state: StateFlow<ScanQrUiState> = _state.asStateFlow()

    fun onRawCodeChanged(value: String) {
        _state.update { it.copy(rawCode = value, errorMessage = null) }
    }

    fun onScan() {
        val rawCode = state.value.rawCode.trim()
        if (rawCode.isBlank()) {
            _state.update { it.copy(errorMessage = "Please enter a QR code or scan one.") }
            return
        }
        
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                parseScannedCodeUseCase(rawCode)
                    .onSuccess { result ->
                        _state.update { it.copy(isLoading = false, scanResult = result, errorMessage = null) }
                    }
                    .onFailure { error ->
                        val errorMessage = when {
                            error.message?.contains("invalid", ignoreCase = true) == true -> 
                                "Invalid QR code format. Please try again."
                            error.message?.contains("expired", ignoreCase = true) == true -> 
                                "This QR code has expired."
                            error.message?.contains("unsupported", ignoreCase = true) == true -> 
                                "Unsupported QR code type."
                            else -> error.message ?: "Failed to parse QR code."
                        }
                        _state.update { it.copy(isLoading = false, errorMessage = errorMessage) }
                    }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, errorMessage = "Scan failed. Please try again.") }
            }
        }
    }
}
