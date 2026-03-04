package com.example.tiendarecyclerview.data.repository

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        val path = original.url.encodedPath
        if (path.endsWith("/login") || path.endsWith("/register")) {
            return chain.proceed(original)
        }

        val token = sessionManager.getToken()
        if (token.isNullOrBlank()) {
            return chain.proceed(original)
        }

        val req = original.newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()

        return chain.proceed(req)
    }
}