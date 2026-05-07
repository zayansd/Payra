package com.zayansd.payra.domain.model

data class Contact(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val phone: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val payraId: String = "",
    val isRecent: Boolean = false
)
