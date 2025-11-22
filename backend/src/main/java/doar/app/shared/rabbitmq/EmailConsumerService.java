package doar.app.shared.rabbitmq;

import doar.app.shared.dto.EmailDTO;
import doar.app.shared.notification.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.MailSendException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailConsumerService {

    private final EmailService emailService;

    public EmailConsumerService(
            EmailService emailService
    ) {
        this.emailService = emailService;
    }

    @Transactional
    @RabbitListener(queues = RabbitConfig.QUEUE_EMAIL, containerFactory = "emailListenerContainerFactory")
    public void processEmailQueue(EmailDTO emailDTO) {
        try {
            emailService.sendEmail(emailDTO);
        } catch (MailSendException ex) {
            throw ex;
        }
    }

}
