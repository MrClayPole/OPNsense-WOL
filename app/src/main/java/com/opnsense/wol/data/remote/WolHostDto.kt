package com.opnsense.wol.data.remote

import com.google.gson.annotations.SerializedName

data class WolSearchResponse(
    val rows: List<WolHostDto> = emptyList()
)

data class WolHostDto(
    val uuid: String = "",
    val device: String = "",
    val mac: String = "",
    val descr: String = "",
    @SerializedName("interface")
    val interfaceName: String = "",
    val enabled: String = "0"
)

data class WolSendResponse(
    val result: String = ""
)