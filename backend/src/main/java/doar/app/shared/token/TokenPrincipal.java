package doar.app.shared.token;

import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.UUID;

public record TokenPrincipal(
        UUID id,
        String email,
        UUID deviceId,
        List<? extends GrantedAuthority> authorities
) {
}