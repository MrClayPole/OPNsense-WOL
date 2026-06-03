package com.opnsense.wol.data.remote

import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Provides a relaxed SSL context that accepts all certificates.
 * Used only when the user explicitly enables "Allow untrusted certs"
 * for a specific firewall.
 */
object SslUtils {

    private val trustingTrustManager = object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>, authType: String) {}
        override fun checkServerTrusted(chain: Array<out X509Certificate>, authType: String) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    }

    fun createRelaxedSslContext(): SSLContext {
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, arrayOf<TrustManager>(trustingTrustManager), SecureRandom())
        return sslContext
    }

    fun createRelaxedTrustManager(): X509TrustManager = trustingTrustManager
}