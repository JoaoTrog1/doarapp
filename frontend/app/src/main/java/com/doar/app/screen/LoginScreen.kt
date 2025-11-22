package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.ClickableText
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.components.PasswordInputWithLabel
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.viewmodel.LoginEvent
import com.doar.app.viewmodel.LoginScreenState

@Composable
fun LoginScreen(
    state: LoginScreenState,
    onEvent: (LoginEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            Header(
                title = stringResource(id = R.string.LOGIN_TITLE),
                endIcon = {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(id = R.string.CLOSE),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onEndIconClick = onNavigateBack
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
                        shape = RoundedCornerShape(topStart = Dimens.CornerRadiusExtraLarge, Dimens.CornerRadiusExtraLarge)
                    )
                    .padding(Dimens.PaddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                InputWithLabel(
                    value = state.loginValue,
                    onChangeValue = { onEvent(LoginEvent.LoginChanged(it)) },
                    label = stringResource(id = R.string.LOGIN_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.loginError?.let { stringResource(id = R.string.ERROR_FIELD_REQUIRED) },
                    supportingText = stringResource(id = R.string.LOGIN_SUPPORTING_TEXT),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                    )
                )
                PasswordInputWithLabel(
                    value = state.passwordValue,
                    onChangeValue = { onEvent(LoginEvent.PasswordChanged(it)) },
                    label = stringResource(id = R.string.PASSWORD_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.passwordError?.let { stringResource(id = R.string.ERROR_FIELD_REQUIRED) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    ClickableText(
                        text = stringResource(id = R.string.FORGOT_PASSWORD_LABEL),
                        onClick = onForgotPasswordClick,
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.SpacerHeightSmall))
                AppButton(
                    text = stringResource(id = R.string.LOGIN_BUTTON_LABEL),
                    onClick = { onEvent(LoginEvent.LoginClicked) },
                    isLoading = state.isLoading
                )
                Spacer(modifier = Modifier.height(Dimens.SpacerHeightSmall))
                ClickableText(
                    text = stringResource(id = R.string.CREATE_ACCOUNT_LABEL),
                    onClick = onCreateAccountClick
                )
            }
        }
    }
}

@Preview(name = "Default Login Screen", showBackground = true)
@Composable
fun LoginScreenDefaultPreview() {
    DoaappTheme {
        LoginScreen(
            state = LoginScreenState(loginValue = "login", passwordValue = "password"),
            onEvent = {},
            onNavigateBack = {},
            onCreateAccountClick = {},
            onForgotPasswordClick = {}
        )
    }
}
