package com.doar.app.network

import android.content.Context
import android.util.Log
import com.doar.app.R
import com.doar.app.di.PublicClient
import com.doar.app.model.ChatMessage
import com.doar.app.model.NotificationPayload
import com.doar.app.model.SendChatMessage
import dagger.hilt.android.qualifiers.ApplicationContext
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent
import ua.naiksoftware.stomp.dto.StompHeader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WebSocketService @Inject constructor(
    private val authRepository: AuthRepository,
    @PublicClient private val okHttpClient: OkHttpClient,
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private var mStompClient: StompClient? = null
    private val compositeDisposable = CompositeDisposable()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var reconnectJob: Job? = null

    private val _notifications = MutableSharedFlow<NotificationPayload>()
    val notifications = _notifications.asSharedFlow()

    private val _chatMessages = MutableSharedFlow<ChatMessage>()
    val chatMessages: SharedFlow<ChatMessage> = _chatMessages.asSharedFlow()
    private var chatSubscriptionDisposable: Disposable? = null

    private val wsUrl: String by lazy {
        val baseUrl = context.getString(R.string.api_base_url)
        val httpUrl = baseUrl.toHttpUrl()

        val urlComPath = httpUrl.newBuilder()
            .encodedPath("/api/ws")
            .build()
            .toString()

        if (urlComPath.startsWith("https://")) {
            urlComPath.replaceFirst("https://", "wss://")
        } else {
            urlComPath.replaceFirst("http://", "ws://")
        }
    }

    init {
        scope.launch {
            authRepository.isLoggedIn.collect { isLoggedIn ->
                if (isLoggedIn) {
                    Log.d("WebSocketService", "Usuário logado, conectando...")
                    connect()
                } else {
                    Log.d("WebSocketService", "Usuário deslogado, desconectando...")
                    disconnect()
                }
            }
        }
    }

    private fun connect() {
        reconnectJob?.cancel()

        if (mStompClient?.isConnected == true) {
            Log.d("WebSocketService", "Já está conectado.")
            return
        }

        val token = authRepository.getAccessToken()
        if (token == null) {
            Log.e("WebSocketService", "Tentativa de conexão sem token.")
            return
        }

        val stompHeaders = arrayListOf(
            StompHeader("Authorization", "Bearer $token")
        )

        mStompClient = Stomp.over(Stomp.ConnectionProvider.OKHTTP, wsUrl, null, okHttpClient)

        val lifecycleDisposable = mStompClient!!.lifecycle()
            .subscribeOn(Schedulers.io())
            .subscribe { event ->
                when (event.type) {
                    LifecycleEvent.Type.OPENED -> {
                        Log.i("WebSocketService", "Conexão STOMP aberta.")
                        subscribeToNotifications()
                    }
                    LifecycleEvent.Type.ERROR -> {
                        Log.e("WebSocketService", "Erro na conexão STOMP", event.exception)
                        scheduleReconnect()
                    }
                    LifecycleEvent.Type.CLOSED -> {
                        Log.w("WebSocketService", "Conexão STOMP fechada.")
                        compositeDisposable.clear()
                        scheduleReconnect()
                    }
                    else -> Log.d("WebSocketService", "Evento STOMP: ${event.type}")
                }
            }
        compositeDisposable.add(lifecycleDisposable)

        Log.d("WebSocketService", "Tentando conectar em $wsUrl")
        mStompClient!!.connect(stompHeaders)
    }

    fun joinChat(roomId: String, senderId: String, senderName: String) {
        val stompClient = mStompClient
        if (stompClient?.isConnected != true) {
            Log.e("WebSocketService", "Não conectado. Não é possível entrar no chat.")
            return
        }

        chatSubscriptionDisposable?.dispose()
        chatSubscriptionDisposable = null

        val topicPath = "/topic/chat/$roomId"
        Log.d("WebSocketService", "Inscrevendo-se em $topicPath")

        chatSubscriptionDisposable = stompClient.topic(topicPath)
            .subscribeOn(Schedulers.io())
            .observeOn(Schedulers.computation())
            .subscribe({ stompMessage ->
                try {
                    val message = json.decodeFromString<ChatMessage>(stompMessage.payload)
                    scope.launch {
                        _chatMessages.emit(message)
                    }
                } catch (e: Exception) {
                    Log.e("WebSocketService", "Falha ao parsear mensagem de chat", e)
                }
            }, { throwable ->
                Log.e("WebSocketService", "Erro ao ouvir tópico de chat", throwable)
            })

        val joinMessage = ChatMessage(
            senderId = senderId,
            senderName = senderName,
            content = "Entrou na sala.",
            timestamp = System.currentTimeMillis(),
            type = "JOIN"
        )
        stompClient.send("/app/chat.addUser/$roomId", json.encodeToString(joinMessage)).subscribe()
    }

    fun sendMessage(roomId: String, message: SendChatMessage) {
        val stompClient = mStompClient
        if (stompClient?.isConnected != true) {
            Log.e("WebSocketService", "Não conectado. Não é possível enviar mensagem.")
            return
        }

        val path = "/app/chat.sendMessage/$roomId"
        val payload = json.encodeToString(message)

        Log.d("WebSocketService", "Enviando para $path: $payload")
        stompClient.send(path, payload).subscribe()
    }

    private fun subscribeToNotifications() {
        val stompClient = mStompClient ?: return
        Log.d("WebSocketService", "Inscrevendo-se em /user/queue/notifications")

        val topicDisposable = stompClient.topic("/user/queue/notifications")
            .subscribeOn(Schedulers.io())
            .observeOn(Schedulers.computation())
            .subscribe({ stompMessage ->
                try {
                    Log.d("WebSocketService", "Payload recebido: ${stompMessage.payload}")

                    val payload = json.decodeFromString<NotificationPayload>(stompMessage.payload)

                    scope.launch {
                        _notifications.emit(payload)
                    }
                } catch (e: Exception) {
                    Log.e("WebSocketService", "Falha ao parsear notificação", e)
                }
            }, { throwable ->
                Log.e("WebSocketService", "Erro ao ouvir tópico", throwable)
            })

        compositeDisposable.add(topicDisposable)
    }

    private fun scheduleReconnect() {
        if (!authRepository.isLoggedIn.value) {
            Log.w("WebSocketService", "Reconexão cancelada, usuário deslogado.")
            return
        }

        if (reconnectJob?.isActive == true) return

        reconnectJob = scope.launch {
            Log.d("WebSocketService", "Agendando reconexão em 5 segundos...")
            delay(5000L)
            Log.d("WebSocketService", "Tentando reconectar agora.")
            connect()
        }
    }

    private fun disconnect() {
        reconnectJob?.cancel()
        compositeDisposable.clear()
        chatSubscriptionDisposable?.dispose()
        chatSubscriptionDisposable = null
        mStompClient?.disconnect()
        mStompClient = null
        Log.i("WebSocketService", "Desconectado.")
    }
}
