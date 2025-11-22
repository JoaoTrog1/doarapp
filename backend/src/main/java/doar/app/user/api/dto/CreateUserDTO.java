package doar.app.user.api.dto;

import doar.app.shared.log.Masked;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateUserDTO(

        @NotBlank(message = "CREATE_USER_NAME_NOT_BLANK")
        @Size(min = 3, max = 100, message = "CREATE_USER_NAME_SIZE")
        String name,

        @NotBlank(message = "CREATE_USER_CREATE_USERNAME_NOT_BLANK")
        @Size(min = 3, max = 50, message = "CREATE_USER_USERNAME_SIZE")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "CREATE_USER_USERNAME_INVALID")
        String username,

        @NotBlank(message = "CREATE_USER_PASSWORD_NOT_BLANK")
        @Size(min = 8, max = 255, message = "CREATE_USER_PASSWORD_SIZE")
        @Masked
        String password,

        @NotBlank(message = "CREATE_USER_EMAIL_NOT_BLANK")
        @Email(message = "CREATE_USER_EMAIL_INVALID")
        String email,

        @NotNull(message = "CREATE_USER_BIRTH_DATE_NOT_NULL")
        @Past(message = "CREATE_USER_BIRTH_DATE_NOT_IN_PAST")
        LocalDate birthDate

) { }
