package doar.app.message.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MessageDTO(
        UUID id,
        String message,
        OffsetDateTime sentAt,
        UUID senderId,
        String senderName
) {
}
