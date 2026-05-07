package com.zayansd.payra.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeRoute(
    onOpenSendMoney: () -> Unit,
    onOpenScanQr: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    HomeScreen(
        state = state,
        onOpenSendMoney = onOpenSendMoney,
        onOpenScanQr = onOpenScanQr,
        onOpenPayments = onOpenPayments,
        onOpenAnalytics = onOpenAnalytics,
        onOpenProfile = onOpenProfile
    )
}
