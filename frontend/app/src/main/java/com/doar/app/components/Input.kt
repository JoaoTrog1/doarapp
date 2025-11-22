package com.doar.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doar.app.ui.theme.Dimens
import com.doar.app.R

@Composable
fun appTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    errorContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.05f),

    focusedIndicatorColor = MaterialTheme.colorScheme.secondary,
    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,

    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,

    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedPlaceholderColor = Color.Gray,
)

@Composable
fun InputSupportingText(errorMessage: String?, supportingText: String?) {
    if (errorMessage != null) {
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    } else if (supportingText != null) {
        Text(
            text = supportingText,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun InputWithLabel(
    value: String,
    onChangeValue: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChangeValue,
        label = { TextLabel(label) },
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
        colors = appTextFieldColors(),
        isError = errorMessage != null,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        supportingText = { InputSupportingText(errorMessage, supportingText) },
        visualTransformation = visualTransformation
    )
}

@Composable
fun PasswordInputWithLabel(
    value: String,
    onChangeValue: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onChangeValue,
        label = { TextLabel(label) },
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
        colors = appTextFieldColors(),
        singleLine = true,
        keyboardActions = keyboardActions,
        keyboardOptions = keyboardOptions.copy(keyboardType = KeyboardType.Password),
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            val image = if (passwordVisible)
                Icons.Filled.Visibility
            else
                Icons.Filled.VisibilityOff

            val description = if (passwordVisible) stringResource(id = R.string.HIDE_PASSWORD_DESCRIPTION) else stringResource(id = R.string.SHOW_PASSWORD_DESCRIPTION)

            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(imageVector = image, contentDescription = description)
            }
        },
        isError = errorMessage != null,
        supportingText = { InputSupportingText(errorMessage, supportingText) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectFieldWithLabel(
    value: String,
    onChangeValue: (String) -> Unit,
    options: List<String>,
    label: String,
    errorMessage: String? = null,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default

) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = Dimens.PaddingMedium)) {
        ExposedDropdownMenuBox(
            expanded = isExpanded,
            onExpandedChange = { isExpanded = !isExpanded },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onChangeValue,
                readOnly = true,
                label = { Text(label) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = appTextFieldColors(),
                isError = errorMessage != null,
                singleLine = true,
                supportingText = {
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else if (supportingText != null) {
                        Text(
                            text = supportingText,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            )

            ExposedDropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { isExpanded = false },
                modifier = Modifier
                    .background(Color.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onChangeValue(option)
                            isExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ReadOnlyInputWithLabel(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorMessage: String? = null,
    supportingText: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    Box(modifier = modifier.clickable(onClick = onClick, enabled = enabled)) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            label = { TextLabel(label) },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            readOnly = true,
            isError = errorMessage != null,
            shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
            leadingIcon = leadingIcon,
            supportingText = { InputSupportingText(errorMessage, supportingText) },
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledContainerColor = if (errorMessage != null) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.05f)
                } else {
                    Color.Transparent
                },
                disabledBorderColor = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                disabledLabelColor = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLeadingIconColor = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun InputWithLabelPreview() {
    MaterialTheme {
        Surface {
            var text by remember { mutableStateOf("email@email.com") }

            InputWithLabel(
                value = text,
                onChangeValue = { text = it },
                label = "E-mail",
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun InputWithLabelErrorPreview() {
    MaterialTheme {
        Surface {
            var text by remember { mutableStateOf("email@email.com") }

            InputWithLabel(
                value = text,
                onChangeValue = { text = it },
                label = "E-mail",
                errorMessage = "Error message"
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun PasswordInputWithLabelPreview() {
    MaterialTheme {
        Surface {
            var password by remember { mutableStateOf("12345") }

            PasswordInputWithLabel(
                value = password,
                onChangeValue = { password = it },
                label = "Password"
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun InputWithLabelSupportingTextPreview() {
    MaterialTheme {
        Surface {
            var text by remember { mutableStateOf("") }

            InputWithLabel(
                value = text,
                onChangeValue = { text = it },
                label = "Name",
                supportingText = "Support Text"
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun SelectFieldWithLabelPreview() {
    MaterialTheme {
        Surface {
            var text by remember { mutableStateOf("") }

            SelectFieldWithLabel(
                value = text,
                onChangeValue = { text = it },
                options = listOf(),
                label = "Categoria",
            )
        }
    }
}