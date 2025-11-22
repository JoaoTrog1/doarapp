package com.doar.app.network

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class AuthRepository @Inject constructor(
    private val prefs: SharedPreferences
) {
    private val _isLoggedIn = MutableStateFlow(
        prefs.getString(KEY_ACCESS_TOKEN, null)?.isNotEmpty() == true
    )
    val isLoggedIn = _isLoggedIn.asStateFlow()

    fun saveTokens(id: String, name: String, accessToken: String, refreshToken: String) {
        prefs.edit {
            putString(KEY_ID, id)
                .putString(KEY_NAME, name)
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
        }
        _isLoggedIn.value = true
    }

    fun getName(): String? {
        return prefs.getString(KEY_NAME, null)
    }
    fun getId(): String? {
        return prefs.getString(KEY_ID, null)
    }

    fun getAccessToken(): String? {
        val token = prefs.getString(KEY_ACCESS_TOKEN, null)
        return token?.takeIf { it.isNotEmpty() }
    }

    fun getRefreshToken(): String? {
        val token = prefs.getString(KEY_REFRESH_TOKEN, null)
        return token?.takeIf { it.isNotEmpty() }
    }

    fun clearTokens() {
        prefs.edit {
            remove(KEY_ACCESS_TOKEN).remove(KEY_REFRESH_TOKEN).remove(KEY_ID).remove(KEY_NAME)
        }
        _isLoggedIn.value = false
    }

    companion object {
        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
    }
}