package com.opnsense.wol.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface OpnsenseApi {

    @GET("api/wol/wol/searchHost")
    suspend fun searchHost(): WolSearchResponse

    @POST("api/wol/wol/set")
    suspend fun wakeHost(@Body request: Map<String, String>): WolWakeResponse
}