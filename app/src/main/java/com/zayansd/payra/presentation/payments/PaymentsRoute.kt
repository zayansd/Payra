package com.zayansd.payra.presentation.payments

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun PaymentsRoute(
    onOpenDetails: (String) -> Unit,
    viewModel: PaymentsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    PaymentsScreen(
        state = state,
        onSearchChanged = viewModel::onSearchChanged,
        onDirectionChanged = viewModel::onDirectionChanged,
        onOpenDetails = onOpenDetails
    )
}
