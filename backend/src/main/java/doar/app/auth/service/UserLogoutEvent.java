package doar.app.auth.service;

import doar.app.shared.security.UserDetailsImp;

import java.util.UUID;

public record UserLogoutEvent(
        UserDetailsImp principal,
        UUID deviceId
) {
}
