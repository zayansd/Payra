package com.zayansd.payra.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zayansd.payra.data.local.dao.ContactDao
import com.zayansd.payra.data.local.dao.TransactionDao
import com.zayansd.payra.data.local.entity.ContactEntity
import com.zayansd.payra.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class, ContactEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PayraDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun contactDao(): ContactDao

    companion object {
        const val DATABASE_NAME = "payra_db"
    }
}
