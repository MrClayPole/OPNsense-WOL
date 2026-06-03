package com.opnsense.wol.data.repository

import com.opnsense.wol.data.local.FirewallDao
import com.opnsense.wol.data.local.FirewallEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirewallRepository @Inject constructor(
    private val firewallDao: FirewallDao
) {

    fun getAllFlow(): Flow<List<FirewallEntity>> = firewallDao.getAllFlow()

    suspend fun getAll(): List<FirewallEntity> = firewallDao.getAll()

    suspend fun getById(id: Long): FirewallEntity? = firewallDao.getById(id)

    suspend fun insert(firewall: FirewallEntity): Long = firewallDao.insert(firewall)

    suspend fun update(firewall: FirewallEntity) = firewallDao.update(firewall)

    suspend fun delete(firewall: FirewallEntity) = firewallDao.delete(firewall)

    suspend fun deleteById(id: Long) = firewallDao.deleteById(id)
}