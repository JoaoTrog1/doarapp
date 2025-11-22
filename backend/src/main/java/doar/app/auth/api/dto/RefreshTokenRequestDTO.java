package doar.app.auth.api.dto;

import doar.app.shared.log.Masked;
import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDTO(
        @NotBlank(message = "REFRESH_TOKEN_REQUEST_REFRESH_TOKEN_NOT_BLANK")
        @Masked
        String refreshToken
) {
}
