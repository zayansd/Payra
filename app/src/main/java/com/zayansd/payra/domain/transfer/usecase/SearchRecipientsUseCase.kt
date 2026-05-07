package com.zayansd.payra.domain.transfer.usecase

import com.zayansd.payra.domain.transfer.model.Recipient
import com.zayansd.payra.domain.transfer.repository.TransferRepository
import javax.inject.Inject

class SearchRecipientsUseCase @Inject constructor(
    private val repository: TransferRepository
) {
    suspend operator fun invoke(query: String): List<Recipient> = repository.searchRecipients(query)
}
