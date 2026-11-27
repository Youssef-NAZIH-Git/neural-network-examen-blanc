package nazih.youssef.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

import nazih.youssef.security.SecuredByAspect;
import nazih.youssef.security.SecurityContext;

@Aspect
@DeclarePrecedence("AuthorizationAspect, LoggingAspect")
public class AuthorizationAspect {
    private final SecurityContext security = SecurityContext.getInstance();

    @Around(value = "execution(* *(..)) && @annotation(rule)", argNames = "point,rule")
    public Object authorize(ProceedingJoinPoint point, SecuredByAspect rule) throws Throwable {
        for (String role : rule.roles()) {
            if (security.hasRole(role))
                return point.proceed();
        }
        throw new SecurityException("Access denied: " + point.getSignature().getName());
    }
}
