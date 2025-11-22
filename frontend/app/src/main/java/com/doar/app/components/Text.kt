package com.doar.app.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.doar.app.ui.theme.DoaappTheme

@Composable
fun BoldTitle(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimary,
        textAlign = textAlign
    )
}

@Composable
fun Subtitle(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.secondary
    )
}

@Composable
fun CustomText(text: String, color: Color) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = color
    )
}

@Composable
fun TextLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium
    )
}

@Preview(name = "Bold Title")
@Composable
fun BoldTitlePreview() {
    DoaappTheme {
        BoldTitle(
            text = "Bold Title",
            textAlign = TextAlign.Center
        )
    }
}

@Preview(name = "Subtitle")
@Composable
fun SubtitlePreview() {
    DoaappTheme {
        Subtitle(
            text = "Subtitle"
        )
    }
}

@Preview(name = "Custom Text")
@Composable
fun CustomTextPreview() {
    DoaappTheme {
        CustomText(
            text = "Custom Text",
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(name = "Text Label")
@Composable
fun TextLabelPreview() {
    DoaappTheme {
        TextLabel(
            text = "Text Label"
        )
    }
}