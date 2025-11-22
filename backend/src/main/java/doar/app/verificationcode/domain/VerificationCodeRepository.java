package doar.app.verificationcode.domain;

import doar.app.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VerificationCodeRepository extends JpaRepository<VerificationCode, UUID> {
    Optional<VerificationCode> findFirstByUserAndTypeOrderByRequestedAtDesc(User user, VerificationCodeType type);
}
