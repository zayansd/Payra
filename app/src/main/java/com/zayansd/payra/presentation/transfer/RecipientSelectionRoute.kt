package com.zayansd.payra.presentation.transfer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.zayansd.payra.domain.transfer.model.Recipient

@Composable
fun RecipientSelectionRoute(
    onRecipientSelected: (Recipient) -> Unit,
    viewModel: RecipientSelectionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    RecipientSelectionScreen(
        state = state,
        onQueryChanged = viewModel::onQueryChanged,
        onRecipientSelected = onRecipientSelected
    )
}
