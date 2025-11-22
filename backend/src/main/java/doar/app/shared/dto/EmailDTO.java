package doar.app.shared.dto;

public record EmailDTO(
        String id,
        String to,
        String subject,
        String content,
        boolean isHtmlContent
) {}
