package com.zayansd.payra.domain.analytics.model

data class WeeklyPoint(
    val label: String,
    val value: Float
)

data class CategorySlice(
    val category: String,
    val amount: Double,
    val share: Float
)

data class AnalyticsData(
    val monthLabel: String,
    val aiInsightTitle: String,
    val aiInsightBody: String,
    val healthScore: Int,
    val weeklyFlow: List<WeeklyPoint>,
    val distribution: List<CategorySlice>
)
