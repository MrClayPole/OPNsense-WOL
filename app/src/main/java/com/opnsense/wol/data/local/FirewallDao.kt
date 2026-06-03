package com.opnsense.wol.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FirewallDao {

    @Query("SELECT * FROM firewalls ORDER BY name ASC")
    fun getAllFlow(): Flow<List<FirewallEntity>>

    @Query("SELECT * FROM firewalls ORDER BY name ASC")
    suspend fun getAll(): List<FirewallEntity>

    @Query("SELECT * FROM firewalls WHERE id = :id")
    suspend fun getById(id: Long): FirewallEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(firewall: FirewallEntity): Long

    @Update
    suspend fun update(firewall: FirewallEntity)

    @Delete
    suspend fun delete(firewall: FirewallEntity)

    @Query("DELETE FROM firewalls WHERE id = :id")
    suspend fun deleteById(id: Long)
}