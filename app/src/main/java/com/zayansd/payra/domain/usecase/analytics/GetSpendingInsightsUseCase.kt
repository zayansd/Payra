package com.zayansd.payra.domain.usecase.analytics

import com.zayansd.payra.domain.model.SpendingInsight
import com.zayansd.payra.domain.repository.AnalyticsRepository
import com.zayansd.payra.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.util.Calendar
import javax.inject.Inject

class GetSpendingInsightsUseCase @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(month: Int = -1, year: Int = -1): Flow<SpendingInsight> {
        val userId = authRepository.getCurrentUserId() ?: return emptyFlow()
        val cal = Calendar.getInstance()
        val m = if (month == -1) cal.get(Calendar.MONTH) + 1 else month
        val y = if (year == -1) cal.get(Calendar.YEAR) else year
        return analyticsRepository.getSpendingInsights(userId, m, y)
    }
}
