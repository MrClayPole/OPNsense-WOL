package com.opnsense.wol.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import java.util.Base64

/**
 * Authenticates with OPNsense API using HTTP Basic Auth.
 * Only adds Content-Type: application/json for requests that
 * have a body (POST/PUT/PATCH) — GET requests get just the
 * Authorization header.
 */
class AuthInterceptor(
    private val apiKey: String,
    private val apiSecret: String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val credentials = Base64.getEncoder().encodeToString(
            "$apiKey:$apiSecret".toByteArray()
        )
        val builder = chain.request().newBuilder()
            .addHeader("Authorization", "Basic $credentials")

        // Only add Content-Type for requests with a body
        val method = chain.request().method
        if (method in listOf("POST", "PUT", "PATCH")) {
            builder.addHeader("Content-Type", "application/json")
        }

        return chain.proceed(builder.build())
    }
}