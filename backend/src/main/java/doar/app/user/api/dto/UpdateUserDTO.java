package doar.app.user.api.dto;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateUserDTO(
        @Size(min = 3, max = 100, message = "UPDATE_USER_NAME_SIZE")
        String name,

        @Past(message = "UPDATE_USER_BIRTH_DATE")
        LocalDate birthDate
) {
}
