package doar.app.shared.security;

import doar.app.shared.exception.JwtException;
import doar.app.shared.token.TokenPrincipal;
import doar.app.shared.token.TokenService;
import doar.app.user.domain.UserRole;
import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    public SecurityFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String token = recoveryToken(request);
        if (token != null) {
            try {
                TokenPrincipal principal = tokenService.getPrincipalFromAccessToken(token);

                UserRole role = principal.authorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(s -> s.startsWith("ROLE_"))
                        .map(s -> s.substring(5))
                        .findFirst()
                        .map(UserRole::valueOf)
                        .orElseThrow(() -> new JwtException("Role not found in token authorities."));

                UserDetailsImp userDetails = new UserDetailsImp(
                        principal.id(),
                        principal.email(),
                        role,
                        principal.deviceId(),
                        principal.authorities()
                );

                var auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);

                log.debug("User authenticated successfully. User ID: {}, Path: {}", principal.id(), request.getRequestURI());
            } catch (JwtException e) {
                log.warn("Invalid JWT token received: {}. Path: {}", e.getMessage(), request.getRequestURI());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private String recoveryToken(HttpServletRequest httpServletRequest) {
        var authHeader = httpServletRequest.getHeader("Authorization");
        if (authHeader == null) return null;
        return authHeader.replace("Bearer ", "");
    }
}