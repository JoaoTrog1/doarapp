package doar.app.user.service;

import doar.app.shared.exception.DataAlreadyExistsException;
import doar.app.user.api.dto.CreateUserDTO;
import doar.app.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class UserExistenceChecker {

    private final UserRepository userRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void validateForCreation(CreateUserDTO createUserDTO) {
        validateEmailIsUnique(createUserDTO.email());
        validateUsernameIsUnique(createUserDTO.username());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public void validateEmailIsUnique(String email) {
        if (userRepository.existsUserByEmail(email)) {
            throw new DataAlreadyExistsException("The email provided already exists.", "EMAIL_ALREADY_EXISTS");
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public void validateUsernameIsUnique(String username) {
        if (userRepository.existsUserByUsername(username)) {
            throw new DataAlreadyExistsException("The username provided already exists.", "USERNAME_ALREADY_EXISTS");
        }
    }
}