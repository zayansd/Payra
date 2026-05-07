package com.zayansd.payra.presentation.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.domain.transfer.usecase.ObserveRecipientsUseCase
import com.zayansd.payra.domain.transfer.usecase.SearchRecipientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RecipientSelectionViewModel @Inject constructor(
    observeRecipientsUseCase: ObserveRecipientsUseCase,
    private val searchRecipientsUseCase: SearchRecipientsUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(RecipientSelectionUiState())
    val state: StateFlow<RecipientSelectionUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeRecipientsUseCase().collect { recipients ->
                _state.update { it.copy(isLoading = false, recipients = recipients, errorMessage = null) }
            }
        }
    }

    fun onQueryChanged(query: String) {
        _state.update { it.copy(searchQuery = query, errorMessage = null) }
        viewModelScope.launch {
            try {
                val filtered = searchRecipientsUseCase(query)
                _state.update { it.copy(recipients = filtered, isLoading = false, errorMessage = null) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, errorMessage = "Search failed. Please try again.") }
            }
        }
    }
}
