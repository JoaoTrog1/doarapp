package doar.app.userdevice.service;

import doar.app.auth.service.UserLoginEvent;
import doar.app.auth.service.UserLogoutEvent;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserDeviceEventListener {

    private final UserRepository userRepository;

    @EventListener
    @Transactional
    public void handleUserLogin(UserLoginEvent event) {
        User user = userRepository.findById(event.principal().getId())
                .orElseThrow(() -> new IllegalStateException("User from login event not found in database."));

        var deviceInfo = event.deviceInfo();

        user.registerOrUpdateDevice(
                deviceInfo.deviceId(),
                deviceInfo.pushToken(),
                deviceInfo.operatingSystem()
        );

        userRepository.save(user);
    }


    @EventListener
    @Transactional
    public void handleUserLogout(UserLogoutEvent event) {
        User user = userRepository.findById(event.principal().getId())
                .orElseThrow(() -> new IllegalStateException("User from logout event not found in database."));
        UUID deviceId = event.deviceId();
        user.removeDevice(deviceId);
        userRepository.save(user);
    }

}
