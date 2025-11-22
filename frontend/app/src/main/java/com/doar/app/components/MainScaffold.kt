package com.doar.app.components


import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable

@Composable
fun MainScaffold(
    title: String,
    startIcon: @Composable (() -> Unit)? = null,
    onStartIconClick: () -> Unit = {},
    endIcon: @Composable (() -> Unit)? = null,
    onEndIconClick: () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            Header(
                title = title,
                startIcon = startIcon,
                onStartIconClick = onStartIconClick,
                endIcon = endIcon,
                onEndIconClick = onEndIconClick
            )
        }
    ) { innerPadding ->
        content(innerPadding)
    }
}