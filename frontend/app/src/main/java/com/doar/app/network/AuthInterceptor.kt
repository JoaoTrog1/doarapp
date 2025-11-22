package com.doar.app.network

import com.doar.app.network.AuthRepository
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val authRepository: AuthRepository
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val accessToken = authRepository.getAccessToken() ?: return chain.proceed(originalRequest)

        val requestBuilder = originalRequest.newBuilder()
            .header("Authorization", "Bearer $accessToken")

        return chain.proceed(requestBuilder.build())
    }
}