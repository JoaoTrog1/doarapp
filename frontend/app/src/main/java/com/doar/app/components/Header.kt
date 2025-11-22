package com.doar.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.EditLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.doar.app.ui.theme.Dimens
import com.doar.app.R
import com.doar.app.ui.theme.DoaappTheme

@Composable
fun Header(
    title: String,
    modifier: Modifier = Modifier,
    startIcon: @Composable (() -> Unit)? = null,
    onStartIconClick: () -> Unit = {},
    endIcon: @Composable (() -> Unit)? = null,
    onEndIconClick: () -> Unit = {},
    bottomContent: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primary)
            .padding(Dimens.PaddingSmall, Dimens.PaddingExtraLarge)
            .fillMaxWidth()
    ) {
        Spacer(Modifier.height(Dimens.SpacerHeightLarge))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (startIcon != null) {
                    Box(modifier = Modifier.clickable(onClick = onStartIconClick).padding(Dimens.IconPadding)) {
                        startIcon()
                    }
                }
            }

            BoldTitle(
                text = title,
                modifier = Modifier.weight(3f),
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (endIcon != null) {
                    Box(modifier = Modifier.clickable(onClick = onEndIconClick).padding(Dimens.IconPadding)) {
                        endIcon()
                    }
                }
            }
        }
        if (bottomContent != null) {
            Spacer(Modifier.height(Dimens.SpacerHeightSmall))
            Box(modifier = Modifier.padding(horizontal = Dimens.PaddingExtraSmall)) {
                bottomContent()
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun HeaderFullPreview() {
    DoaappTheme {
        Header(
            title = "Title",
            onStartIconClick = { },
            startIcon = {
                Icon(
                    imageVector = Icons.Default.EditLocation,
                    contentDescription = "Loc",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            },
            onEndIconClick = { },
            endIcon = {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "User",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HeaderWithEndIconOnlyPreview() {
    DoaappTheme {
        Header(
            title = "Title",
            endIcon = {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "User",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HeaderTitleOnlyPreview() {
    DoaappTheme {
        Header(title = "Title")
    }
}