package com.zayansd.payra.presentation.transfer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun TransferAmountRoute(
    recipientId: String,
    onContinueToAuth: (recipientId: String, amount: String, note: String) -> Unit,
    viewModel: TransferAmountViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(recipientId) {
        viewModel.loadRecipient(recipientId)
    }

    TransferAmountScreen(
        state = state,
        onAmountInput = viewModel::onAmountInput,
        onNoteInput = viewModel::onNoteInput,
        onSubmit = {
            viewModel.submit { rId, amount, note ->
                onContinueToAuth(rId, amount, note)
            }
        }
    )
}
