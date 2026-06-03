package com.opnsense.wol.data.remote

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface OpnsenseApi {

    @GET("api/wol/wol/searchHost")
    suspend fun searchHost(): WolSearchResponse

    @POST("api/wol/wol/set")
    suspend fun wakeHost(@Query("uuid") uuid: String): WolWakeResponse
}