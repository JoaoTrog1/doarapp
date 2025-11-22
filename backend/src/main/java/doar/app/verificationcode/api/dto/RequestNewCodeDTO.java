package doar.app.verificationcode.api.dto;

import jakarta.validation.constraints.NotBlank;

public record RequestNewCodeDTO(
        @NotBlank(message = "REQUEST_NEW_CODE_LOGIN_NOT_BLANK")
        String login
) {
}
