package com.zayansd.payra.domain.auth.model

data class OtpSession(
    val verificationId: String,
    val phoneNumber: String
)
