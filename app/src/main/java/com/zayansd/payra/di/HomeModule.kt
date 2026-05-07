package com.zayansd.payra.di

import com.zayansd.payra.data.home.HomeRepositoryImpl
import com.zayansd.payra.domain.home.repository.HomeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HomeModule {
    @Binds
    @Singleton
    abstract fun bindHomeRepository(implementation: HomeRepositoryImpl): HomeRepository
}
