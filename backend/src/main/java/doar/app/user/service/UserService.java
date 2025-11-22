package doar.app.user.service;

import doar.app.offer.domain.OfferRepository;
import doar.app.offerrequest.domain.OfferRequestRepository;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.shared.exception.UserValidationException;
import doar.app.shared.notification.EmailNotificationService;
import doar.app.user.api.UserMapper;
import doar.app.user.api.dto.CreateUserDTO;
import doar.app.user.api.dto.UpdateUserDTO;
import doar.app.user.api.dto.UserDTO;
import doar.app.user.domain.User;
import doar.app.user.domain.UserCreatedEvent;
import doar.app.user.domain.UserRepository;
import doar.app.user.domain.UserSpecification;
import doar.app.verificationcode.domain.VerificationCode;
import doar.app.verificationcode.domain.VerificationCodeType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class UserService {

    private static final UUID DEFAULT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final UserExistenceChecker userExistenceChecker;
    private final EmailNotificationService emailNotificationService;
    private final OfferRepository offerRepository;
    private final OfferRequestRepository offerRequestRepository;

    @Transactional
    public UserDTO create(CreateUserDTO createUserDTO) {
        String hashedPassword = passwordEncoder.encode(createUserDTO.password());
        User user = User.create(createUserDTO, hashedPassword);
        try {
            userRepository.saveAndFlush(user);
            eventPublisher.publishEvent(new UserCreatedEvent(user));
            return userMapper.toDto(user);
        } catch (DataIntegrityViolationException e) {
            userExistenceChecker.validateForCreation(createUserDTO);
            throw new IllegalStateException("Unexpected data integrity violation.", e);
        }
    }


    @Transactional(readOnly = true)
    public UserDTO findById(UUID id) {
        User user = findUserById(id);
        return userMapper.toDto(user);
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @Transactional(readOnly = true)
    public Page<UserDTO> findAll(
            String q,
            Pageable pageable
    ) {
        Specification<User> spec = UserSpecification.searchByTerm(q);
        Page<User> page = userRepository.findAll(spec, pageable);
        return page.map(userMapper::toDto);
    }

    @Transactional
    public UserDTO update(UUID id, UpdateUserDTO updateUserDTO) {
        User userToUpdate = findUserById(id);
        userToUpdate.updateInfo(updateUserDTO);
        return userMapper.toDto(userToUpdate);
    }

    @PreAuthorize("@security.isOwner(#id) or hasRole('ADMINISTRATOR')")
    @Transactional
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public void changeUsername(UUID id, String newUsername) {
        User userToUpdate = findUserById(UUID.fromString(id.toString()));
        if (userRepository.existsByUsername(newUsername)) {
            throw new UserValidationException("Username is already taken.", "USERNAME_TAKEN");
        }
        userToUpdate.updateUsername(newUsername);
        System.out.println(newUsername);
        System.out.println(userToUpdate);
        userRepository.save(userToUpdate);
    }

    @Transactional
    public void requestEmailChange(UUID id, String newEmail) {
        User user = findUserById(id);
        if (userRepository.existsByEmail(newEmail)) {
                throw new UserValidationException("Email is already registered.", "EMAIL_TAKEN");
        }

        VerificationCode code = VerificationCode.create(user, VerificationCodeType.CHANGE_EMAIL, newEmail);
        user.getVerificationCodes().add(code);
        userRepository.save(user);

        emailNotificationService.sendChangeEmailRequest(newEmail, user.getUsername(), code);
    }

    @Transactional
    public void confirmEmailChange(UUID id, String code) {
        User user = findUserById(id);

        VerificationCode validCode = user.getVerificationCodes().stream()
                .filter(vc -> vc.getType() == VerificationCodeType.CHANGE_EMAIL)
                .filter(vc -> vc.isValid(code))
                .findFirst()
                .orElseThrow(() -> new UserValidationException("Invalid or expired verification code.", "INVALID_CODE"));

        String newEmail = validCode.getPayload();

        if (newEmail == null || userRepository.existsByEmail(newEmail)) {
            throw new UserValidationException("Invalid state for email change.", "INVALID_STATE");
        }

        user.updateEmail(newEmail);
        validCode.markAsUsed();
        userRepository.save(user);
    }

    @Transactional
    public void requestAccountDeletion(UUID id) {
        User user = findUserById(id);
        user.requestDeletion();
        userRepository.save(user);
    }

    @Transactional
    public void cancelAccountDeletion(UUID id) {
        User user = findUserById(id);
        user.cancelDeletionRequest();
        userRepository.save(user);
    }

    @Transactional
    public void deletePendingUsers() {
        Instant sevenDaysAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        List<User> usersToDelete = userRepository.findByRequestedDeletionAtBefore(sevenDaysAgo);

        if (usersToDelete.isEmpty()) {
            return;
        }

        User defaultUser = userRepository.findById(DEFAULT_USER_ID)
                .orElseThrow(() -> new IllegalStateException("Default user not found. Flyway migration might be missing."));

        for (User user : usersToDelete) {
            offerRepository.transferOwner(user.getId(), defaultUser.getId());
            offerRequestRepository.transferRequester(user.getId(), defaultUser.getId());

            userRepository.delete(user);
        }
    }

    private User findUserById(UUID id) {
        return userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User not found with id: " + id)
        );
    }

}
