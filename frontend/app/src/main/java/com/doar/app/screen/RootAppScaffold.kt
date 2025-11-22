package com.doar.app.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.doar.app.components.CustomMessageCard
import com.doar.app.util.AppMessageManager

@Composable
fun RootAppScaffold(content: @Composable () -> Unit) {
    val message by AppMessageManager.messageFlow.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        content()

        CustomMessageCard(
            message = message,
            onDismiss = { AppMessageManager.hideMessage() },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )
    }
}