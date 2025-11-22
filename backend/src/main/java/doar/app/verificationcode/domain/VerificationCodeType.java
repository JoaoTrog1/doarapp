package doar.app.verificationcode.domain;

import lombok.Getter;

import java.time.Duration;

@Getter
public enum VerificationCodeType {
    CONFIRM_ACCOUNT(Duration.ofHours(24)),
    RECOVERY_ACCOUNT(Duration.ofMinutes(15)),
    CHANGE_EMAIL(Duration.ofMinutes(30));

    private final Duration expiration;

    VerificationCodeType(Duration expiration) {
        this.expiration = expiration;
    }
}
