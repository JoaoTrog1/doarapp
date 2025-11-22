package com.doar.app.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.doar.app.ui.theme.Dimens
import com.doar.app.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    value: LocalDate,
    onChangeValue: (LocalDate) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    supportingText: String? = null,
) {
    var showDialog by remember { mutableStateOf(false) }
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    if (showDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = value.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            onChangeValue(selectedDate)
                        }
                        showDialog = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                }) { Text(stringResource(id = R.string.CANCEL)) }
            },
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                headlineContentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    headlineContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            )
        }
    }

    ReadOnlyInputWithLabel(
        value = value.format(formatter),
        label = label,
        onClick = { showDialog = true },
        modifier = modifier,
        errorMessage = errorMessage,
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.CalendarToday,
                contentDescription = "Selecionar data"
            )
        },
        supportingText = supportingText
    )
}


@Preview(showBackground = true, widthDp = 320)
@Composable
fun DatePickerFieldPreview() {
    MaterialTheme {
        var date by remember { mutableStateOf(LocalDate.now()) }
        DatePickerField(
            value = date,
            onChangeValue = { date = it },
            label = "Birth Date",
        )
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun DatePickerFieldErrorPreview() {
    MaterialTheme {
        var date by remember { mutableStateOf(LocalDate.now()) }
        DatePickerField(
            value = date,
            onChangeValue = { date = it },
            label = "Birth Date",
            errorMessage = "Error message"
        )
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun DatePickerFielSupportTextdPreview() {
    MaterialTheme {
        var date by remember { mutableStateOf(LocalDate.now()) }
        DatePickerField(
            value = date,
            onChangeValue = { date = it },
            label = "Birth Date",
            supportingText = "Support Text"
        )
    }
}