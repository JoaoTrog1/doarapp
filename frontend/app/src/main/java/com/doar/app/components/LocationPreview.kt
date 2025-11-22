package com.doar.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doar.app.R
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme

@Composable
fun LocationPreview(
    modifier: Modifier = Modifier,
    address: String?,
    isLoading: Boolean
) {
    val textToShow = if (isLoading) {
        stringResource(id = R.string.LOCATION_LOADING_PLACEHOLDER)
    } else {
        address ?: ""
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f))
            .padding(horizontal = Dimens.PaddingMedium, vertical = Dimens.PaddingSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Absolute.Left
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = stringResource(id = R.string.LOCATION_ICON_DESCRIPTION),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = textToShow,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(start = Dimens.PaddingSmall)
        )
    }
}


@Preview
@Composable
private fun LocationPreviewLoadingPreview() {
    DoaappTheme {
        Row(Modifier.background(MaterialTheme.colorScheme.primary).padding(16.dp)) {
            LocationPreview(address = null, isLoading = true)
        }
    }
}

@Preview
@Composable
private fun LocationPreviewLoadedPreview() {
    DoaappTheme {
        Row(Modifier.background(MaterialTheme.colorScheme.primary).padding(16.dp)) {
            LocationPreview(address = "Example", isLoading = false)
        }
    }
}