package doar.app.auth.api;

import doar.app.auth.api.dto.*;
import doar.app.auth.service.AuthService;
import doar.app.shared.dto.ApiResponseDTO;
import doar.app.shared.ratelimit.RateLimit;
import doar.app.shared.security.UserDetailsImp;
import doar.app.shared.swagger.ApiAuthOperation;
import doar.app.user.service.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController @RequiredArgsConstructor
@RequestMapping("auth")
@Tag(name = "Auth", description = "Authentication operations")
public class AuthController {

    public final AuthService authService;
    private final AccountService accountService;

    @RateLimit(requests = 5, perSeconds = 20)
    @ApiAuthOperation(summary = "Authenticates the user in the system")
    @PostMapping("login")
    public ResponseEntity<ApiResponseDTO<LoginResponseDTO>> login(@RequestBody @Valid LoginRequestDTO dto) {
        LoginResponseDTO authData = authService.login(dto);
        return ApiResponseDTO.ok(authData, "Authentication successful!");
    }

    @ApiAuthOperation(summary = "Deauthenticates the system user")
    @PostMapping("logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal UserDetailsImp principal) {
        authService.logout(principal);
    }

    @RateLimit(requests = 5, perSeconds = 10)
    @ApiAuthOperation(summary = "Creates new authentication tokens")
    @PostMapping("refresh-token")
    public ResponseEntity<ApiResponseDTO<LoginResponseDTO>> refreshToken(@RequestBody @Valid RefreshTokenRequestDTO dto) {
        LoginResponseDTO authData = authService.refreshToken(dto);
        return ApiResponseDTO.ok(authData, "Tokens updated successfully!");
    }

    @RateLimit(requests = 5, perSeconds = 60)
    @ApiAuthOperation(summary = "Updates the email for an unconfirmed account")
    @PatchMapping("/update-unconfirmed-email")
    public ResponseEntity<ApiResponseDTO<Void>> updateUnconfirmedEmail(@RequestBody @Valid UpdateUnconfirmedEmailRequestDTO dto) {
        accountService.updateUnconfirmedEmail(dto);
        return ApiResponseDTO.ok(null, "Email updated successfully. A new confirmation code has been sent to your new address.");
    }

    @RateLimit(requests = 3, perSeconds = 60)
    @ApiAuthOperation(summary = "Request password recovery code")
    @PostMapping("forgot-password")
    public ResponseEntity<ApiResponseDTO<Map<String, String>>> forgotPassword(@RequestBody @Valid PasswordRecoveryRequestDTO dto) {
        String email = authService.requestPasswordRecovery(dto);
        return ApiResponseDTO.ok(Map.of("email", email), "Recovery code sent to your email.");
    }

    @RateLimit(requests = 5, perSeconds = 60)
    @ApiAuthOperation(summary = "Reset password using recovery code")
    @PostMapping("reset-password")
    public ResponseEntity<ApiResponseDTO<Void>> resetPassword(@RequestBody @Valid ResetPasswordRequestDTO dto) {
        authService.resetPassword(dto);
        return ApiResponseDTO.ok(null, "Password changed successfully.");
    }


}
