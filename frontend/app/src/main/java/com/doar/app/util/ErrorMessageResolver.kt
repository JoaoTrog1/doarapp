package com.doar.app.util

import android.content.Context
import com.doar.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ErrorMessageResolver @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val errorCodeMap: Map<String, Int> = mapOf(
        "RESOURCE_NOT_FOUND" to  R.string.BAD_CREDENTIALS,
        "BAD_CREDENTIALS" to R.string.BAD_CREDENTIALS,
        "VALIDATION_ERROR" to R.string.VALIDATION_ERROR,
        "INSUFFICIENT_AUTHENTICATION" to R.string.INSUFFICIENT_AUTHENTICATION,
        "TOO_MANY_REQUESTS" to R.string.TOO_MANY_REQUESTS,
        "INVALID_CREDENTIALS" to R.string.INVALID_CREDENTIALS,
        "USERNAME_TAKEN" to R.string.USERNAME_TAKEN,
        "EMAIL_TAKEN" to R.string.EMAIL_TAKEN,
        "INVALID_CODE" to R.string.INVALID_CODE,
        "INVALID_STATE" to R.string.INVALID_STATE,
        "ACCOUNT_NOT_CONFIRMED" to R.string.ACCOUNT_NOT_CONFIRMED
        )

    fun resolve(errorCode: String?, fallbackMessage: String): String {
        val messageResId = errorCodeMap[errorCode]
        return if (messageResId != null) {
            context.getString(messageResId)
        } else {
            fallbackMessage
        }
    }
}