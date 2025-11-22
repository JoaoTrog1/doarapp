package doar.app.shared.websocket;

import doar.app.shared.cache.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.messaging.Message;

import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final CacheService cacheService;
    private final SimpMessagingTemplate messagingTemplate;

    private static final String SESSION_DEVICE_MAP_PREFIX = "session:device:";
    private static final String USER_ACTIVE_DEVICES_PREFIX = "user:devices:active:";

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        SimpMessageHeaderAccessor connectAckAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());

        String sessionId = connectAckAccessor.getSessionId();
        String userId = Objects.requireNonNull(connectAckAccessor.getUser()).getName();

        Message<?> connectMessage = (Message<?>) connectAckAccessor.getHeader("simpConnectMessage");

        if (connectMessage == null) {
            log.error("Não foi possível encontrar a mensagem CONNECT aninhada no SessionConnectedEvent para a sessão {}", sessionId);
            return;
        }

        SimpMessageHeaderAccessor connectAccessor = SimpMessageHeaderAccessor.wrap(connectMessage);

        String userDeviceKey = (String) Objects.requireNonNull(connectAccessor.getSessionAttributes()).get("userDeviceKey");

        if (userDeviceKey != null && userId != null) {
            try {
                String deviceId = userDeviceKey.split("::")[1];
                String activeDevicesKey = USER_ACTIVE_DEVICES_PREFIX + userId;
                String sessionDeviceKey = SESSION_DEVICE_MAP_PREFIX + sessionId;

                cacheService.addToSet(activeDevicesKey, deviceId);

                cacheService.save(sessionDeviceKey, userDeviceKey);

                log.info("Device conectado: {}. Sessão: {}", userDeviceKey, sessionId);
            } catch (Exception e) {
                log.error("Falha ao processar conexão do userDeviceKey: {}", userDeviceKey, e);
            }
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String sessionDeviceKey = SESSION_DEVICE_MAP_PREFIX + sessionId;

        String userDeviceKey = cacheService.find(sessionDeviceKey);

        if (userDeviceKey != null) {
            try {
                String userId = userDeviceKey.split("::")[0];
                String deviceId = userDeviceKey.split("::")[1];
                String activeDevicesKey = USER_ACTIVE_DEVICES_PREFIX + userId;

                cacheService.removeFromSet(activeDevicesKey, deviceId);
                cacheService.delete(sessionDeviceKey);

                log.info("Device desconectado: {}. (Sessão: {})", userDeviceKey, sessionId);
            } catch (Exception e) {
                log.error("Falha ao processar desconexão do userDeviceKey: {}", userDeviceKey, e);
            }
        } else {
            log.warn("Não foi possível encontrar o userDeviceKey para a sessão {} ao desconectar.", sessionId);
        }

        String chatUserKey = "session:" + sessionId + ":user";
        String chatRoomKey = "session:" + sessionId + ":room";
        String chatUsername = cacheService.find(chatUserKey);
        String roomId = cacheService.find(chatRoomKey);

        if (chatUsername != null && roomId != null) {
            log.info("Usuário desconectado do chat: {} da sala: {}", chatUsername, roomId);
            cacheService.delete(chatUserKey);
            cacheService.delete(chatRoomKey);
            var chatMessage = new ChatMessage(null, null, null, "LEAVE");
            messagingTemplate.convertAndSend("/topic/chat/" + roomId, chatMessage);
        }
    }
}
