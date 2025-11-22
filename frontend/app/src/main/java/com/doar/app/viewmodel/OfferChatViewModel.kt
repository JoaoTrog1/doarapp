package com.doar.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.model.ChatMessage
import com.doar.app.model.MessageDTO
import com.doar.app.model.SendChatMessage
import com.doar.app.network.AuthRepository
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.network.WebSocketService
import com.doar.app.route.OFFER_ID_KEY
import com.doar.app.route.OFFER_NAME_KEY
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import javax.inject.Inject

data class OfferChatState(
    val offerId: String = "",
    val offerName: String = "",
    val userId: String = "",
    val userName: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val isSocketConnecting: Boolean = true,
    val connectionError: String? = null,
    val isLoadingHistory: Boolean = true,
    val isLoadingPage: Boolean = false,
    val currentPage: Int = 0,
    val endOfPagination: Boolean = false
)

sealed interface OfferChatEvent {
    data class SendMessage(val content: String) : OfferChatEvent
    object LoadMoreMessages : OfferChatEvent
    object DisconnectChat : OfferChatEvent
}


@HiltViewModel
class OfferChatViewModel @Inject constructor(
    private val webSocketService: WebSocketService,
    private val authRepository: AuthRepository,
    private val apiService: AuthenticatedApiService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfferChatState())
    val uiState = _uiState.asStateFlow()

    private val offerId: String = savedStateHandle.get<String>(OFFER_ID_KEY)
        ?: throw IllegalArgumentException("Offer ID é obrigatório para o chat.")
    private val offerName: String = savedStateHandle.get<String>(OFFER_NAME_KEY)
        ?: "Chat"

    init {
        viewModelScope.launch {
            val userId = authRepository.getId()
            val userName = authRepository.getName() ?: ""

            if (userId.isNullOrBlank()) {
                _uiState.update { it.copy(connectionError = "Usuário não logado.", isLoadingHistory = false) }
                return@launch
            }

            _uiState.update {
                it.copy(
                    offerId = offerId,
                    offerName = offerName,
                    userId = userId,
                    userName = userName
                )
            }

            loadInitialMessages()
            connectAndJoinChat(offerId, userId, userName)
            collectWebSocketMessages()
        }
    }

    private fun loadInitialMessages() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true) }
            try {
                val response = apiService.getMessages(offerId, page = 0, size = 20)
                val historyMessages = response.content.map { it.toChatMessage() }

                val pageInfo = response.page
                val isLastPage = pageInfo.totalPages <= 1 || (pageInfo.number + 1 >= pageInfo.totalPages)

                _uiState.update {
                    it.copy(
                        isLoadingHistory = false,
                        messages = historyMessages.reversed(),
                        currentPage = pageInfo.number,
                        endOfPagination = isLastPage
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingHistory = false,
                        connectionError = "Falha ao carregar histórico: ${e.message}"
                    )
                }
            }
        }
    }

    private fun loadMoreMessages() {
        val state = _uiState.value
        if (state.isLoadingPage || state.endOfPagination) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPage = true) }
            val nextPage = state.currentPage + 1

            try {
                val response = apiService.getMessages(offerId, page = nextPage, size = 20)
                val historyMessages = response.content.map { it.toChatMessage() }

                val pageInfo = response.page
                val isLastPage = (pageInfo.number + 1 >= pageInfo.totalPages)

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoadingPage = false,
                        messages = historyMessages.reversed() + currentState.messages,
                        currentPage = pageInfo.number,
                        endOfPagination = isLastPage
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingPage = false) }
            }
        }
    }


    private fun collectWebSocketMessages() {
        viewModelScope.launch {
            webSocketService.chatMessages.collect { message ->
                _uiState.update { state ->
                    state.copy(messages = state.messages + message)
                }
            }
        }
    }

    private fun connectAndJoinChat(roomId: String, userId: String, userName: String) {
        _uiState.update { it.copy(isSocketConnecting = true) }
        try {
            webSocketService.joinChat(roomId, userId, userName)
            _uiState.update { it.copy(isSocketConnecting = false) }
        } catch (e: Exception) {
            _uiState.update { it.copy(connectionError = "Falha ao conectar ao chat: ${e.message}", isSocketConnecting = false) }
        }
    }

    fun onEvent(event: OfferChatEvent) {
        when (event) {
            is OfferChatEvent.SendMessage -> sendMessage(event.content)
            is OfferChatEvent.DisconnectChat -> disconnectChat()
            is OfferChatEvent.LoadMoreMessages -> loadMoreMessages()
        }
    }

    private fun sendMessage(content: String) {
        if (content.isBlank() || _uiState.value.isSocketConnecting) return
        val state = _uiState.value
        val serverMessage = SendChatMessage(
            senderId = state.userId,
            senderName = state.userName,
            content = content
        )
        webSocketService.sendMessage(state.offerId, serverMessage)
    }

    private fun disconnectChat() {
    }

    private fun MessageDTO.toChatMessage(): ChatMessage {
        val timestamp = try {
            OffsetDateTime.parse(this.sentAt).toInstant().toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }

        return ChatMessage(
            senderId = this.senderId,
            senderName = this.senderName,
            content = this.message,
            timestamp = timestamp,
            type = "CHAT"
        )
    }
}