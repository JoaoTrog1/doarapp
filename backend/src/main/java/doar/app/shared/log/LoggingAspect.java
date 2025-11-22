package doar.app.shared.log;


import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class LoggingAspect {


    @Pointcut("execution(public * doar.app..*Controller.*(..))")
    public void controllerMethods() {}


    @Pointcut("execution(public * doar.app..*UseCase.*(..))")
    public void useCaseMethods() {}


    @Around("controllerMethods() || useCaseMethods()")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();

        log.info("==> Enter: {}.{}()", className, methodName);
        if (log.isDebugEnabled()) {
            String argsAsString = Arrays.stream(joinPoint.getArgs())
                    .map(ObjectLogMasker::mask)
                    .collect(Collectors.joining(", "));
            log.debug("    -> with args: [{}]", argsAsString);
        }

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            log.info("<== Exit: {}.{}() executed in {}ms", className, methodName, duration);
            if (log.isDebugEnabled()) {
                String resultAsString = ObjectLogMasker.mask(result);
                log.debug("    <- with result: {}", resultAsString);
            }
            return result;
        } catch (Throwable t) {
            log.error("!!! Exception in {}.{}(): {}", className, methodName, t.getMessage());
            throw t;
        }
    }
}