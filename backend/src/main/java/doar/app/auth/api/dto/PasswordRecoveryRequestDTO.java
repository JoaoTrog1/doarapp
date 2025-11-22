package doar.app.auth.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PasswordRecoveryRequestDTO(
        @NotBlank(message = "Email or username is required")
        String identifier
) {}