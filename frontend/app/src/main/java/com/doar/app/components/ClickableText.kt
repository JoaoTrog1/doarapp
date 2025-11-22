package com.doar.app.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import com.doar.app.ui.theme.DoaappTheme

@Composable
fun ClickableText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge,
        textDecoration = TextDecoration.Underline
    )
}

@Preview(name = "Clickable Text Preview", showBackground = true)
@Composable
fun ClickableTextPreview() {
    DoaappTheme {
        ClickableText(
            text = "Clickable Text Preview",
            onClick = {}
        )
    }
}