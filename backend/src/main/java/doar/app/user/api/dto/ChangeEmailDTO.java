package doar.app.user.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ChangeEmailDTO(
        @NotBlank(message = "CHANGE_EMAIL_NEW_EMAIL_NOT_BLANK")
        @Email(message = "CHANGE_EMAIL_NEW_EMAIL_INVALID")
        String newEmail
) {}
