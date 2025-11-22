package doar.app.shared.token;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import doar.app.shared.cache.CacheService;
import doar.app.shared.exception.JwtException;
import doar.app.shared.security.UserDetailsImp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class JwtAuth0Service implements TokenService {

    private final long accessTokenExpirationMinutes;
    private final long refreshTokenExpirationDays;
    private final Algorithm algorithm;
    private final CacheService cacheService;

    private static final String ISSUER = "doarapp";
    private static final String ACCESS_TOKEN_TYPE = "access";
    private static final String REFRESH_TOKEN_TYPE = "refresh";
    private static final String REFRESH_TOKEN_KEY_PREFIX = "refresh_token::user::";
    private static final String TOKEN_TYPE_CLAIM = "type";
    private static final String DEVICE_ID_CLAIM = "did";
    private static final String USER_ID_CLAIM = "uid";
    private static final String ROLES_CLAIM = "roles";

    public JwtAuth0Service(
            @Value("${api.security.token.secret}") String secret,
            @Value("${api.security.token.access-expiration-minutes}") long accessTokenExpirationMinutes,
            @Value("${api.security.token.refresh-expiration-days}") long refreshTokenExpirationDays,
            CacheService cacheService
    ) {
        this.accessTokenExpirationMinutes = accessTokenExpirationMinutes;
        this.refreshTokenExpirationDays = refreshTokenExpirationDays;
        this.algorithm = Algorithm.HMAC256(secret);
        this.cacheService = cacheService;
    }

    @Override
    public String generateAccessToken(UserDetailsImp user, UUID deviceId) {
        try {
            return JWT.create()
                    .withIssuer(ISSUER)
                    .withSubject(user.getUsername())
                    .withClaim(TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE)
                    .withClaim(ROLES_CLAIM, user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                    .withClaim(USER_ID_CLAIM, user.getId().toString())
                    .withClaim(DEVICE_ID_CLAIM, deviceId.toString())
                    .withExpiresAt(generateExpirationDate(accessTokenExpirationMinutes, TimeUnit.MINUTES))
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new JwtException("Error while generating access token.");
        }
    }

    private String generateRefreshToken(UserDetailsImp user, UUID deviceId) {
        try {
            return JWT.create()
                    .withIssuer(ISSUER)
                    .withSubject(user.getUsername())
                    .withClaim(TOKEN_TYPE_CLAIM, REFRESH_TOKEN_TYPE)
                    .withClaim(USER_ID_CLAIM, user.getId().toString())
                    .withClaim(DEVICE_ID_CLAIM, deviceId.toString())
                    .withExpiresAt(generateExpirationDate(refreshTokenExpirationDays, TimeUnit.DAYS))
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new JwtException("Error while generating refresh token.");
        }
    }

    @Override
    public TokenPair generateTokenPair(UserDetailsImp user, UUID deviceId) {
        String accessToken = generateAccessToken(user, deviceId);
        String refreshToken = generateRefreshToken(user, deviceId);
        String cacheKey = REFRESH_TOKEN_KEY_PREFIX + user.getId() + "::" + deviceId;
        cacheService.save(cacheKey, refreshToken, refreshTokenExpirationDays, TimeUnit.DAYS);
        return new TokenPair(accessToken, refreshToken);
    }

    @Override
    public String getSubjectFromToken(String token) {
        try {
            return JWT.decode(token).getSubject();
        } catch (JWTVerificationException exception) {
            throw new JwtException("Invalid token format.");
        }
    }

    @Override
    public boolean isAccessTokenValid(String token) {
        try {
            DecodedJWT decodedJWT = decode(token);
            String tokenType = decodedJWT.getClaim(TOKEN_TYPE_CLAIM).asString();
            return ACCESS_TOKEN_TYPE.equals(tokenType) && !decodedJWT.getExpiresAt().toInstant().isBefore(Instant.now());
        } catch (JWTVerificationException exception) {
            return false;
        }
    }

    @Override
    public boolean isRefreshTokenValid(String token) {
        try {
            DecodedJWT decodedJWT = decode(token);
            String tokenType = decodedJWT.getClaim(TOKEN_TYPE_CLAIM).asString();
            UUID userId = UUID.fromString(decodedJWT.getClaim(USER_ID_CLAIM).asString());
            String deviceId = decodedJWT.getClaim(DEVICE_ID_CLAIM).asString();

            boolean isTokenStructValid = REFRESH_TOKEN_TYPE.equals(tokenType) && !decodedJWT.getExpiresAt().toInstant().isBefore(Instant.now());

            if (!isTokenStructValid) {
                return false;
            }
            String cacheKey = REFRESH_TOKEN_KEY_PREFIX + userId + "::" + deviceId;
            String cachedToken = cacheService.find(cacheKey);

            return token.equals(cachedToken);
        } catch (JWTVerificationException exception) {
            return false;
        }
    }

    @Override
    public void revokeRefreshToken(UserDetailsImp user) {
        UUID userId = user.getId();
        UUID deviceId = user.getDeviceId();
        String cacheKey = REFRESH_TOKEN_KEY_PREFIX + userId + "::" + deviceId;
        cacheService.delete(cacheKey);
    }

    @Override
    public UUID getUserIdFromToken(String token) {
        try {
            String userIdAsString = JWT.decode(token).getClaim(USER_ID_CLAIM).asString();
            return UUID.fromString(userIdAsString);
        } catch (JWTVerificationException | IllegalArgumentException exception) {
            throw new JwtException("Could not get user ID from token.");
        }
    }

    @Override
    public TokenPrincipal getPrincipalFromAccessToken(String token) {
        try {
            DecodedJWT decodedJWT = this.decode(token);

            String tokenType = decodedJWT.getClaim(TOKEN_TYPE_CLAIM).asString();
            if (!ACCESS_TOKEN_TYPE.equals(tokenType)) {
                throw new JwtException("Invalid or expired access token.");
            }

            String email = decodedJWT.getSubject();
            UUID id = UUID.fromString(decodedJWT.getClaim(USER_ID_CLAIM).asString());
            List<String> roles = decodedJWT.getClaim(ROLES_CLAIM).asList(String.class);
            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();
            UUID deviceId = UUID.fromString(decodedJWT.getClaim(DEVICE_ID_CLAIM).asString());

            return new TokenPrincipal(id, email, deviceId, authorities);

        } catch (JWTVerificationException | IllegalArgumentException e) {
            throw new JwtException("Invalid access token.");
        }
    }

    @Override
    public UUID getDeviceIdFromToken(String token) {
        try {
            Claim deviceIdClaim = JWT.decode(token).getClaim(DEVICE_ID_CLAIM);
            if (deviceIdClaim.isMissing() || deviceIdClaim.isNull()) {
                throw new JwtException("Device ID not found in token.");
            }
            return UUID.fromString(deviceIdClaim.asString());
        } catch (JWTVerificationException | IllegalArgumentException exception) {
            throw new JwtException("Could not get device ID from token.");
        }
    }

    private DecodedJWT decode(String token) {
        return JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build()
                .verify(token);
    }

    private Instant generateExpirationDate(long amount, TimeUnit unit) {
        return LocalDateTime.now().plus(amount, unit.toChronoUnit()).toInstant(ZoneOffset.of("-03:00"));
    }

}
