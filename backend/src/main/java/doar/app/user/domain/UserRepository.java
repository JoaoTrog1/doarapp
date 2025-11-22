package doar.app.user.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
    @Query("SELECT u FROM User u WHERE u.email = :login OR u.username = :login")
    Optional<User> findByEmailOrUsername(@Param("login") String login);
    Optional<User> findByEmail(String email);
    boolean existsUserByEmail(String email);
    boolean existsUserByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    @Query(
            value = "SELECT u.deleted_at FROM tb_user u WHERE LOWER(u.email) = LOWER(:login) OR LOWER(u.username) = LOWER(:login)",
            nativeQuery = true
    )
    Optional<UserStatusProjection> findUserStatusByLogin(@Param("login") String login);

    List<User> findByRequestedDeletionAtBefore(Instant instant);
}
