package com.zayansd.payra.presentation.payments

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun PaymentDetailsRoute(
    viewModel: PaymentDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    PaymentDetailsScreen(state = state)
}
