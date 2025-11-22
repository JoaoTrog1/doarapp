package doar.app.auth.api.dto;

import doar.app.userdevice.domain.OperatingSystem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeviceInfoDTO(
        @NotNull(message = "DEVICE_INFO_DEVICE_ID_NOT_NULL")
        UUID deviceId,
        @NotBlank(message = "DEVICE_INFO_PUSH_TOKEN_NOT_BLANK")
        String pushToken,
        @NotNull(message = "DEVICE_INFO_OPERATIONAL_SYSTEM_NOT_NULL")
        OperatingSystem operatingSystem
) { }

