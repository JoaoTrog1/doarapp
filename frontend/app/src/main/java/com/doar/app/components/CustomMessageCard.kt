package com.doar.app.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.CustomTheme
import com.doar.app.ui.theme.DoaappTheme
import kotlinx.coroutines.delay

sealed interface MessageType {
    val icon: ImageVector
    val containerColor: Color @Composable get
    val contentColor: Color @Composable get

    data object SUCCESS : MessageType {
        override val icon = Icons.Default.CheckCircle
        override val containerColor: Color @Composable get() = CustomTheme.colors.successContainer
        override val contentColor: Color @Composable get() = CustomTheme.colors.onSuccessContainer
    }

    data object ERROR : MessageType {
        override val icon = Icons.Default.Warning
        override val containerColor: Color @Composable get() = MaterialTheme.colorScheme.errorContainer
        override val contentColor: Color @Composable get() = MaterialTheme.colorScheme.onErrorContainer
    }

    data object INFO : MessageType {
        override val icon = Icons.Default.Info
        override val containerColor: Color @Composable get() = CustomTheme.colors.infoContainer
        override val contentColor: Color @Composable get() = CustomTheme.colors.onInfoContainer
    }

    data object NOTIFICATION : MessageType {
        override val icon = Icons.Default.Notifications
        override val containerColor: Color @Composable get() = CustomTheme.colors.notificationContainer
        override val contentColor: Color @Composable get() = CustomTheme.colors.onNotificationContainer
    }
}
data class CustomMessage(
    val text: String,
    val type: MessageType,
    val title: String? = null,
    val onClick: (() -> Unit)? = null
)
@Composable
fun CustomMessageCard(
    message: CustomMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    durationMillis: Long = 4000L
) {
    LaunchedEffect(message) {
        if (message != null) {
            delay(durationMillis)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.PaddingMedium, vertical = Dimens.PaddingSmall)
                    .then(
                    if (message.onClick != null) {
                        Modifier.clickable {
                            message.onClick.invoke()
                            onDismiss()
                        }
                    } else Modifier
                    ),
                shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.ElevationExtraSmall),
                colors = CardDefaults.cardColors(
                    containerColor = message.type.containerColor,
                    contentColor = message.type.contentColor
                )
            ) {
                Row(
                    modifier = Modifier.padding(Dimens.PaddingMedium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = message.type.icon,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(Dimens.SpacerHeightSmall))
                    Column(modifier = Modifier.weight(1f)) {
                        if (!message.title.isNullOrBlank()) {
                            Text(
                                text = message.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Error Message Preview")
@Composable
fun CustomMessageCardErrorPreview() {
    DoaappTheme {
        var message by remember {
            mutableStateOf<CustomMessage?>(
                CustomMessage("Error Message Preview.", MessageType.ERROR)
            )
        }
        CustomMessageCard(message = message, onDismiss = { message = null })
    }
}

@Preview(name = "Success Message Preview")
@Composable
fun CustomMessageCardSuccessPreview() {
    DoaappTheme {
        var message by remember {
            mutableStateOf<CustomMessage?>(
                CustomMessage("Success Message Preview!", MessageType.SUCCESS)
            )
        }
        CustomMessageCard(message = message, onDismiss = { message = null })
    }
}

@Preview(name = "Info Message Preview")
@Composable
fun CustomMessageCardInfoPreview() {
    DoaappTheme {
        var message by remember {
            mutableStateOf<CustomMessage?>(
                CustomMessage("Info Message Preview.", MessageType.INFO)
            )
        }
        CustomMessageCard(message = message, onDismiss = { message = null })
    }
}
