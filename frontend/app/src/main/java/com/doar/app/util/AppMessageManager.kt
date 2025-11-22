package com.doar.app.util

import com.doar.app.components.CustomMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


object AppMessageManager {
    private val _messageFlow = MutableStateFlow<CustomMessage?>(null)
    val messageFlow = _messageFlow.asStateFlow()

    fun showMessage(message: CustomMessage) {
        _messageFlow.update { message }
    }

    fun hideMessage() {
        _messageFlow.update { null }
    }
}