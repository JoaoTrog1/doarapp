package doar.app.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor @Builder
public class NotificationPayload {
    private String title;
    private String body;
    private String type;
    private Map<String, String> data;
}
