package com.doar.app.util

import android.content.Context
import com.doar.app.R
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.ApiErrorResponse
import com.doar.app.model.ApiResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SafeApiCall @Inject constructor(
    private val errorMessageResolver: ErrorMessageResolver,
    private val json: Json,
    @ApplicationContext private val context: Context
) {
    suspend fun <T> execute(apiCall: suspend () -> T): Resource<T> {
        val genericMessage = context.getString(R.string.GENERIC_MESSAGE)
        val networkError = context.getString(R.string.NETWORK_ERROR)

        return try {
            val result = apiCall()
            Resource.Success(result)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()

            var errorCode: String? = null
            var finalMessage = genericMessage
            var details: Map<String, String>? = null

            if (!errorBody.isNullOrBlank()) {
                try {
                    val apiErrorResponse = json.decodeFromString<ApiErrorResponse>(errorBody)
                    errorCode = apiErrorResponse.error?.code
                    details = apiErrorResponse.error?.details

                    finalMessage = errorMessageResolver.resolve(
                        errorCode = errorCode,
                        fallbackMessage = apiErrorResponse.message!!
                    )
                } catch (jsonException: Exception) {
                    finalMessage = genericMessage
                }
            }
            println(finalMessage)
            AppMessageManager.showMessage(CustomMessage(finalMessage, MessageType.ERROR))
            Resource.Error(finalMessage, null, errorCode, details)
        } catch (e: IOException) {
            AppMessageManager.showMessage(CustomMessage(networkError, MessageType.ERROR))
            Resource.Error(networkError)
        } catch (e: Exception) {
            val finalMessage = e.message ?: genericMessage
            println(finalMessage)
            AppMessageManager.showMessage(CustomMessage(finalMessage, MessageType.ERROR))
            Resource.Error(finalMessage)
        }
    }
}