package az.iktex.organization.structure.testders.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.event.Level;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    private static final String MASK = "***";
    // password, oldPassword, newPassword, accessToken, refreshToken və s.
    private static final Pattern SENSITIVE_NAME = Pattern.compile("(?i).*(password|secret|token).*");
    // record-un toString()-i: UserRequest[email=..., password=...]
    private static final Pattern SENSITIVE_FIELD = Pattern.compile("(?i)(\\w*(?:password|secret|token)\\w*)=[^,\\])]*");

    @Pointcut("within(az.iktex.organization.structure.testders.controller..*)")
    public void controllerLayer() {
    }

    @Pointcut("within(az.iktex.organization.structure.testders.service..*)")
    public void serviceLayer() {
    }

    @Around("controllerLayer() || serviceLayer()")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Class<?> type = signature.getDeclaringType();
        String method = type.getSimpleName() + "." + signature.getName();
        Level level = type.isAnnotationPresent(RestController.class) ? Level.INFO : Level.DEBUG;

        log.atLevel(level).log("--> {} args={}", method, formatArgs(signature.getParameterNames(), pjp.getArgs()));
        long start = System.nanoTime();
        try {
            Object result = pjp.proceed();
            log.atLevel(level).log("<-- {} ({} ms)", method, elapsedMs(start));
            return result;
        } catch (Throwable ex) {
            // stack trace-i handler yazır. Xətanı udmuruq, yoxsa GlobalExceptionHandler onu görməz
            log.atLevel(level).log("<x- {} ({} ms) {}: {}",
                    method, elapsedMs(start), ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }
    }

    private List<String> formatArgs(String[] names, Object[] args) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            boolean sensitive = names != null && SENSITIVE_NAME.matcher(names[i]).matches();
            result.add(sensitive ? MASK : SENSITIVE_FIELD.matcher(String.valueOf(args[i])).replaceAll("$1=" + MASK));
        }
        return result;
    }

    private long elapsedMs(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }
}
