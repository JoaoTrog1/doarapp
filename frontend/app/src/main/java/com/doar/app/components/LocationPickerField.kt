package com.doar.app.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doar.app.R


@Composable
fun LocationPickerField(
    address: String,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    supportingText: String? = null,
    radiusKm: Int? = null
) {
    val displayValue = when {
        isLoading -> stringResource(id = R.string.LOCATION_LOADING_PLACEHOLDER)
        address.isNotBlank() -> {
            if (radiusKm != null) "$address - $radiusKm km" else address
        }
        else -> stringResource(id = R.string.LOCATION_EMPTY_PLACEHOLDER)
    }

    ReadOnlyInputWithLabel(
        value = displayValue,
        label = label,
        onClick = if (isLoading) {{}} else onClick,
        enabled = !isLoading,
        modifier = modifier,
        errorMessage = errorMessage,
        leadingIcon = {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = stringResource(R.string.LOCATION_ICON_DESCRIPTION)
                )
            }
        },
        supportingText = supportingText
    )
}


@Preview(showBackground = true, widthDp = 320)
@Composable
fun LocationPickerFieldPreview() {
    MaterialTheme {
        LocationPickerField(
            address = "Example Street, 123, City",
            onClick = {},
            label = "Location",
        )
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun LocationPickerFieldLoadingPreview() {
    MaterialTheme {
        LocationPickerField(
            address = "",
            onClick = {},
            label = "Location",
            isLoading = true
        )
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun LocationPickerFieldErrorPreview() {
    MaterialTheme {
        LocationPickerField(
            address = "",
            onClick = {},
            label = "Location",
            errorMessage = "Failed to get location"
        )
    }
}