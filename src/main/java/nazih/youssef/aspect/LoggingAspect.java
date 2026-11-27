package nazih.youssef.aspect;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class LoggingAspect {
    private static final Logger LOGGER = Logger.getLogger(LoggingAspect.class.getName());

    @Pointcut("execution(* nazih.youssef..*(..)) && !within(nazih.youssef.aspect..*) && !within(nazih.youssef.security..*) && !cflow(execution(String *.toString()))")
    public void allMethods() {
    }

    @Pointcut("allMethods() && !within(nazih.youssef.Main)")
    public void applicationMethods() {
    }

    @Around("allMethods() && !cflowbelow(applicationMethods())")
    public Object traceEntry(ProceedingJoinPoint point) throws Throwable {
        return trace(point, Level.INFO);
    }

    @Around("allMethods() && cflowbelow(applicationMethods())")
    public Object traceNested(ProceedingJoinPoint point) throws Throwable {
        return trace(point, Level.FINE);
    }

    private Object trace(ProceedingJoinPoint point, Level level) throws Throwable {
        if (!LOGGER.isLoggable(level))
            return point.proceed();
        String operation = point.getSignature().toShortString();
        long start = System.nanoTime();
        LOGGER.log(level, () -> "Before " + operation + " " + Arrays.deepToString(point.getArgs()));
        try {
            return point.proceed();
        } finally {
            long micros = TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - start);
            LOGGER.log(level, () -> "After " + operation + " (" + micros + " us)");
        }
    }
}
