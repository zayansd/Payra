package com.zayansd.payra.presentation.analytics

import com.zayansd.payra.domain.analytics.model.AnalyticsData

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val data: AnalyticsData? = null,
    val errorMessage: String? = null
)
