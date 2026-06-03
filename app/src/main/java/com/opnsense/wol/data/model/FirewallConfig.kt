package com.opnsense.wol.data.model

data class FirewallConfig(
    val id: Long,
    val name: String,
    val url: String,
    val apiKey: String,
    val apiSecret: String,
    val allowUntrusted: Boolean
)