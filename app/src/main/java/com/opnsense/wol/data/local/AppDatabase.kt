package com.opnsense.wol.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FirewallEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun firewallDao(): FirewallDao
}