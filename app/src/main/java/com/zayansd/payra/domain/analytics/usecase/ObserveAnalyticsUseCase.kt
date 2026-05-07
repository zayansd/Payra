package com.zayansd.payra.domain.analytics.usecase

import com.zayansd.payra.domain.analytics.model.AnalyticsData
import com.zayansd.payra.domain.analytics.repository.AnalyticsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAnalyticsUseCase @Inject constructor(
    private val repository: AnalyticsRepository
) {
    operator fun invoke(): Flow<AnalyticsData> = repository.observeAnalytics()
}
