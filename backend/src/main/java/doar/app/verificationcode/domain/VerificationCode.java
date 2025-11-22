package doar.app.verificationcode.domain;

import doar.app.user.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Getter @NoArgsConstructor
@Entity @Table(name = "tb_verification_code")
public class VerificationCode {

    private static final int CODE_LENGTH = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String code;

    private String payload;

    @CreationTimestamp
    @Column(name = "requested_at", nullable = false, updatable = false)
    private Instant requestedAt;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationCodeType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private VerificationCode(User user, VerificationCodeType type, String payload) {
        this.user = Objects.requireNonNull(user, "User cannot be null.");
        this.type = Objects.requireNonNull(type, "Type cannot be null.");
        this.payload = payload;
        this.code = generateRandomCode();
        this.expiresAt = Instant.now().plus(type.getExpiration());
    }

    public static VerificationCode create(User user, VerificationCodeType type, String payload) {
        return new VerificationCode(user, type, payload);
    }

    public boolean isValid(String codeToVerify) {
        if (this.usedAt != null) {
            return false;
        }
        if (Instant.now().isAfter(this.expiresAt)) {
            return false;
        }
        return MessageDigest.isEqual(this.code.getBytes(), codeToVerify.getBytes());
    }

    public void markAsUsed() {
        if (this.usedAt != null) {
            throw new IllegalStateException("This verification code has already been used.");
        }
        this.usedAt = Instant.now();
    }

    private String generateRandomCode() {
        int number = ThreadLocalRandom.current().nextInt(0, 1_000_000);
        return String.format("%0" + CODE_LENGTH + "d", number);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VerificationCode that = (VerificationCode) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : getClass().hashCode();
    }
}
