package com.zayansd.payra.presentation.auth

data class AuthUiState(
    val showOnboarding: Boolean = true,
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val errorMessage: String? = null
)
