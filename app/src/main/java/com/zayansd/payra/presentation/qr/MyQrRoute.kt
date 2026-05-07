package com.zayansd.payra.presentation.qr

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun MyQrRoute(
    viewModel: MyQrViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    MyQrScreen(state = state)
}
