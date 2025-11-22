package doar.app.verificationcode.service;

import doar.app.shared.cache.CacheService;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.shared.exception.TooManyRequestsException;
import doar.app.shared.notification.EmailNotificationService;
import doar.app.shared.notification.EmailService;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import doar.app.verificationcode.domain.VerificationCode;
import doar.app.verificationcode.domain.VerificationCodeRepository;
import doar.app.verificationcode.domain.VerificationCodeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SendVerificationCodeUseCase {

    private static final long TIMEOUT = 60;

    private final VerificationCodeRepository verificationCodeRepository;
    private final VerificationCodeService verificationCodeService;
    private final EmailNotificationService emailNotification;
    private final UserRepository userRepository;
    private final CacheService cacheService;

    @Transactional
    public void execute(String login) {
        String rateLimitKey = "rate-limit:verify-code:" + login;
        if (cacheService.hasKey(rateLimitKey)) {
            throw new TooManyRequestsException("Please wait before requesting a new code.");
        }

        User user = userRepository.findByEmailOrUsername(login)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        VerificationCode code = verificationCodeService.createAndSave(
                user, VerificationCodeType.CONFIRM_ACCOUNT, null
        );

        emailNotification.sendVerificationCode(user, code);

        cacheService.save(rateLimitKey, "loked", TIMEOUT, TimeUnit.SECONDS);
    }
}
