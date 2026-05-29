package com.faseed.linkguard.data.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Singleton providing configured OkHttp client instances.
 *
 * Two clients are exposed:
 * - [client]: Does NOT follow redirects (for manual redirect tracking).
 * - [redirectFollowingClient]: Follows redirects automatically (for final content fetch).
 */
object NetworkClient {

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    val redirectFollowingClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
