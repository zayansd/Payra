package com.zayansd.payra.domain.transfer.repository

import com.zayansd.payra.domain.transfer.model.Recipient
import com.zayansd.payra.domain.transfer.model.TransferDraft
import com.zayansd.payra.domain.transfer.model.TransferResult
import kotlinx.coroutines.flow.Flow

interface TransferRepository {
    fun observeRecipients(): Flow<List<Recipient>>
    suspend fun searchRecipients(query: String): List<Recipient>
    suspend fun sendMoney(draft: TransferDraft): Result<TransferResult>
}
