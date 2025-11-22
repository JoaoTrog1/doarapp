package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.components.Subtitle
import com.doar.app.ui.theme.Dimens
import com.doar.app.viewmodel.ForgotPasswordState

@Composable
fun ForgotPasswordScreen(
    state: ForgotPasswordState,
    onIdentifierChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Header(
                title = "Recuperar Senha",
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
                Subtitle("Informe seu e-mail ou nome de usuário para receber o código de recuperação.")

                Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

                InputWithLabel(
                    value = state.identifier,
                    onChangeValue = onIdentifierChanged,
                    label = "E-mail ou Usuário",
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.error
                )

                Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

                AppButton(
                    text = "Enviar Código",
                    onClick = onSubmit,
                    isLoading = state.isLoading
                )
            }
        }
    }
}