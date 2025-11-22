package doar.app.shared.token;

import doar.app.shared.security.UserDetailsImp;

import java.util.UUID;

public interface TokenService {

    /**
     * Generates an access token for a given user.
     *
     * @param user     The user details.
     * @param deviceId The unique identifier of the device for which the session is being created.
     * @return A string representing the access token.
     */
    String generateAccessToken(UserDetailsImp user, UUID deviceId);

    /**
     * Generates a pair of access and refresh tokens for a given user.
     *
     * @param user     The user details.
     * @param deviceId The unique identifier of the device for which the session is being created.
     * @return A TokenPair object containing both tokens.
     */
    TokenPair generateTokenPair(UserDetailsImp user, UUID deviceId);

    /**
     * Validates a token and extracts its "subject" (usually the username).
     * If the token is invalid or expired, it should throw an exception.
     *
     * @param token The token string to be validated.
     * @return The subject of the token.
     */
    String getSubjectFromToken(String token);

    /**
     * Extracts the user ID (from the 'uid' claim) from a JWT without full validation.
     *
     * @param token The token string to inspect.
     * @return The user's {@link UUID}.
     */
    UUID getUserIdFromToken(String token);

    /**
     * Validates the structure, signature, and expiration of an access token.
     *
     * @param token The access token string to validate.
     * @return {@code true} if the token is a valid access token, {@code false} otherwise.
     */
    boolean isAccessTokenValid(String token);

    /**
     * Validates a refresh token against both its cryptographic integrity and its presence
     * in the cache, ensuring it represents a valid user session.
     *
     * @param token The refresh token string to validate.
     * @return {@code true} if the token is valid and matches the cached token, {@code false} otherwise.
     */
    boolean isRefreshTokenValid(String token);

    /**
     * Revokes a user's session by deleting their refresh token from the cache.
     * This is essential for implementing a secure logout feature.
     *
     * @param user The user details.
     */
    void revokeRefreshToken(UserDetailsImp user);

    /**
     * Validates an access token and extracts the principal's details.
     * This method checks the signature, expiration, and token type.
     *
     * @param token The access token string to validate.
     * @return A {@link TokenPrincipal} containing the user's data.
     */
    TokenPrincipal getPrincipalFromAccessToken(String token);

    /**
     * Extracts the Device ID (deviceId) from a JWT.
     *
     * @param token The JWT token as a String.
     * @return The device's UUID extracted from the token.
     */
    UUID getDeviceIdFromToken(String token);
}
