package com.zayansd.payra.di

import android.content.Context
import androidx.room.Room
import com.zayansd.payra.data.local.PayraDatabase
import com.zayansd.payra.data.local.dao.ContactDao
import com.zayansd.payra.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePayraDatabase(@ApplicationContext context: Context): PayraDatabase =
        Room.databaseBuilder(
            context,
            PayraDatabase::class.java,
            PayraDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    @Singleton
    fun provideTransactionDao(db: PayraDatabase): TransactionDao = db.transactionDao()

    @Provides
    @Singleton
    fun provideContactDao(db: PayraDatabase): ContactDao = db.contactDao()
}
