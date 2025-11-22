package doar.app.shared.notification;

import doar.app.shared.dto.EmailDTO;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender javaMailSender;

    public EmailService(JavaMailSender javaMailSender){
        this.javaMailSender = javaMailSender;
    }

    public void sendEmail(EmailDTO emailDTO) {
        if(emailDTO.isHtmlContent()){
            try {
                MimeMessage message = javaMailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setTo(emailDTO.to());
                helper.setSubject(emailDTO.subject());
                helper.setText(emailDTO.content(), true);
                javaMailSender.send(message);
            } catch (Exception e) {
                throw new RuntimeException("Erro ao enviar e-mail: " + e.getMessage(), e);
            }
        }else {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(emailDTO.to());
            message.setSubject(emailDTO.subject());
            message.setText(emailDTO.content());
            javaMailSender.send(message);
        }
    }
}
