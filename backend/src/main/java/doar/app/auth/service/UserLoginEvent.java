package doar.app.auth.service;

import doar.app.auth.api.dto.DeviceInfoDTO;
import doar.app.shared.security.UserDetailsImp;
import doar.app.shared.token.TokenPair;

public record UserLoginEvent(
        UserDetailsImp principal,
        TokenPair tokenPair,
        DeviceInfoDTO deviceInfo
) {
}

