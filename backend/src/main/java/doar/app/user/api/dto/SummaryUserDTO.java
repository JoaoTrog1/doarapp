package doar.app.user.api.dto;

import java.util.UUID;

public record SummaryUserDTO(
        UUID id,
        String name
) { }
