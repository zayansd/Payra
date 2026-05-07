package com.zayansd.payra.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.ArrowCircleUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zayansd.payra.R
import com.zayansd.payra.domain.home.model.TransactionSummary
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenSendMoney: () -> Unit,
    onOpenScanQr: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Scaffold(
        bottomBar = {
            PayraBottomNav(
                onOpenPayments = onOpenPayments,
                onOpenAnalytics = onOpenAnalytics,
                onOpenProfile = onOpenProfile
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            }
            state.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error)
                }
            }
            state.dashboard != null -> {
                val dashboard = state.dashboard
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.home_brand),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.Notifications, contentDescription = null)
                                Icon(Icons.Default.AccountCircle, contentDescription = null)
                            }
                        }
                    }
                    item {
                        Text(
                            text = stringResource(R.string.home_greeting, dashboard.userName),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        BalanceCard(
                            balance = dashboard.walletSummary.availableBalance,
                            growth = dashboard.walletSummary.monthlyGrowthPercent
                        )
                    }
                    item { QuickActionsRow(onOpenSendMoney = onOpenSendMoney, onOpenScanQr = onOpenScanQr) }
                    item {
                        InsightCard(
                            title = dashboard.insight.title,
                            message = dashboard.insight.message
                        )
                    }
                    item {
                        Text(
                            text = stringResource(R.string.home_recent_activity),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    items(dashboard.recentTransactions, key = { it.id }) { tx ->
                        TransactionRow(tx)
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Double, growth: Double) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF232C9E)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = stringResource(R.string.home_total_balance), color = Color(0xFFD6DBFF))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = money(balance),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.home_growth, growth),
                color = Color(0xFF93FFEA)
            )
        }
    }
}

@Composable
private fun QuickActionsRow(onOpenSendMoney: () -> Unit, onOpenScanQr: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        QuickActionItem(Icons.Default.ArrowCircleUp, stringResource(R.string.home_send), onOpenSendMoney)
        QuickActionItem(Icons.Default.ArrowCircleDown, stringResource(R.string.home_receive), onOpenSendMoney)
        QuickActionItem(Icons.Default.QrCodeScanner, stringResource(R.string.home_scan), onOpenScanQr)
        QuickActionItem(Icons.Default.Wallet, stringResource(R.string.home_top_up), onOpenSendMoney)
    }
}

@Composable
private fun QuickActionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .size(56.dp)
                .background(color = Color(0xFF73F0DA), shape = CircleShape)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF0B4A63))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun InsightCard(title: String, message: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, color = Color(0xFF17A38B), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = message)
        }
    }
}

@Composable
private fun TransactionRow(tx: TransactionSummary) {
    Card(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = tx.title, fontWeight = FontWeight.Medium)
                Text(text = tx.dateLabel, style = MaterialTheme.typography.bodySmall)
            }
            val positive = tx.amount >= 0
            Text(
                text = if (positive) "+${money(tx.amount)}" else "-${money(tx.amount.absoluteValue)}",
                color = if (positive) Color(0xFF0F8A73) else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PayraBottomNav(
    onOpenPayments: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenProfile: () -> Unit
) {
    BottomAppBar {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomItem(Icons.Default.Home, stringResource(R.string.nav_home), true) {}
            BottomItem(Icons.Default.Wallet, stringResource(R.string.nav_payments), false, onOpenPayments)
            BottomItem(Icons.Default.Analytics, stringResource(R.string.nav_analytics), false, onOpenAnalytics)
            BottomItem(Icons.Default.AccountCircle, stringResource(R.string.nav_profile), false, onOpenProfile)
        }
    }
}

@Composable
private fun BottomItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

private fun money(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount)
