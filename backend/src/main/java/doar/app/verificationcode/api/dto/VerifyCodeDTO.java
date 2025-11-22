package doar.app.verificationcode.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerifyCodeDTO(
        @NotBlank(message = "VERIFY_CODE_LOGIN_NOT_BLANK")
        String login,
        @NotBlank(message = "VERIFY_CODE_CODE_NOT_BLANK")
        @Size(min = 6, max = 6, message = "VERIFY_CODE_CODE_SIZE_INVALID")
        String code
) {}
