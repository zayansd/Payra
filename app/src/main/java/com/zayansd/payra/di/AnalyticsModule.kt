package com.zayansd.payra.di

import com.zayansd.payra.data.analytics.AnalyticsRepositoryImpl
import com.zayansd.payra.domain.analytics.repository.AnalyticsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {
    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(implementation: AnalyticsRepositoryImpl): AnalyticsRepository
}
