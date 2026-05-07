package com.zayansd.payra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zayansd.payra.domain.model.Contact

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val ownerUserId: String,
    val name: String,
    val username: String,
    val phone: String,
    val email: String,
    val photoUrl: String,
    val payraId: String,
    val isRecent: Boolean,
    val lastInteraction: Long = 0L
) {
    fun toDomain() = Contact(
        id = id,
        name = name,
        username = username,
        phone = phone,
        email = email,
        photoUrl = photoUrl,
        payraId = payraId,
        isRecent = isRecent
    )
}

fun Contact.toEntity(ownerUserId: String) = ContactEntity(
    id = id,
    ownerUserId = ownerUserId,
    name = name,
    username = username,
    phone = phone,
    email = email,
    photoUrl = photoUrl,
    payraId = payraId,
    isRecent = isRecent,
    lastInteraction = System.currentTimeMillis()
)
