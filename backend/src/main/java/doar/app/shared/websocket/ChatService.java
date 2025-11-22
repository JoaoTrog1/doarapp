package doar.app.shared.websocket;

import doar.app.offerrequest.domain.OfferRequest;
import doar.app.offerrequest.domain.OfferRequestRepository;
import doar.app.shared.dto.NotificationPayload;
import doar.app.shared.notification.NotificationService;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ChatService {

    private final OfferRequestRepository offerRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public void saveMessage(ChatMessage chatMessage, String roomId) {
        UUID offerRequestId = UUID.fromString(roomId);
        UUID senderId = UUID.fromString(chatMessage.getSenderId());

        OfferRequest offerRequest = offerRequestRepository.findById(offerRequestId)
                .orElseThrow(() -> new RuntimeException("Sala (OfferRequest) não encontrada: " + roomId));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Usuário (Sender) não encontrado: " + senderId));

        offerRequest.addMessage(chatMessage.getContent(), sender);
        offerRequestRepository.save(offerRequest);

        notifyReceiver(offerRequest, sender, chatMessage.getContent());
    }

    private void notifyReceiver(OfferRequest offerRequest, User sender, String messageContent) {
        User receiver = null;

        if (offerRequest.getOffer().getOwner().getId().equals(sender.getId())) {
            receiver = offerRequest.getRequester();
        } else {
            receiver = offerRequest.getOffer().getOwner();
        }

        if (receiver != null) {
            NotificationPayload payload = NotificationPayload.builder()
                    .title("Nova mensagem de " + sender.getName())
                    .body(messageContent)
                    .type("CHAT_MESSAGE")
                    .data(Map.of(
                            "offerId", offerRequest.getId().toString(),
                            "offerName", "Chat da Oferta"
                    ))
                    .build();

            notificationService.sendNotificationToUser(receiver.getId(), payload);
        }
    }
}
