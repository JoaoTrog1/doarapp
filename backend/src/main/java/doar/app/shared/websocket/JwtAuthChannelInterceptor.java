package doar.app.shared.websocket;

import doar.app.shared.token.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Objects;
import java.util.UUID;

@Component @RequiredArgsConstructor
public class JwtAuthChannelInterceptor implements ChannelInterceptor {

    private final TokenService tokenService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                try {
                    UUID userId = tokenService.getUserIdFromToken(token);
                    UUID deviceId = tokenService.getDeviceIdFromToken(token);

                    String principalName = userId.toString();

                    String userDeviceKey = userId + "::" + deviceId;
                    Objects.requireNonNull(accessor.getSessionAttributes()).put("userDeviceKey", userDeviceKey);


                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            principalName,
                            null,
                            java.util.Collections.emptyList()
                    );

                    accessor.setUser(authentication);

                } catch (Exception e) {
                    throw new RuntimeException("Falha na autenticação do WebSocket: " + e.getMessage());
                }
            } else {
                throw new RuntimeException("Header de Autorização ausente ou mal formatado.");
            }
        }
        return message;
    }
}
