package com.zayansd.payra.di

import com.zayansd.payra.data.payments.PaymentsRepositoryImpl
import com.zayansd.payra.domain.payments.repository.PaymentsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PaymentsModule {
    @Binds
    @Singleton
    abstract fun bindPaymentsRepository(implementation: PaymentsRepositoryImpl): PaymentsRepository
}
