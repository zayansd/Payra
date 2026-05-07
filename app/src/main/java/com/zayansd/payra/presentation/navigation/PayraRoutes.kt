package com.zayansd.payra.presentation.navigation

import android.net.Uri

object PayraRoutes {
    const val Onboarding = "onboarding"
    const val Home = "home"
    const val Payments = "payments"
    const val PaymentDetails = "payment_details/{txId}"
    const val SendRecipient = "send_recipient"
    const val SendAmount = "send_amount/{recipientId}"
    const val TransactionAuth = "tx_auth/{recipientId}/{amount}/{note}"
    const val SendSuccess = "send_success/{recipientName}/{amount}/{txId}"
    const val ScanQr = "scan_qr"
    const val MyQr = "my_qr"
    const val Profile = "profile"
    const val Analytics = "analytics"

    fun paymentDetails(txId: String): String = "payment_details/$txId"
    fun sendAmount(recipientId: String): String = "send_amount/$recipientId"
    fun txAuth(recipientId: String, amount: String, note: String): String =
        "tx_auth/$recipientId/${Uri.encode(amount)}/${Uri.encode(note)}"
    fun sendSuccess(recipientName: String, amount: String, txId: String): String =
        "send_success/${Uri.encode(recipientName)}/${Uri.encode(amount)}/${Uri.encode(txId)}"
}
