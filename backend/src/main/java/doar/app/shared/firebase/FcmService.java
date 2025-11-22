package doar.app.shared.notification;

import com.google.firebase.messaging.*;
import doar.app.shared.dto.FcmMessage;
import doar.app.shared.dto.NotificationPayload;
import doar.app.shared.exception.FcmSendException;
import doar.app.shared.exception.InvalidFcmTokenException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class FcmService {

    private final FirebaseMessaging firebaseMessaging;

    public void sendPushNotification(String fcmToken, NotificationPayload payload) throws FirebaseMessagingException {

        Notification notification = Notification.builder()
                .setTitle(payload.getTitle())
                .setBody(payload.getBody())
                .build();

        Message message = Message.builder()
                .setNotification(notification)
                .setToken(fcmToken)
                .putData("type", payload.getType())
                .build();

        try {
            String response = firebaseMessaging.send(message);
            log.info("Notificação FCM enviada com sucesso. ID: {}", response);
        } catch (FirebaseMessagingException e) {
            MessagingErrorCode errorCode = e.getMessagingErrorCode();

            if (errorCode == MessagingErrorCode.UNREGISTERED ||
                    errorCode == MessagingErrorCode.INVALID_ARGUMENT) {

                log.warn("Token FCM inválido detectado ({}): {}. Não será retentado.", errorCode, fcmToken);
                throw new InvalidFcmTokenException(e.getMessage());
            }

            log.error("Falha ao enviar notificação FCM para {}: {}", fcmToken, e.getMessage());
            throw new FcmSendException("Falha no envio do FCM: " + e.getMessage());
        }
    }
}