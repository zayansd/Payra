package com.zayansd.payra.domain.analytics.repository

import com.zayansd.payra.domain.analytics.model.AnalyticsData
import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    fun observeAnalytics(): Flow<AnalyticsData>
}
