package doar.app.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FcmMessage {
    private String fcmToken;
    private NotificationPayload payload;
}