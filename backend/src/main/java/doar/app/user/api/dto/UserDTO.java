package doar.app.user.api.dto;

import doar.app.user.domain.User;
import doar.app.user.domain.UserRole;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record UserDTO(
        UUID id,
        String name,
        String username,
        String email,
        String profilePicture,
        LocalDate birthDate,
        boolean confirmedAccount,
        UserRole role,
        Instant createdAt,
        Instant deletedAt,
        Instant requestedDeletionAt
) {
    public UserDTO(User user){
        this(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getProfilePicture(),
                user.getBirthDate(),
                user.isConfirmedAccount(),
                user.getRole(),
                user.getCreatedAt(),
                user.getDeletedAt(),
                user.getRequestedDeletionAt()
        );
    }
}






