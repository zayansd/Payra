package com.zayansd.payra.data.home

import com.zayansd.payra.domain.home.model.DashboardData
import com.zayansd.payra.domain.home.model.Insight
import com.zayansd.payra.domain.home.model.TransactionSummary
import com.zayansd.payra.domain.home.model.WalletSummary
import com.zayansd.payra.domain.home.repository.HomeRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeRepositoryImpl @Inject constructor() : HomeRepository {
    private val dashboardFlow = MutableStateFlow(
        DashboardData(
            userName = "Julian",
            walletSummary = WalletSummary(
                availableBalance = 12450.00,
                monthlyGrowthPercent = 2.4
            ),
            insight = Insight(
                title = "SMART INSIGHTS",
                message = "You spent 15% less on dining this week. Great job!"
            ),
            recentTransactions = listOf(
                TransactionSummary("1", "Apple Store", "Oct 24, 2023", -999.00),
                TransactionSummary("2", "Blue Bottle Coffee", "Oct 23, 2023", -12.50),
                TransactionSummary("3", "Salary Deposit", "Oct 21, 2023", 4500.00)
            )
        )
    )

    override fun observeDashboard(): Flow<DashboardData> = dashboardFlow.asStateFlow()
}
