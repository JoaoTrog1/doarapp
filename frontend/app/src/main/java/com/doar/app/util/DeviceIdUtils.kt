package com.doar.app.util

import android.content.Context
import java.util.UUID
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceIdUtils @Inject constructor(@ApplicationContext context: Context)  {

    companion object {
        private const val PREFS_NAME = "device_id_prefs"
        private const val DEVICE_ID_KEY = "device_id"
    }

    private val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getOrGenerateDeviceId(): String {
        val existingId = sharedPreferences.getString(DEVICE_ID_KEY, null)

        return if (existingId.isNullOrBlank()){
            val newId = UUID.randomUUID().toString()
            sharedPreferences.edit { putString(DEVICE_ID_KEY, newId) }
            newId
        } else {
            existingId
        }
    }

    fun resetDeviceId() {
        sharedPreferences.edit { remove(DEVICE_ID_KEY) }
    }

}