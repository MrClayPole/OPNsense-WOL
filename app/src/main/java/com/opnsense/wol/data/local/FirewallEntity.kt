package com.opnsense.wol.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "firewalls")
data class FirewallEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val url: String,
    val apiKey: String,
    val apiSecret: String,
    val allowUntrusted: Boolean = false
)