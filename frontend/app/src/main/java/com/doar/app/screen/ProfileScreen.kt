package com.doar.app.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.doar.app.components.AppButton
import com.doar.app.components.DatePickerField
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.ui.theme.Dimens
import com.doar.app.viewmodel.ProfileEvent
import com.doar.app.viewmodel.ProfileState
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

@Composable
fun ProfileScreen(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit
) {
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = false)

    if (state.showDeleteDialog) {
        DeleteAccountDialog(
            onDismiss = { onEvent(ProfileEvent.DismissDeleteDialog) },
            onConfirm = { onEvent(ProfileEvent.RequestDeletion) }
        )
    }

    if (state.showEmailDialog) {
        EditDialog(
            title = "Alterar E-mail",
            value = state.editEmail,
            onValueChange = { onEvent(ProfileEvent.EmailChanged(it)) },
            onDismiss = { onEvent(ProfileEvent.DismissEmailDialog) },
            onConfirm = { onEvent(ProfileEvent.SaveEmail) },
            label = "Novo E-mail",
            keyboardType = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = state.emailError != null,
            errorMessage = state.emailError
        )
    }

    if (state.showUsernameDialog) {
        EditDialog(
            title = "Alterar Nome de Usuário",
            value = state.editUsername,
            onValueChange = { onEvent(ProfileEvent.UsernameChanged(it)) },
            onDismiss = { onEvent(ProfileEvent.DismissUsernameDialog) },
            onConfirm = { onEvent(ProfileEvent.SaveUsername) },
            label = "Novo nome de usuário",
            keyboardType = KeyboardOptions(keyboardType = KeyboardType.Text),
            isError = state.usernameError != null,
            errorMessage = state.usernameError
        )
    }

    if (state.showConfirmEmailDialog) {
        ConfirmEmailDialog(
            code = state.confirmationCode,
            onCodeChange = { onEvent(ProfileEvent.ConfirmationCodeChanged(it)) },
            onDismiss = { onEvent(ProfileEvent.DismissConfirmEmailDialog) },
            onConfirm = { onEvent(ProfileEvent.ConfirmEmailChange) }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primary,
        topBar = {
            Header(
                title = "Meu Perfil",
                startIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onStartIconClick = { onEvent(ProfileEvent.BackClicked) },
                endIcon = { Spacer(Modifier) },
                onEndIconClick = {},
                bottomContent = { Spacer(Modifier.height(1.dp)) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                SwipeRefresh(
                    state = swipeRefreshState,
                    onRefresh = { onEvent(ProfileEvent.LoadProfile) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(
                                RoundedCornerShape(
                                    topStart = Dimens.CornerRadiusExtraLarge,
                                    topEnd = Dimens.CornerRadiusExtraLarge
                                )
                            )
                            .background(MaterialTheme.colorScheme.background)
                            .verticalScroll(rememberScrollState())
                            .padding(Dimens.PaddingLarge),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                    if (state.isLoading && state.user == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                    state.user?.let { user ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "Dados Pessoais",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )

                                InputWithLabel(
                                    value = state.editName,
                                    onChangeValue = { onEvent(ProfileEvent.NameChanged(it)) },
                                    label = "Nome Completo",
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                DatePickerField(
                                    value = try {
                                        LocalDate.parse(state.editBirthDate)
                                    } catch (_: DateTimeParseException) {
                                        LocalDate.now()
                                    },
                                    onChangeValue = { date ->
                                        onEvent(ProfileEvent.BirthDateChanged(date.format(DateTimeFormatter.ISO_LOCAL_DATE)))
                                    },
                                    label = "Data de Nascimento",
                                    modifier = Modifier.fillMaxWidth()
                                )

                                AppButton(
                                    text = "Salvar Dados Pessoais",
                                    onClick = { onEvent(ProfileEvent.SavePersonalData) },
                                    isLoading = state.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Dados da Conta",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )

                                AccountFieldWithEdit(
                                    label = "E-mail",
                                    value = user.email,
                                    onEditClick = { onEvent(ProfileEvent.OpenEmailDialog) }
                                )

                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    thickness = 1.dp
                                )

                                AccountFieldWithEdit(
                                    label = "Nome de Usuário",
                                    value = user.username,
                                    onEditClick = { onEvent(ProfileEvent.OpenUsernameDialog) }
                                )
                            }
                        }


                        if (user.requestedDeletionAt != null) {
                            DeletionPendingCard(
                                requestedDateString = user.requestedDeletionAt,
                                onCancelClick = { onEvent(ProfileEvent.CancelDeletion) },
                                isLoading = state.isLoading
                            )
                        } else {
                            OutlinedButton(
                                onClick = { onEvent(ProfileEvent.OpenDeleteDialog) },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Excluir minha conta")
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
            }
        }
    }
}

@Composable
fun AccountFieldWithEdit(
    label: String,
    value: String,
    onEditClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        FilledTonalIconButton(
            onClick = onEditClick,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Editar $label"
            )
        }
    }
}

@Composable
fun EditDialog(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    label: String,
    keyboardType: KeyboardOptions,
    isError: Boolean,
    errorMessage: String?
) {

    Dialog(onDismissRequest = onDismiss) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth(),
            
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(label) },
                    singleLine = true,
                    keyboardOptions = keyboardType,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    isError = isError,
                    supportingText = {
                        if (errorMessage != null) {
                            Text(errorMessage)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Medium)
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = !isError && value.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Salvar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmEmailDialog(
    code: String,
    onCodeChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Confirmar Alteração de E-mail",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Insira o código de 6 dígitos enviado para o novo e-mail.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        if (it.length <= 6) {
                            onCodeChange(it)
                        }
                    },
                    label = { Text("Código de Confirmação") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Medium)
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = code.length == 6,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Confirmar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DeletionPendingCard(
    requestedDateString: String,
    onCancelClick: () -> Unit,
    isLoading: Boolean
) {
    val (formattedDate, daysRemaining) = try {
        // Parse ISO datetime format with timezone (e.g., "2025-11-19T00:36:13.882796Z")
        val requestedDate = LocalDateTime.parse(
            requestedDateString.replace("Z", ""),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
        )
        val deletionDate = requestedDate.plusDays(7)
        val daysLeft = ChronoUnit.DAYS.between(LocalDateTime.now(), deletionDate)

        val dateStr = deletionDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        Pair(dateStr, daysLeft.coerceAtLeast(0))
    } catch (e: Exception) {
        println("Error parsing deletion date: ${e.message}")
        Pair("Data desconhecida", 0L)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Exclusão Agendada",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            println("Deletion date: $formattedDate, days remaining: $daysRemaining")
            Text(
                text = "Sua conta será excluída permanentemente em $formattedDate.\nRestam aproximadamente $daysRemaining dias.",
                style = MaterialTheme.typography.bodyMedium
            )

            Button(
                onClick = onCancelClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onError
                    )
                } else {
                    Text("Cancelar Exclusão (Manter Conta)")
                }
            }
        }
    }
}

@Composable
fun DeleteAccountDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Warning, contentDescription = null) },
        title = { Text(text = "Excluir Conta?") },
        text = {
            Text(
                "Essa ação não é imediata. Sua conta ficará em estado de 'exclusão agendada' por 7 dias.\n\n" +
                        "Se você não cancelar a exclusão dentro desse prazo, todos os seus dados serão perdidos permanentemente."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Solicitar Exclusão")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Voltar")
            }
        }
    )
}