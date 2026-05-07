package com.zayansd.payra.domain.qr.usecase

import com.zayansd.payra.domain.qr.model.ScanResult
import com.zayansd.payra.domain.qr.repository.QrRepository
import javax.inject.Inject

class ParseScannedCodeUseCase @Inject constructor(
    private val repository: QrRepository
) {
    suspend operator fun invoke(rawCode: String): Result<ScanResult> {
        return repository.parseScannedCode(rawCode)
    }
}
