package com.example.repository

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryBinding {
    @Singleton
    @Binds
    fun provideProduct(impl: ProductRepositoryImpl) : ProductRepository
}