package doar.app.user.service;

import doar.app.user.domain.UnconfirmedEmailUpdatedEvent;
import doar.app.verificationcode.service.SendVerificationCodeUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor @Slf4j
public class AccountEventListener {

    private final SendVerificationCodeUseCase sendVerificationCodeUseCase;

    @TransactionalEventListener
    public void handleUnconfirmedEmailUpdate(UnconfirmedEmailUpdatedEvent event) {
        try {
            String email = event.user().getEmail();
            sendVerificationCodeUseCase.execute(email);
        } catch (Exception e) {
            log.error("Failed to process notification for user {}", event.user().getEmail(), e);
        }
    }
}