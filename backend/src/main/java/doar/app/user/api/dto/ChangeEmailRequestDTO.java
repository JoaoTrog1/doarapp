package doar.app.user.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ChangeEmailRequestDTO(
        @NotBlank(message = "CHANGE_USER_EMAIL_NOT_BLANK")
        @Email(message = "CHANGE_USER_EMAIL_INVALID")
        String email
) {}
