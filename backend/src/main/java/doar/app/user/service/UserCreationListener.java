package doar.app.user.service;

import doar.app.user.domain.UserCreatedEvent;
import doar.app.verificationcode.service.SendVerificationCodeUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserCreationListener {

    private final SendVerificationCodeUseCase sendVerificationCodeUseCase;

    @EventListener
    public void onUserCreated(UserCreatedEvent event) {
        try {
            String email = event.user().getEmail();
            sendVerificationCodeUseCase.execute(email);
        } catch (Exception e) {
            log.error("Failed to process notification for user {}", event.user().getEmail(), e);
        }
    }
}