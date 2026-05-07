package com.zayansd.payra.presentation.profile

import com.zayansd.payra.domain.profile.model.ProfileData

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: ProfileData? = null,
    val isLoggingOut: Boolean = false,
    val isLoggedOut: Boolean = false,
    val errorMessage: String? = null
)
