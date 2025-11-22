package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.ClickableText
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.util.VerificationCodeMask
import com.doar.app.viewmodel.VerificationEvent
import com.doar.app.viewmodel.VerificationScreenState

@Composable
fun VerificationScreen(
    state: VerificationScreenState,
    onEvent: (VerificationEvent) -> Unit,
    onNavigateBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            Header(
                title = stringResource(id = R.string.VERIFY_ACCOUNT_TITLE),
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
                        shape = RoundedCornerShape(topStart = Dimens.CornerRadiusExtraLarge, topEnd = Dimens.CornerRadiusExtraLarge)
                    )
                    .padding(Dimens.PaddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(Dimens.SpacerHeightMedium))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.PaddingSmall)
                ) {
                    Text(
                        text = stringResource(id = R.string.VERIFICATION_CODE_PROMPT_TITLE),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(id = R.string.VERIFICATION_PROMPT_ASSOCIATED_ACCOUNT),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = state.login,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(id = R.string.VERIFICATION_PROMPT_CHECK_EMAIL),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    InputWithLabel(
                        value = state.codeValue,
                        onChangeValue = { onEvent(VerificationEvent.CodeChanged(it))},
                        label = stringResource(R.string.VERIFICATION_CODE_LABEL),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 0.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        visualTransformation = VerificationCodeMask(),
                        errorMessage = state.codeError?.let {
                            stringResource(state.codeError)
                        }
                    )

                    AppButton( 
                        text = stringResource(id = R.string.VERIFY_BUTTON_LABEL),
                        onClick = { onEvent(VerificationEvent.VerifyClicked) },
                        isLoading = state.isLoading
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacerHeightSmall))

                    ClickableText(
                        text = stringResource(id = R.string.RESEND_CODE_LABEL),
                        onClick = { onEvent(VerificationEvent.ResendCodeClicked) }
                    )
                    Spacer(modifier = Modifier.height(Dimens.PaddingMedium))
                }


            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerificationScreenPreview() {
    DoaappTheme {
        VerificationScreen(
            state = VerificationScreenState(login = "user@email.com"),
            onEvent = {},
            onNavigateBack = {}
        )
    }
}