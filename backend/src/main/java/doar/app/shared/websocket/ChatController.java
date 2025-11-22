package doar.app.shared.websocket;

import doar.app.shared.cache.CacheService;
import doar.app.shared.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Objects;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final CacheService cacheService;
    private final ChatService chatService;

    @MessageMapping("/chat.sendMessage/{roomId}")
    public void handleChatMessage(
            @Payload ChatMessage chatMessage,
            @DestinationVariable String roomId
    ) {
        log.info("Mensagem recebida para sala {}: {}", roomId, chatMessage.getContent());
        try {
            chatService.saveMessage(chatMessage, roomId);

            messagingTemplate.convertAndSend("/topic/chat/" + roomId, chatMessage);
            log.info("Mensagem persistida e enviada para /topic/chat/{}", roomId);

        } catch (Exception e) {
            log.error("Falha ao salvar ou transmitir mensagem: {}", chatMessage, e);
        }
    }

    @MessageMapping("/chat.addUser/{roomId}")
    public void addUser(
            @Payload ChatMessage chatMessage,
            @DestinationVariable String roomId,
            SimpMessageHeaderAccessor headerAccessor
    ) {

        String userDeviceKey = (String) Objects.requireNonNull(headerAccessor.getSessionAttributes()).get("userDeviceKey");
        String sessionId = headerAccessor.getSessionId();

        cacheService.save("session:" + sessionId + ":user", userDeviceKey);
        cacheService.save("session:" + sessionId + ":room", roomId);

        chatMessage.setType("JOIN");
        messagingTemplate.convertAndSend("/topic/chat/" + roomId, chatMessage);
    }
}