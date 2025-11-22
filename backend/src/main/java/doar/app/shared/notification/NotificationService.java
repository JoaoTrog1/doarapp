package doar.app.shared.notification;

import doar.app.shared.cache.CacheService;
import doar.app.shared.dto.FcmMessage;
import doar.app.shared.dto.NotificationPayload;
import doar.app.shared.rabbitmq.FcmProducerService;
import doar.app.userdevice.domain.UserDevice;
import doar.app.userdevice.domain.UserDeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final CacheService cacheService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserDeviceRepository userDeviceRepository;
    private final FcmProducerService fcmProducerService;

    private static final String USER_ACTIVE_DEVICES_PREFIX = "user:devices:active:";

    @Transactional(readOnly = true)
    public void sendNotificationToUser(UUID userId, NotificationPayload payload) {

        Set<UserDevice> allDevices = userDeviceRepository.findByUserId(userId);

        if (allDevices == null || allDevices.isEmpty()) {
            log.warn("Usuário {} não possui devices cadastrados.", userId);
            return;
        }

        String activeDevicesKey = USER_ACTIVE_DEVICES_PREFIX + userId.toString();
        System.out.println(cacheService.getSetMembers(activeDevicesKey));
        Set<String> activeDeviceIds = cacheService.getSetMembers(activeDevicesKey);
        if (activeDeviceIds == null) {
            activeDeviceIds = new HashSet<>();
        }

        if (!activeDeviceIds.isEmpty()) {
            log.info("Usuário {} tem {} device(s) online. Enviando notificação via WebSocket.", userId, activeDeviceIds.size());
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/notifications",
                    payload
            );
        } else {
            log.info("Usuário {} não tem devices online. Pulando envio de WebSocket.", userId);
        }

        for (UserDevice device : allDevices) {
            String deviceIdStr = device.getId().toString();

            if (!activeDeviceIds.contains(deviceIdStr)) {
                String fcmToken = device.getPushToken();
                if (fcmToken != null) {
                    FcmMessage fcmMessage = new FcmMessage(fcmToken, payload);
                    fcmProducerService.addFcmToQueue(fcmMessage);
                    log.info("Device {} (Usuário {}) está OFFLINE. Solicitando envio FCM.", deviceIdStr, userId);
                } else {
                    log.warn("Device {} (Usuário {}) está OFFLINE mas não tem FCM token.", deviceIdStr, userId);
                }
            } else {
                log.info("Device {} (Usuário {}) está ONLINE. Nenhuma ação de FCM.", deviceIdStr, userId);
            }
        }
    }
}

