package com.zayansd.payra.domain.model

data class SpendingInsight(
    val message: String = "",
    val healthScore: Int = 0,
    val totalSpending: Double = 0.0,
    val totalIncome: Double = 0.0,
    val savingsRate: Double = 0.0,
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val weeklyFlow: List<WeeklyData> = emptyList(),
    val monthLabel: String = "",
    val aiSummary: String = ""
)

data class CategorySpend(
    val category: TransactionCategory = TransactionCategory.OTHER,
    val label: String = "",
    val amount: Double = 0.0,
    val percentage: Float = 0f,
    val trend: Double = 0.0 // positive = increase, negative = decrease
)

data class WeeklyData(
    val weekLabel: String = "",
    val amount: Double = 0.0,
    val isCurrent: Boolean = false
)
