package doar.app.verificationcode.service;

import doar.app.shared.exception.InvalidCredentialsException;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.shared.notification.NotificationService;
import doar.app.user.domain.User;
import doar.app.verificationcode.domain.VerificationCode;
import doar.app.verificationcode.domain.VerificationCodeRepository;
import doar.app.verificationcode.domain.VerificationCodeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class VerificationCodeService {

    private final VerificationCodeRepository verificationCodeRepository;
    private final NotificationService notificationService;

    @Transactional
    public VerificationCode createAndSave(User user, VerificationCodeType type, String payload) {
        verificationCodeRepository.findFirstByUserAndTypeOrderByRequestedAtDesc(user, VerificationCodeType.CONFIRM_ACCOUNT)
                .ifPresent(latestCode -> {
                    if (latestCode.getUsedAt() == null) {
                        latestCode.markAsUsed();
                    }
                });
        VerificationCode verificationCode = VerificationCode.create(user, type, payload);
        return verificationCodeRepository.save(verificationCode);
    }

    @Transactional(readOnly = true)
    public VerificationCode findValidCode(User user, String codeToVerify) {
        VerificationCode code = verificationCodeRepository
                .findFirstByUserAndTypeOrderByRequestedAtDesc(user, VerificationCodeType.CONFIRM_ACCOUNT)
                .orElseThrow(() -> new ResourceNotFoundException("No verification code found for this user."));

        if (!code.isValid(codeToVerify)) {
            throw new InvalidCredentialsException("The provided verification code is invalid or has expired.");
        }

        return code;
    }

}
