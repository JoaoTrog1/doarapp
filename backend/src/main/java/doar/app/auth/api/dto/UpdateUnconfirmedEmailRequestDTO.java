package doar.app.auth.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUnconfirmedEmailRequestDTO(
        @NotBlank(message = "UPDATE_UNCONFIRMED_EMAIL_CURRENT_EMAIL_NOT_BLANK")
        @Email(message = "UPDATE_UNCONFIRMED_EMAIL_CURRENT_EMAIL_INVALID")
        String currentEmail,

        @NotBlank(message = "UPDATE_UNCONFIRMED_EMAIL_PASSWORD_NOT_BLANK")
        String password,

        @NotBlank(message = "UPDATE_UNCONFIRMED_EMAIL_NEW_EMAIL_NOT_BLANK")
        @Email(message = "UPDATE_UNCONFIRMED_EMAIL_NEW_EMAIL_INVALID")
        String newEmail
) {}