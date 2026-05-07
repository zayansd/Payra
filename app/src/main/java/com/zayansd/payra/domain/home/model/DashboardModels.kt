package com.zayansd.payra.domain.home.model

data class WalletSummary(
    val availableBalance: Double,
    val monthlyGrowthPercent: Double
)

data class Insight(
    val title: String,
    val message: String
)

data class TransactionSummary(
    val id: String,
    val title: String,
    val dateLabel: String,
    val amount: Double
)

data class DashboardData(
    val userName: String,
    val walletSummary: WalletSummary,
    val insight: Insight,
    val recentTransactions: List<TransactionSummary>
)
