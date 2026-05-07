package com.zayansd.payra.presentation.home

import com.zayansd.payra.domain.home.model.DashboardData

data class HomeUiState(
    val isLoading: Boolean = true,
    val dashboard: DashboardData? = null,
    val errorMessage: String? = null
)
