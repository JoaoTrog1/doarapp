package com.doar.app.util

sealed class Resource<T>(
    val data: T? = null,
    val message: String? = null,
    val errorCode: String? = null,
    val details: Map<String, String>? = null
) {
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(
        message: String,
        data: T? = null,
        errorCode: String? = null,
        details: Map<String, String>? = null
    ) : Resource<T>(data, message, errorCode, details)
    class Loading<T> : Resource<T>()
}