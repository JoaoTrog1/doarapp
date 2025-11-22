package doar.app.user.domain;

import java.time.Instant;

public interface UserStatusProjection {
    Instant getDeleted_at();
}