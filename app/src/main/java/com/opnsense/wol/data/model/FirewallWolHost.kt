package com.opnsense.wol.data.model

data class FirewallWolHost(
    val uuid: String,
    val device: String,
    val mac: String,
    val description: String,
    val interfaceName: String,
    val enabled: Boolean,
    val firewallId: Long,
    val firewallName: String
)