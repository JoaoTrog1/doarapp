package doar.app.auth.api.dto;

import doar.app.shared.log.Masked;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LoginRequestDTO(
        @NotBlank(message = "LOGIN_REQUEST_LOGIN_NOT_BLANK")
        String login,
        @NotBlank(message = "LOGIN_REQUEST_PASSWORD_NOT_BLANK")
        @Masked
        String password,
        @NotNull(message = "LOGIN_REQUEST_DEVICE_INFO_NOT_NULL")
        @Valid
        DeviceInfoDTO deviceInfo
){}

