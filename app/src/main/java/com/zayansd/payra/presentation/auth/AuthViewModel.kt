package com.zayansd.payra.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.data.session.SessionManager
import com.zayansd.payra.domain.auth.repository.AuthRepository
import com.zayansd.payra.domain.auth.usecase.ObserveAuthStateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    observeAuthStateUseCase: ObserveAuthStateUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val isLoggedIn = sessionManager.isLoggedIn()
            if (isLoggedIn) {
                _state.update { it.copy(isAuthenticated = true, showOnboarding = false) }
            }
        }
        viewModelScope.launch {
            observeAuthStateUseCase().collect { user ->
                _state.update { it.copy(isAuthenticated = user != null, showOnboarding = user == null) }
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.signInWithGoogle(context)
                .onSuccess {
                    sessionManager.setLoggedIn(true)
                    _state.update { it.copy(isLoading = false, isAuthenticated = true, showOnboarding = false) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(isLoading = false, errorMessage = mapAuthError(error.message))
                    }
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            sessionManager.setLoggedIn(false)
            _state.update { AuthUiState(showOnboarding = true) }
        }
    }

    private fun mapAuthError(rawMessage: String?): String {
        val msg = rawMessage?.lowercase().orEmpty()
        return when {
            "network" in msg -> "Network issue. Check your connection."
            "canceled" in msg || "cancelled" in msg -> "Sign-in was cancelled."
            msg.isBlank() -> "Authentication failed. Please retry."
            else -> rawMessage ?: "Authentication failed. Please retry."
        }
    }
}
