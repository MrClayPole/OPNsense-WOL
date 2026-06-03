package com.opnsense.wol.di

import android.content.Context
import androidx.room.Room
import com.opnsense.wol.data.local.AppDatabase
import com.opnsense.wol.data.local.FirewallDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "opnsense_wol.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideFirewallDao(database: AppDatabase): FirewallDao {
        return database.firewallDao()
    }
}