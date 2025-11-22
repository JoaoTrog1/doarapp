package com.doar.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme

import com.doar.app.model.OfferCategory
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownField(
    label: String,
    options: List<T>,
    selectedValue: T?,
    onValueSelected: (T) -> Unit,
    displayItem: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null
) {
    var isExpanded by remember { mutableStateOf(false) }

    val displayedText = selectedValue?.let { displayItem(it) } ?: ""

    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = { isExpanded = !isExpanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = displayedText,
            onValueChange = {},
            readOnly = true,
            label = { TextLabel(label) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
            colors = appTextFieldColors(),
            isError = errorMessage != null,
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
            supportingText = { InputSupportingText(errorMessage, null) }
        )

        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(displayItem(option)) },
                    onClick = {
                        onValueSelected(option)
                        isExpanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}


@Preview(showBackground = true, widthDp = 320)
@Composable
private fun DropdownFieldCategoryPreview() {
    DoaappTheme {
        var selectedCategoryKey by remember { mutableStateOf("FURNITURE") }
        val allCategories = OfferCategory.entries

        val selectedCategoryObject = allCategories.find { it.apiKey == selectedCategoryKey }

        DropdownField(
            label = "Category",
            options = allCategories,
            selectedValue = selectedCategoryObject,
            onValueSelected = { category ->
                selectedCategoryKey = category.apiKey
            },
            displayItem = { category -> stringResource(id = category.titleResId) }
        )
    }
}