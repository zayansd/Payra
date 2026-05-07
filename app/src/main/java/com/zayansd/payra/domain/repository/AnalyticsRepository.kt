package com.zayansd.payra.domain.repository

import com.zayansd.payra.domain.model.SpendingInsight
import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    fun getSpendingInsights(userId: String, month: Int, year: Int): Flow<SpendingInsight>
    suspend fun generateAiInsight(userId: String): String
}
