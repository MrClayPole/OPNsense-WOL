package com.opnsense.wol.data.model

data class FirewallWolHost(
    val uuid: String,
    val mac: String,
    val description: String,
    val interfaceName: String,
    val firewallId: Long,
    val firewallName: String
) {
    val displayName: String
        get() = description.ifBlank { mac }
}