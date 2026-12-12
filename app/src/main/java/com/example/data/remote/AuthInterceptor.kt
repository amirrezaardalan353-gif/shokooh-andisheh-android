package com.example.data.remote

import com.example.data.local.SessionTokenStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStorage: SessionTokenStore,
    private val onUnauthorized: () -> Unit
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isAuthPost = original.method.equals("POST", ignoreCase = true) &&
            original.url.encodedPath.endsWith("/api/mobile-auth")

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        if (!isAuthPost) {
            val token = tokenStorage.getValidToken()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(requestBuilder.build())
        if (!isAuthPost && response.code == 401) {
            tokenStorage.clearSession()
            onUnauthorized()
        }
        return response
    }
}
