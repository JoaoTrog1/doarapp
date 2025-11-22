package doar.app.shared.rabbitmq;

import doar.app.shared.dto.EmailDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class EmailProducerService {
    private final RabbitTemplate rabbitTemplate;

    public EmailProducerService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void addEmailToQueue(EmailDTO emailDTO) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_EMAIL,
                RabbitConfig.ROUTING_KEY_EMAIL,
                emailDTO
        );
    }

}
