package com.example.tiendarecyclerview.data.repository

import com.example.tiendarecyclerview.data.config.BackendConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class BaseUrlInterceptor @Inject constructor(
    private val backendConfig: BackendConfig
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val baseUrl = backendConfig.getBaseUrl().toHttpUrlOrNull()
        if (baseUrl == null) {
            return chain.proceed(request)
        }

        val oldUrl = request.url

        val newUrl = oldUrl.newBuilder()
            .scheme(baseUrl.scheme)
            .host(baseUrl.host)
            .port(baseUrl.port)
            .build()

        val newRequest = request.newBuilder()
            .url(newUrl)
            .build()

        return chain.proceed(newRequest)
    }
}
