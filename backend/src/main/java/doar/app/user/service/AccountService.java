package doar.app.user.service;

import doar.app.auth.api.dto.UpdateUnconfirmedEmailRequestDTO;
import doar.app.shared.exception.ApiBusinessException;
import doar.app.shared.exception.DataAlreadyExistsException;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.shared.exception.UserValidationException;
import doar.app.user.domain.UnconfirmedEmailUpdatedEvent;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void updateUnconfirmedEmail(UpdateUnconfirmedEmailRequestDTO dto) {
        if (userRepository.existsUserByEmail(dto.newEmail())) {
            throw new DataAlreadyExistsException("The new email address is already in use.", "EMAIL_ALREADY_EXISTS");
        }
        User user = userRepository.findByEmail(dto.currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User with the provided current email not found."));
        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid password.");
        }
        if (user.isConfirmedAccount()) {
            throw new UserValidationException("This account is already confirmed.", "ACCOUNT_ALREADY_CONFIRMED");
        }
        user.updateEmail(dto.newEmail());
        userRepository.save(user);
        eventPublisher.publishEvent(new UnconfirmedEmailUpdatedEvent(user));
    }

}
