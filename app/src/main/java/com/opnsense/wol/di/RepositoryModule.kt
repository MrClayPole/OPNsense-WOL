package com.opnsense.wol.di

import com.opnsense.wol.data.repository.FirewallRepository
import com.opnsense.wol.data.repository.WolRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideWolRepository(): WolRepository {
        return WolRepository()
    }
}

// FirewallRepository is auto-provided by its @Inject constructor
// and constructor-injected dependencies (FirewallDao).
// No explicit @Provides needed.