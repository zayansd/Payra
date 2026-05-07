package com.zayansd.payra.di

import com.zayansd.payra.data.qr.QrRepositoryImpl
import com.zayansd.payra.domain.qr.repository.QrRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class QrModule {
    @Binds
    @Singleton
    abstract fun bindQrRepository(implementation: QrRepositoryImpl): QrRepository
}
