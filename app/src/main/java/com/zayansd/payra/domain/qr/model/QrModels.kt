package com.zayansd.payra.domain.qr.model

data class MyQrData(
    val userName: String,
    val payraId: String,
    val encodedPayload: String,
    val refreshInMinutes: Int
)

data class ScanResult(
    val recipientName: String,
    val payraId: String,
    val suggestedAmount: Double?
)
