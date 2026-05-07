package com.zayansd.payra.data.local.dao

import androidx.room.*
import com.zayansd.payra.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTransactions(userId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTransactions(userId: String, limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: String): TransactionEntity?

    @Query("""
        SELECT * FROM transactions 
        WHERE userId = :userId 
        AND (title LIKE '%' || :query || '%' 
            OR recipientName LIKE '%' || :query || '%'
            OR senderName LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
            OR note LIKE '%' || :query || '%')
        ORDER BY timestamp DESC
    """)
    fun searchTransactions(userId: String, query: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userId = :userId AND isSynced = 0")
    suspend fun getPendingTransactions(userId: String): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("UPDATE transactions SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE userId = :userId AND type IN ('RECEIVE', 'TOP_UP') AND status = 'COMPLETED'
    """)
    suspend fun getTotalIncome(userId: String): Double

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE userId = :userId AND type IN ('SEND', 'QR_PAYMENT') AND status = 'COMPLETED'
    """)
    suspend fun getTotalSpending(userId: String): Double

    @Query("""
        SELECT * FROM transactions 
        WHERE userId = :userId 
        AND timestamp >= :startTime 
        AND timestamp <= :endTime
        ORDER BY timestamp DESC
    """)
    fun getTransactionsByDateRange(userId: String, startTime: Long, endTime: Long): Flow<List<TransactionEntity>>
}
