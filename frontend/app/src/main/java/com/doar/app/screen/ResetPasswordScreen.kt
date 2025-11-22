package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.ClickableText
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.components.PasswordInputWithLabel
import com.doar.app.components.Subtitle
import com.doar.app.ui.theme.Dimens
import com.doar.app.util.VerificationCodeMask
import com.doar.app.viewmodel.ResetPasswordState

@Composable
fun ResetPasswordScreen(
    state: ResetPasswordState,
    onCodeChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onResend: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Header(
                title = "Redefinir Senha",
                startIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.BACK),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onStartIconClick = onBack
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
                Subtitle("Foi enviado um código para: ${state.identifier}")

                Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

                InputWithLabel(
                    value = state.code,
                    onChangeValue = onCodeChanged,
                    label = "Código de 6 dígitos",
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    visualTransformation = VerificationCodeMask()
                )

                PasswordInputWithLabel(
                    value = state.newPassword,
                    onChangeValue = onPasswordChanged,
                    label = "Nova Senha",
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.error
                )

                Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

                AppButton(
                    text = "Alterar Senha",
                    onClick = onSubmit,
                    isLoading = state.isLoading
                )

                Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

                ClickableText(
                    text = "Reenviar código",
                    onClick = onResend
                )
            }
        }
    }
}