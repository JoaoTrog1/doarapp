package doar.app.auth.api.dto;

import doar.app.shared.log.Masked;

import java.util.UUID;

public record LoginResponseDTO(
        UUID id,
        String name,
        @Masked
        String accessToken,
        @Masked
        String refreshToken
) {}
