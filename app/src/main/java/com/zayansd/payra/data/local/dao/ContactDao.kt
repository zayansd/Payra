package com.zayansd.payra.data.local.dao

import androidx.room.*
import com.zayansd.payra.data.local.entity.ContactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    @Query("SELECT * FROM contacts WHERE ownerUserId = :userId ORDER BY name ASC")
    fun getContacts(userId: String): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE ownerUserId = :userId AND isRecent = 1 ORDER BY lastInteraction DESC LIMIT 10")
    fun getRecentContacts(userId: String): Flow<List<ContactEntity>>

    @Query("""
        SELECT * FROM contacts 
        WHERE ownerUserId = :userId 
        AND (name LIKE '%' || :query || '%' 
            OR username LIKE '%' || :query || '%'
            OR phone LIKE '%' || :query || '%')
        ORDER BY name ASC
    """)
    suspend fun searchContacts(userId: String, query: String): List<ContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Query("UPDATE contacts SET isRecent = 1, lastInteraction = :time WHERE id = :contactId")
    suspend fun markAsRecent(contactId: String, time: Long = System.currentTimeMillis())

    @Query("SELECT * FROM contacts WHERE payraId = :payraId LIMIT 1")
    suspend fun findByPayraId(payraId: String): ContactEntity?
}
