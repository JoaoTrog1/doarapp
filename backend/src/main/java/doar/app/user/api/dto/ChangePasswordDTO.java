package doar.app.user.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordDTO(
        @NotBlank(message = "CHANGE_CURRENT_PASSWORD_NOT_BLANK")
        String currentPassword,
        @NotBlank(message = "CHANGE_NEW_PASSWORD_NOT_BLANK")
        @Size(min = 8, max = 255, message = "CHANGE_NEW_PASSWORD_SIZE")
        String newPassword
) {}
