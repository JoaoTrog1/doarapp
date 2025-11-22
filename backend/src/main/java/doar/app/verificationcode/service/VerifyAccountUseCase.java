package doar.app.verificationcode.service;

import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import doar.app.verificationcode.domain.VerificationCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VerifyAccountUseCase {

    private final UserRepository userRepository;
    private final VerificationCodeService verificationCodeService;

    @Transactional
    public void execute(String login, String codeToVerify) {
        User user = userRepository.findByEmailOrUsername(login)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with login: " + login));

        if (user.isConfirmedAccount()) {
            return;
        }

        VerificationCode verificationCode = verificationCodeService.findValidCode(user, codeToVerify);

        user.confirmAccount();
        verificationCode.markAsUsed();
    }

}
