package com.doar.app.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.ClickableText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.MaterialTheme
import com.doar.app.R
import com.doar.app.ui.theme.Dimens

@Composable
fun ExpandableText(
    modifier: Modifier = Modifier,
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.secondary,
    collapsedMaxLines: Int = 3
) {
    var isExpanded by remember { mutableStateOf(false) }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val hasOverflow = textLayoutResult?.hasVisualOverflow ?: false

    val expandTag = "expand"
    val collapseTag = "collapse"

    val annotatedText = buildAnnotatedString {
        if (isExpanded) {
            append(text)
            append(" ")
            pushStringAnnotation(tag = collapseTag, annotation = "")
            withStyle(
                style = SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(stringResource(id = R.string.READ_LESS))
            }
            pop()
        } else {
            if (hasOverflow) {
                val lastCharIndex = textLayoutResult!!.getLineEnd(collapsedMaxLines - 1)
                val readMoreText = stringResource(id = R.string.READ_MORE)
                val suffix = "… $readMoreText"

                val adjustedEndIndex = (lastCharIndex - suffix.length).coerceAtLeast(0)

                val adjustedText = text.substring(0, adjustedEndIndex)

                append(adjustedText)
                pushStringAnnotation(tag = expandTag, annotation = "")
                withStyle(
                    style = SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(suffix)
                }
                pop()
            } else {
                append(text)
            }
        }
    }

    ClickableText(
        text = annotatedText,
        style = style.copy(color = color),
        maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
        modifier = modifier,
        onTextLayout = { result ->
            if (textLayoutResult == null) {
                textLayoutResult = result
            }
        },
        onClick = { offset ->
            annotatedText.getStringAnnotations(offset, offset)
                .firstOrNull()
                ?.let { annotation ->
                    if (annotation.tag == expandTag || annotation.tag == collapseTag) {
                        isExpanded = !isExpanded
                    }
                }
        }
    )
    Spacer(modifier = Modifier.width(Dimens.PaddingSmall))
}