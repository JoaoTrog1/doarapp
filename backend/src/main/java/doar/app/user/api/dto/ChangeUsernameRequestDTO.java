package doar.app.user.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangeUsernameRequestDTO(
        @NotBlank(message = "CREATE_USER_CREATE_USERNAME_NOT_BLANK")
        @Size(min = 3, max = 50, message = "CREATE_USER_USERNAME_SIZE")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "CREATE_USER_USERNAME_INVALID")
        String username
) {}
