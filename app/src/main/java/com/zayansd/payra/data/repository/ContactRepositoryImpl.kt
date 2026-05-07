package com.zayansd.payra.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.zayansd.payra.data.local.dao.ContactDao
import com.zayansd.payra.data.local.entity.toEntity
import com.zayansd.payra.domain.model.Contact
import com.zayansd.payra.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val contactDao: ContactDao,
    private val firestore: FirebaseFirestore
) : ContactRepository {

    override fun getContacts(userId: String): Flow<List<Contact>> =
        contactDao.getContacts(userId).map { list -> list.map { it.toDomain() } }

    override fun getRecentContacts(userId: String): Flow<List<Contact>> =
        contactDao.getRecentContacts(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun searchContacts(query: String): List<Contact> {
        return try {
            val result = firestore.collection("users")
                .whereGreaterThanOrEqualTo("name", query)
                .whereLessThanOrEqualTo("name", query + "\uf8ff")
                .limit(20)
                .get().await()

            result.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                Contact(
                    id = doc.id,
                    name = data["name"] as? String ?: "",
                    email = data["email"] as? String ?: "",
                    photoUrl = data["photoUrl"] as? String ?: "",
                    payraId = data["payraId"] as? String ?: "",
                    username = "@${(data["name"] as? String ?: "").lowercase().replace(" ", "_")}"
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun addRecentContact(userId: String, contact: Contact) {
        contactDao.insertContact(contact.copy(isRecent = true).toEntity(userId))
        contactDao.markAsRecent(contact.id)
    }

    override suspend fun findUserByPayraId(payraId: String): Contact? {
        return try {
            val result = firestore.collection("users")
                .whereEqualTo("payraId", payraId)
                .limit(1)
                .get().await()

            result.documents.firstOrNull()?.let { doc ->
                val data = doc.data ?: return null
                Contact(
                    id = doc.id,
                    name = data["name"] as? String ?: "",
                    email = data["email"] as? String ?: "",
                    photoUrl = data["photoUrl"] as? String ?: "",
                    payraId = data["payraId"] as? String ?: ""
                )
            }
        } catch (e: Exception) {
            null
        }
    }
}
