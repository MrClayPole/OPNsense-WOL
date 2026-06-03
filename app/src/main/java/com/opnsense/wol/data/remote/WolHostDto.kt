package com.opnsense.wol.data.remote

import com.google.gson.annotations.SerializedName

data class WolSearchResponse(
    val rows: List<WolHostDto> = emptyList(),
    val rowCount: Int = 0,
    val total: Int = 0
)

data class WolHostDto(
    val uuid: String = "",
    val mac: String = "",
    val descr: String = "",
    @SerializedName("interface")
    val interfaceName: String = ""
)

data class WolWakeResponse(
    val status: String = "",
    val error_msg: String? = null
)