package doar.app.user.domain;

import doar.app.offer.domain.Offer;
import doar.app.offerrequest.domain.OfferRequest;
import doar.app.user.api.dto.CreateUserDTO;
import doar.app.user.api.dto.UpdateUserDTO;
import doar.app.userdevice.domain.OperatingSystem;
import doar.app.userdevice.domain.UserDevice;
import doar.app.verificationcode.domain.VerificationCode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Getter @NoArgsConstructor
@EqualsAndHashCode(of = "id")
@Entity @Table(name = "tb_user")
//@SQLDelete(sql = "UPDATE tb_user SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
//@SQLRestriction("deleted_at IS NULL")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "profile_picture")
    private String profilePicture;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "confirmed_account", nullable = false)
    private boolean confirmedAccount = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.USER;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;


    @Column(name = "requested_deletion_at")
    private Instant requestedDeletionAt;

    @OneToMany(mappedBy = "owner")
    private Set<Offer> offers = new LinkedHashSet<>();

    @OneToMany(mappedBy = "requester")
    private Set<OfferRequest> offerRequests = new LinkedHashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserDevice> userDevices = new LinkedHashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<VerificationCode> verificationCodes = new LinkedHashSet<>();

    private User(String name, String email, String username, String hashedPassword, LocalDate birthDate) {
        this.name = name;
        this.email = email;
        this.username = username;
        this.password = hashedPassword;
        this.birthDate = birthDate;
    }

    public static User create(CreateUserDTO dto, String hashedPassword) {
        return new User(
                dto.name(),
                dto.email(),
                dto.username(),
                hashedPassword,
                dto.birthDate()
        );
    }

    public void updateInfo(UpdateUserDTO dto) {
        if (StringUtils.hasText(dto.name())) {
            this.name = dto.name();
        }
        if (dto.birthDate() != null) {
            this.birthDate = dto.birthDate();
        }
    }

    public void confirmAccount() {
        if (this.confirmedAccount) {
            throw new IllegalStateException("Account is already confirmed.");
        }
        this.confirmedAccount = true;
    }

    public void changePassword(String newHashedPassword) {
        if (!StringUtils.hasText(newHashedPassword)) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.password = newHashedPassword;
    }

    public void registerOrUpdateDevice(UUID deviceId, String pushToken, OperatingSystem operatingSystem) {
        Optional<UserDevice> existingDeviceOpt = this.userDevices.stream()
                .filter(device -> device.getDeviceId().equals(deviceId))
                .findFirst();

        if (existingDeviceOpt.isPresent()) {
            UserDevice device = existingDeviceOpt.get();
            device.updateLastLogin();
        } else {
            UserDevice newDevice = UserDevice.registerNewDevice(deviceId, pushToken, operatingSystem, this);
            this.userDevices.add(newDevice);
        }
    }

    public void removeDevice(UUID deviceId) {
        this.userDevices.removeIf(device -> device.getDeviceId().equals(deviceId));
    }

    public void updateEmail(String newEmail) {
        this.email = newEmail;
    }

    public void updateUsername(String newUsername) {
        this.username = newUsername;
    }

    public void requestDeletion() {
        if (this.requestedDeletionAt != null) {
            throw new IllegalStateException("Account deletion has already been requested.");
        }
        this.requestedDeletionAt = Instant.now();
    }

    public void cancelDeletionRequest() {
        if (this.requestedDeletionAt == null) {
            throw new IllegalStateException("No account deletion request is pending to be cancelled.");
        }
        this.requestedDeletionAt = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
