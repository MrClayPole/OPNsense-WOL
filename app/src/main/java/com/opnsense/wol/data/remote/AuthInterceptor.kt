package com.opnsense.wol.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import java.util.Base64

/**
 * Authenticates with OPNsense API using HTTP Basic Auth.
 * OPNsense supports both X-API-Key/X-API-Secret headers and
 * standard Basic Auth. Basic Auth is used here because some
 * reverse proxy setups (HAProxy) may strip custom headers.
 */
class AuthInterceptor(
    private val apiKey: String,
    private val apiSecret: String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val credentials = Base64.getEncoder().encodeToString(
            "$apiKey:$apiSecret".toByteArray()
        )
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Basic $credentials")
            .addHeader("Content-Type", "application/json")
            .build()
        return chain.proceed(request)
    }
}