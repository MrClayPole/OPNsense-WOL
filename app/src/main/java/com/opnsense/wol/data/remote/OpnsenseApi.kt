package com.opnsense.wol.data.remote

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface OpnsenseApi {

    @GET("api/wol/wol/searchWol")
    suspend fun searchWol(): WolSearchResponse

    @POST("api/wol/wol/sendWol/{uuid}")
    suspend fun sendWol(@Path("uuid") uuid: String): WolSendResponse
}