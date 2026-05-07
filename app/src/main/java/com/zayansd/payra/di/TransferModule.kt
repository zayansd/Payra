package com.zayansd.payra.di

import com.zayansd.payra.data.transfer.TransferRepositoryImpl
import com.zayansd.payra.domain.transfer.repository.TransferRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TransferModule {
    @Binds
    @Singleton
    abstract fun bindTransferRepository(implementation: TransferRepositoryImpl): TransferRepository
}
