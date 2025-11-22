package doar.app.shared.ratelimit;

import doar.app.shared.cache.CacheService;
import doar.app.shared.exception.TooManyRequestsException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitingAspect {

    private final CacheService cacheService;
    private final HttpServletRequest request;

    @Around("@annotation(rateLimit)")
    public Object rateLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String ipAddress = request.getRemoteAddr();
        String key = "rate-limit:" + joinPoint.getSignature().toShortString() + ":" + ipAddress;

        Long currentCount = cacheService.increment(key);

        if (currentCount != null && currentCount == 1) {
            cacheService.expire(key, rateLimit.perSeconds(), TimeUnit.SECONDS);
        }

        if (currentCount != null && currentCount > rateLimit.requests()) {
            throw new TooManyRequestsException("Too many requests from this IP. Please try again later.");
        }

        return joinPoint.proceed();
    }
}