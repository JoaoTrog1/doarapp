package doar.app.shared.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorDTO(
        int status,
        String code,
        String path,
        Object details
) {}