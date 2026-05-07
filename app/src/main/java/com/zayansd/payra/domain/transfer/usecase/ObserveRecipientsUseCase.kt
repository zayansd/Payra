package com.zayansd.payra.domain.transfer.usecase

import com.zayansd.payra.domain.transfer.model.Recipient
import com.zayansd.payra.domain.transfer.repository.TransferRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRecipientsUseCase @Inject constructor(
    private val repository: TransferRepository
) {
    operator fun invoke(): Flow<List<Recipient>> = repository.observeRecipients()
}
