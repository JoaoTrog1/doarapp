package doar.app.shared.rabbitmq;

import doar.app.shared.dto.FcmMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FcmProducerService {

    private final RabbitTemplate rabbitTemplate;

    public void addFcmToQueue(FcmMessage fcmMessage) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_FCM,
                RabbitConfig.ROUTING_KEY_FCM,
                fcmMessage
        );
    }
}