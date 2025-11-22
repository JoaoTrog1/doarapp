package doar.app.shared.scheduler;


import doar.app.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeletionSchedulerService {

    private final UserService userService;

    //@Scheduled(fixedDelay = 10000)
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void runPendingDeletion() {
        log.info("Starting pending user account deletion job...");
        userService.deletePendingUsers();
        log.info("Pending user account deletion job finished.");
    }
}
