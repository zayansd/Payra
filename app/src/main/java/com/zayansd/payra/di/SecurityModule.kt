package com.zayansd.payra.di

import com.zayansd.payra.data.security.SecurityRepositoryImpl
import com.zayansd.payra.domain.security.repository.SecurityRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {
    @Binds
    @Singleton
    abstract fun bindSecurityRepository(implementation: SecurityRepositoryImpl): SecurityRepository
}
