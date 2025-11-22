package com.doar.app.network

import com.doar.app.model.RefreshTokenRequest
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val authRepository: AuthRepository,
    private val apiService: Lazy<PublicApiService>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val refreshToken = authRepository.getRefreshToken() ?: run {
            authRepository.clearTokens()
            return null
        }

        synchronized(this) {
            val currentToken = authRepository.getAccessToken()

            if (response.request.header("Authorization")?.endsWith(currentToken ?: "") == false) {
                return newRequestWithToken(response.request, authRepository.getAccessToken())
            }

            val newTokens = runBlocking {
                try {
                    val apiResponse = apiService.get().refreshToken(RefreshTokenRequest(refreshToken))

                    if (apiResponse.success && apiResponse.data != null) {
                        apiResponse.data
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }

            return if (newTokens != null) {
                authRepository.saveTokens(newTokens.id, newTokens.name, newTokens.accessToken, newTokens.refreshToken)

                newRequestWithToken(response.request, newTokens.accessToken)
            } else {
                authRepository.clearTokens()
                null
            }
        }
    }

    private fun newRequestWithToken(request: Request, accessToken: String?): Request {
        return request.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()
    }
}