package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class DeviceInfo(
    val deviceId: String,
    val pushToken: String,
    val operatingSystem: String = "ANDROID",
)
