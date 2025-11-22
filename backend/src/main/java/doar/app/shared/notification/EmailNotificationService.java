package doar.app.shared.notification;

import doar.app.shared.dto.EmailDTO;
import doar.app.shared.rabbitmq.EmailProducerService;
import doar.app.shared.util.EmailTemplateUtil;
import doar.app.user.domain.User;
import doar.app.verificationcode.domain.VerificationCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service @RequiredArgsConstructor
public class EmailNotificationService {

    private final EmailProducerService emailProducerService;
    private final EmailTemplateUtil emailTemplateUtil;

    public void sendVerificationCode(User user, VerificationCode verificationCode) {
        Map<String, String> placeholders = Map.of(
                "name", user.getUsername(),
                "code", verificationCode.getCode()
        );

        String prefix = verificationCode.getType().name();
        String token = verificationCode.getId().toString();
        String htmlContent = emailTemplateUtil.loadTemplate("templates/verification-email.html", placeholders);
        String id = String.format("%s::%s", prefix, token);

        EmailDTO emailDTO = new EmailDTO(
                id,
                user.getEmail(),
                "Confirmar Conta - Doar.app",
                htmlContent,
                true
        );

        emailProducerService.addEmailToQueue(emailDTO);
    }

    public void sendPasswordRecoveryEmail(User user, VerificationCode verificationCode) {
        Map<String, String> placeholders = Map.of(
                "name", user.getUsername(),
                "code", verificationCode.getCode()
        );

        String htmlContent = emailTemplateUtil.loadTemplate("templates/password-recovery.html", placeholders);
        String id = "RECOVERY::" + verificationCode.getId();

        EmailDTO emailDTO = new EmailDTO(
                id,
                user.getEmail(),
                "Recuperação de Senha - Doar.app",
                htmlContent,
                true
        );

        emailProducerService.addEmailToQueue(emailDTO);
    }

    public void sendChangeEmailRequest(String newEmail, String username, VerificationCode verificationCode) {
        Map<String, String> placeholders = Map.of(
                "name", username,
                "code", verificationCode.getCode()
        );

        String htmlContent = emailTemplateUtil.loadTemplate("templates/email-change-request.html", placeholders);
        String id = "CHANGE_EMAIL::" + verificationCode.getId();

        EmailDTO emailDTO = new EmailDTO(
                id,
                newEmail,
                "Confirmação de Alteração de E-mail - Doar.app",
                htmlContent,
                true
        );

        emailProducerService.addEmailToQueue(emailDTO);
    }
}
