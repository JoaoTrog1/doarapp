package doar.app.auth.service;

import doar.app.auth.api.dto.*;
import doar.app.shared.exception.AccountNotConfirmedException;
import doar.app.shared.exception.JwtException;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.shared.exception.UserValidationException;
import doar.app.shared.notification.EmailNotificationService;
import doar.app.shared.token.TokenPair;
import doar.app.shared.token.TokenService;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import doar.app.user.domain.UserRole;
import doar.app.shared.security.UserDetailsImp;
import doar.app.verificationcode.domain.VerificationCode;
import doar.app.verificationcode.domain.VerificationCodeType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class AuthService {

    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailNotificationService emailNotificationService;

    public LoginResponseDTO login(LoginRequestDTO dto) {
        User user = userRepository.findByEmailOrUsername(dto.login()).orElseThrow(
                () -> new ResourceNotFoundException("User not found")
        );
        if (user.getDeletedAt() != null) {
            throw new UserValidationException(
                    "Your account has been disabled, but it can be recovered.",
                    "ACCOUNT_DELETED"
            );
        }
        if (!user.isConfirmedAccount()) {
            String email = user.getEmail();
            throw new AccountNotConfirmedException("Account not confirmed.", email);
        }
        Authentication authentication = authenticateUser(dto);
        UserDetailsImp principal = (UserDetailsImp) authentication.getPrincipal();
        UUID deviceId = dto.deviceInfo().deviceId();
        TokenPair tokenPair = tokenService.generateTokenPair(principal, deviceId);
        eventPublisher.publishEvent(new UserLoginEvent(principal, tokenPair, dto.deviceInfo()));
        return new LoginResponseDTO(user.getId(), user.getName(), tokenPair.accessToken(), tokenPair.refreshToken());
    }

    public void logout(UserDetailsImp principal) {
        tokenService.revokeRefreshToken(principal);
        UUID deviceId = principal.getDeviceId();
        eventPublisher.publishEvent(new UserLogoutEvent(principal, deviceId));
    }

    public LoginResponseDTO refreshToken(RefreshTokenRequestDTO dto) {
        String refreshToken = dto.refreshToken();
        UUID userId = tokenService.getUserIdFromToken(refreshToken);
        UUID deviceId = tokenService.getDeviceIdFromToken(refreshToken);
        if (!tokenService.isRefreshTokenValid(refreshToken)) {
            throw new JwtException("Refresh token is invalid.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
        UserDetailsImp principal = new UserDetailsImp(user);
        TokenPair newTokenPair = tokenService.generateTokenPair(principal, deviceId);
        return new LoginResponseDTO(user.getId(), user.getName(), newTokenPair.accessToken(), newTokenPair.refreshToken());
    }

    private Authentication authenticateUser(LoginRequestDTO dto) {
        var authToken = new UsernamePasswordAuthenticationToken(dto.login(), dto.password());
        return authenticationManager.authenticate(authToken);
    }

    @Transactional
    public String requestPasswordRecovery(PasswordRecoveryRequestDTO dto) {
        User user = userRepository.findByEmailOrUsername(dto.identifier()).orElseThrow(
                () -> new ResourceNotFoundException("User not found")
        );

        VerificationCode code = VerificationCode.create(user, VerificationCodeType.RECOVERY_ACCOUNT, null);
        user.getVerificationCodes().add(code);

        userRepository.save(user);
        emailNotificationService.sendPasswordRecoveryEmail(user, code);
        return user.getEmail();
    }

    @Transactional
    public void resetPassword(ResetPasswordRequestDTO dto) {
        User user = userRepository.findByEmailOrUsername(dto.identifier()).orElseThrow(
                () -> new ResourceNotFoundException("User not found")
        );

        VerificationCode validCode = user.getVerificationCodes().stream()
                .filter(vc -> vc.getType() == VerificationCodeType.RECOVERY_ACCOUNT)
                .filter(vc -> vc.isValid(dto.code()))
                .findFirst()
                .orElseThrow(() -> new UserValidationException("Invalid or expired verification code.", "INVALID_CODE"));

        user.changePassword(passwordEncoder.encode(dto.newPassword()));
        validCode.markAsUsed();
        userRepository.save(user);
    }
}
