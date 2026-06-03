package com.opnsense.wol.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val apiKey: String,
    private val apiSecret: String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("X-API-Key", apiKey)
            .addHeader("X-API-Secret", apiSecret)
            .addHeader("Content-Type", "application/json")
            .build()
        return chain.proceed(request)
    }
}