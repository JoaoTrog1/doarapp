package doar.app.verificationcode.api;

import doar.app.shared.dto.ApiResponseDTO;
import doar.app.verificationcode.api.dto.RequestNewCodeDTO;
import doar.app.verificationcode.api.dto.VerifyCodeDTO;
import doar.app.verificationcode.service.SendVerificationCodeUseCase;
import doar.app.verificationcode.service.VerifyAccountUseCase;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequiredArgsConstructor
@RequestMapping("verification-codes")
public class VerificationCodeController {

    private final SendVerificationCodeUseCase sendNewVerificationCodeUseCase;
    private final VerifyAccountUseCase verifyAccountUseCase;

    @PostMapping("/request-new")
    @Operation(summary = "Requests a new verification code for an account")
    public ResponseEntity<ApiResponseDTO<Void>> requestNewCode(@RequestBody @Valid RequestNewCodeDTO dto) {
        sendNewVerificationCodeUseCase.execute(dto.login());
        return ApiResponseDTO.ok(null, "A new verification code has been sent to your email.");
    }

    @PostMapping("/verify-account")
    @Operation(summary = "Verifies a user's account using a verification code")
    public ResponseEntity<ApiResponseDTO<Void>> verifyAccount(@RequestBody @Valid VerifyCodeDTO dto) {
        verifyAccountUseCase.execute(dto.login(), dto.code());
        return ApiResponseDTO.ok(null, "Account verified successfully!");
    }

}
