package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doar.app.R
import com.doar.app.components.CustomText
import com.doar.app.components.Header
import com.doar.app.model.ChatMessage
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.viewmodel.OfferChatEvent
import com.doar.app.viewmodel.OfferChatState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfferChatScreen(
    state: OfferChatState,
    onEvent: (OfferChatEvent) -> Unit,
    onNavigateBack: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty() && !state.isLoadingPage) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    val isAtTop = remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.layoutInfo.visibleItemsInfo.isNotEmpty()
        }
    }

    LaunchedEffect(isAtTop.value) {
        if (isAtTop.value && !state.isLoadingPage && !state.endOfPagination) {
            onEvent(OfferChatEvent.LoadMoreMessages)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primary,
        topBar = {
            Header(
                title = state.offerName,
                startIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                },
                onStartIconClick = onNavigateBack
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .clip(
                    RoundedCornerShape(
                        topStart = Dimens.CornerRadiusExtraLarge,
                        topEnd = Dimens.CornerRadiusExtraLarge
                    )
                )
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                state.isLoadingHistory -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.connectionError != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CustomText(
                            "Erro: ${state.connectionError}",
                            MaterialTheme.colorScheme.error
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(MaterialTheme.colorScheme.surface),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        ),
                        reverseLayout = false
                    ) {
                        if (state.isLoadingPage) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        items(state.messages) { message ->
                            val rawType = message.type
                                ?: if (!message.content.isNullOrBlank()) "CHAT" else "UNKNOWN"
                            val isSystemMessage = rawType == "JOIN" || rawType == "LEAVE"
                            val isValidChatMessage =
                                !message.content.isNullOrBlank() && rawType == "CHAT"

                            if (isSystemMessage || isValidChatMessage) {
                                MessageBubble(
                                    message = message.copy(type = rawType),
                                    isOwnMessage = (message.senderId ?: "") == state.userId
                                )
                            }
                        }
                    }
                }
            }

            ChatInput(
                messageInput = messageInput,
                onMessageChange = { messageInput = it },
                onSendClick = {
                    if (messageInput.isNotBlank()) {
                        onEvent(OfferChatEvent.SendMessage(messageInput))
                        messageInput = ""
                    }
                },
                isEnabled = !state.isLoadingHistory && !state.isSocketConnecting && state.connectionError == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)

                    .imePadding()
            )
        }
    }
}


@Composable
fun MessageBubble(
    message: ChatMessage,
    isOwnMessage: Boolean
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = if (isOwnMessage) Arrangement.End else Arrangement.Start
    ) {
        if (message.type == "JOIN" || message.type == "LEAVE") {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${message.senderName ?: "Usuário"} ${if (message.type == "JOIN") "entrou" else "saiu"}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        } else if (message.type == "CHAT") {
            val content = message.content ?: return@Row

            val color =
                if (isOwnMessage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            val textColor =
                if (isOwnMessage) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
            val bubbleShape = if (isOwnMessage) {
                RoundedCornerShape(
                    topStart = 12.dp,
                    topEnd = 12.dp,
                    bottomStart = 12.dp,
                    bottomEnd = 4.dp
                )
            } else {
                RoundedCornerShape(
                    topStart = 12.dp,
                    topEnd = 12.dp,
                    bottomStart = 4.dp,
                    bottomEnd = 12.dp
                )
            }

            Card(
                shape = bubbleShape,
                colors = CardDefaults.cardColors(containerColor = color),
                elevation = CardDefaults.cardElevation(0.dp),
                modifier = Modifier.widthIn(max = screenWidth * 0.85f)

            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    if (!isOwnMessage && message.senderName != null) {
                        Text(
                            text = message.senderName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Text(
                        text = content,
                        color = textColor,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (message.timestamp != null) {
                        Text(
                            text = timeFormatter.format(Date(message.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor.copy(alpha = 0.7f),
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatInput(
    messageInput: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit,
    isEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = messageInput,
            onValueChange = onMessageChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Digite sua mensagem...") },
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            enabled = isEnabled,
            maxLines = 5
        )

        Spacer(modifier = Modifier.width(8.dp))

        FilledIconButton(
            onClick = onSendClick,
            enabled = isEnabled && messageInput.isNotBlank()
        ) {
            Icon(Icons.Filled.Send, contentDescription = "Enviar")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OfferChatScreenPreview() {
    DoaappTheme {
        OfferChatScreen(
            state = OfferChatState(
                offerId = "123",
                userId = "user1",
                messages = listOf(
                )
            ),
            onEvent = {},
            onNavigateBack = {}
        )
    }
}