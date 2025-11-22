package doar.app.userdevice.domain;

import doar.app.user.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(name = "tb_user_device")
public class UserDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "device_id", nullable = false)
    private final UUID deviceId;

    @Column(name = "push_token", nullable = false, unique = true)
    private final String pushToken;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private final Instant createdAt;

    @Column(nullable = false)
    private Instant lastLoginAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "operating_system", nullable = false)
    private final OperatingSystem operatingSystem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private final User user;

    protected UserDevice() {
        this.id = null;
        this.deviceId = null;
        this.pushToken = null;
        this.createdAt = null;
        this.operatingSystem = null;
        this.user = null;
    }

    private UserDevice(UUID deviceId, String pushToken, OperatingSystem operatingSystem,  User user) {
        if (deviceId == null) {
            throw new IllegalArgumentException("Device id cannot be null or blank.");
        }
        if (pushToken == null || pushToken.isBlank()) {
            throw new IllegalArgumentException("Push token cannot be null or blank.");
        }
        this.deviceId = deviceId;
        this.user = Objects.requireNonNull(user, "User cannot be null.");
        this.operatingSystem = Objects.requireNonNull(operatingSystem, "Operating system cannot be null.");
        this.pushToken = pushToken;
        this.createdAt = Instant.now();
        this.lastLoginAt = this.createdAt;
    }

    public static UserDevice registerNewDevice(UUID deviceId, String pushToken, OperatingSystem operatingSystem, User user) {
        return new UserDevice(deviceId, pushToken, operatingSystem, user);
    }

    public void updateLastLogin() {
        this.lastLoginAt = Instant.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDevice that = (UserDevice) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : getClass().hashCode();
    }
}
