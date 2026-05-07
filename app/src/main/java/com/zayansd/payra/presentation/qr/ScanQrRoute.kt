package com.zayansd.payra.presentation.qr

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ScanQrRoute(
    onOpenMyQr: () -> Unit,
    viewModel: ScanQrViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    ScanQrScreen(
        state = state,
        onRawCodeChanged = viewModel::onRawCodeChanged,
        onScan = viewModel::onScan,
        onOpenMyQr = onOpenMyQr
    )
}
