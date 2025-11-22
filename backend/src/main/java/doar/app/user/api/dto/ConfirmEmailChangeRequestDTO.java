package doar.app.user.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmEmailChangeRequestDTO(
        @NotBlank(message = "Confirmation code is required")
        @Size(min = 6, max = 6, message = "Code must be 6 digits")
        String code
) {}
