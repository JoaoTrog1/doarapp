package doar.app.shared.rabbitmq;

import com.google.firebase.messaging.FirebaseMessagingException;
import doar.app.shared.dto.FcmMessage;
import doar.app.shared.exception.FcmSendException;
import doar.app.shared.exception.InvalidFcmTokenException;
import doar.app.shared.notification.FcmService;
import doar.app.userdevice.domain.UserDeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcmConsumerService {

    private final FcmService fcmService;
    private final UserDeviceRepository userDeviceRepository;

    @RabbitListener(
            queues = RabbitConfig.QUEUE_FCM,
            containerFactory = "fcmListenerContainerFactory"
    )
    public void processFcmQueue(FcmMessage fcmMessage) {
        try {
            fcmService.sendPushNotification(fcmMessage.getFcmToken(), fcmMessage.getPayload());
            log.info("FCM enviado com sucesso para token: {}", fcmMessage.getFcmToken());
        } catch (InvalidFcmTokenException e) {
            userDeviceRepository.deleteByPushToken(fcmMessage.getFcmToken());
        } catch (FcmSendException e) {
            log.warn("Falha ao enviar FCM (será retentado): {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Erro inesperado processando FCM: {}", e.getMessage(), e);
            throw new FcmSendException("Erro inesperado");
        }
    }
}
