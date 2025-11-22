package doar.app.shared.security;

import org.springframework.security.core.GrantedAuthority;
import java.util.Collection;
import java.util.UUID;

public record UserPrincipal(
        UUID id,
        String email,
        Collection<? extends GrantedAuthority> authorities
) {
}