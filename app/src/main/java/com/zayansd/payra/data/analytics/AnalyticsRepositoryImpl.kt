package com.zayansd.payra.data.analytics

import com.zayansd.payra.domain.analytics.model.AnalyticsData
import com.zayansd.payra.domain.analytics.model.CategorySlice
import com.zayansd.payra.domain.analytics.model.WeeklyPoint
import com.zayansd.payra.domain.analytics.repository.AnalyticsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AnalyticsRepositoryImpl @Inject constructor() : AnalyticsRepository {
    private val state = MutableStateFlow(
        AnalyticsData(
            monthLabel = "May 2024",
            aiInsightTitle = "AI INSIGHT",
            aiInsightBody = "You saved 10% more this month compared to April.",
            healthScore = 84,
            weeklyFlow = listOf(
                WeeklyPoint("WK 18", 24f),
                WeeklyPoint("WK 19", 30f),
                WeeklyPoint("WK 20", 72f),
                WeeklyPoint("WK 21", 42f),
                WeeklyPoint("WK 22", 52f),
                WeeklyPoint("WK 23", 36f)
            ),
            distribution = listOf(
                CategorySlice("Essential Shopping", 1240.0, 0.70f),
                CategorySlice("Housing & Rent", 3500.0, 0.25f),
                CategorySlice("Entertainment", 120.0, 0.05f)
            )
        )
    )

    override fun observeAnalytics(): Flow<AnalyticsData> = state.asStateFlow()
}
