package com.opnsense.wol.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Creates OkHttpClient and Retrofit instances per firewall,
 * applying relaxed SSL when the user allows untrusted certificates.
 */
object OpnsenseClientFactory {

    fun create(
        baseUrl: String,
        apiKey: String,
        apiSecret: String,
        allowUntrusted: Boolean
    ): OpnsenseApi {
        val authInterceptor = AuthInterceptor(apiKey, apiSecret)
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val httpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .apply {
                if (allowUntrusted) {
                    val sslContext = SslUtils.createRelaxedSslContext()
                    val trustManager = SslUtils.createRelaxedTrustManager()
                    sslSocketFactory(sslContext.socketFactory, trustManager)
                    hostnameVerifier { _, _ -> true }
                }
            }
            .build()

        val normalizedUrl = normalizeUrl(baseUrl)

        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpnsenseApi::class.java)
    }

    private fun normalizeUrl(url: String): String {
        var normalized = url.trim()
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            normalized = "https://$normalized"
        }
        if (!normalized.endsWith("/")) {
            normalized = "$normalized/"
        }
        return normalized
    }
}