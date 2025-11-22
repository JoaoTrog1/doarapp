package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.DatePickerField
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.components.PasswordInputWithLabel
import com.doar.app.viewmodel.CreateAccountEvent
import com.doar.app.viewmodel.CreateAccountScreenState
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.viewmodel.VerificationScreenState

@Composable
fun CreateAccountScreen(
    state: CreateAccountScreenState,
    onEvent: (CreateAccountEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            Header(
                title = stringResource(id = R.string.CREATE_ACCOUNT_TITLE),
                startIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.BACK),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onStartIconClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.primary),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(
                            topStart = Dimens.CornerRadiusExtraLarge,
                            Dimens.CornerRadiusExtraLarge
                        )
                    )
                    .padding(Dimens.PaddingMedium)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                InputWithLabel(
                    value = state.nameValue,
                    onChangeValue = { onEvent(CreateAccountEvent.NameChanged(it)) },
                    label = stringResource(id = R.string.NAME_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.nameError?.let { stringResource(id = it) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                    )
                )
                InputWithLabel(
                    value = state.usernameValue,
                    onChangeValue = { onEvent(CreateAccountEvent.UsernameChanged(it)) },
                    label = stringResource(id = R.string.USERNAME_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.usernameError?.let { stringResource(id = it) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                    )
                )
                InputWithLabel(
                    value = state.emailValue,
                    onChangeValue = { onEvent(CreateAccountEvent.EmailChanged(it)) },
                    label = stringResource(id = R.string.EMAIL_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.emailError?.let { stringResource(id = it) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                    )
                )
                PasswordInputWithLabel(
                    value = state.passwordValue,
                    onChangeValue = { onEvent(CreateAccountEvent.PasswordChanged(it)) },
                    label = stringResource(id = R.string.PASSWORD_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.passwordError?.let { stringResource(id = it) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                    )
                )
                PasswordInputWithLabel(
                    value = state.confirmPasswordValue,
                    onChangeValue = { onEvent(CreateAccountEvent.ConfirmPasswordChanged(it)) },
                    label = stringResource(id = R.string.CONFIRM_PASSWORD_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.confirmPasswordError?.let { stringResource(id = it) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onEvent(CreateAccountEvent.CreateAccountClicked)
                        }
                    )
                )
                DatePickerField(
                    value = state.birthDateValue,
                    onChangeValue = { onEvent(CreateAccountEvent.BirthDateChanged(it)) },
                    label = stringResource(id = R.string.BIRTHDATE_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.birthDateError?.let { stringResource(id = it) },
                )
                Spacer(modifier = Modifier.height(Dimens.SpacerHeightSmall))
                AppButton(
                    text = stringResource(id = R.string.CREATE_ACCOUNT_BUTTON_LABEL),
                    onClick = { onEvent(CreateAccountEvent.CreateAccountClicked) },
                    isLoading = state.isLoading
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateAccountScreenPreview() {
    DoaappTheme {
        CreateAccountScreen(
            state = CreateAccountScreenState(),
            onEvent = {},
            onNavigateBack = {}
        )
    }
}