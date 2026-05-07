package com.zayansd.payra.domain.repository

import com.zayansd.payra.domain.model.Contact
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    fun getContacts(userId: String): Flow<List<Contact>>
    fun getRecentContacts(userId: String): Flow<List<Contact>>
    suspend fun searchContacts(query: String): List<Contact>
    suspend fun addRecentContact(userId: String, contact: Contact)
    suspend fun findUserByPayraId(payraId: String): Contact?
}
