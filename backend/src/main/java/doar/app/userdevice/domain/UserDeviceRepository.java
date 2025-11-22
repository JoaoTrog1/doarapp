package doar.app.userdevice.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

public interface UserDeviceRepository extends JpaRepository<UserDevice, UUID> {
    @Transactional
    void deleteByPushToken(String pushToken);
    Set<UserDevice> findByUserId(UUID userId);
}
