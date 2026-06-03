package com.opnsense.wol.data.repository

import com.opnsense.wol.data.local.FirewallEntity
import com.opnsense.wol.data.model.FirewallWolHost
import com.opnsense.wol.data.remote.OpnsenseClientFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WolRepository @Inject constructor() {

    data class FirewallResult(
        val firewallId: Long,
        val firewallName: String,
        val hosts: List<FirewallWolHost>,
        val error: String? = null
    )

    suspend fun fetchHosts(firewall: FirewallEntity): FirewallResult {
        return try {
            val api = OpnsenseClientFactory.create(
                baseUrl = firewall.url,
                apiKey = firewall.apiKey,
                apiSecret = firewall.apiSecret,
                allowUntrusted = firewall.allowUntrusted
            )
            val response = api.searchHost()
            val hosts = response.rows.map { dto ->
                FirewallWolHost(
                    uuid = dto.uuid,
                    mac = dto.mac,
                    description = dto.descr,
                    interfaceName = dto.interfaceName,
                    firewallId = firewall.id,
                    firewallName = firewall.name
                )
            }
            FirewallResult(
                firewallId = firewall.id,
                firewallName = firewall.name,
                hosts = hosts
            )
        } catch (e: javax.net.ssl.SSLHandshakeException) {
            FirewallResult(
                firewallId = firewall.id,
                firewallName = firewall.name,
                hosts = emptyList(),
                error = "SSL error — enable untrusted certs if using self-signed"
            )
        } catch (e: java.net.ConnectException) {
            FirewallResult(
                firewallId = firewall.id,
                firewallName = firewall.name,
                hosts = emptyList(),
                error = "Cannot connect — check URL"
            )
        } catch (e: java.net.SocketTimeoutException) {
            FirewallResult(
                firewallId = firewall.id,
                firewallName = firewall.name,
                hosts = emptyList(),
                error = "Connection timed out"
            )
        } catch (e: retrofit2.HttpException) {
            val msg = when (e.code()) {
                401, 403 -> "Authentication failed"
                404 -> "WOL plugin not installed"
                else -> "HTTP ${e.code()}"
            }
            FirewallResult(
                firewallId = firewall.id,
                firewallName = firewall.name,
                hosts = emptyList(),
                error = msg
            )
        } catch (e: Exception) {
            FirewallResult(
                firewallId = firewall.id,
                firewallName = firewall.name,
                hosts = emptyList(),
                error = e.message ?: "Unknown error"
            )
        }
    }

    suspend fun wakeHost(firewall: FirewallEntity, hostUuid: String): Result<String> {
        return try {
            val api = OpnsenseClientFactory.create(
                baseUrl = firewall.url,
                apiKey = firewall.apiKey,
                apiSecret = firewall.apiSecret,
                allowUntrusted = firewall.allowUntrusted
            )
            val response = api.wakeHost(mapOf("uuid" to hostUuid))
            if (response.status == "error") {
                Result.failure(Exception(response.error_msg ?: "Unknown error"))
            } else {
                Result.success(response.status)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}