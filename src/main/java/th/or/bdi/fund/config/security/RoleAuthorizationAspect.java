package th.or.bdi.fund.config.security;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import th.or.bdi.fund.service.currentuser.CurrentUserService;

/**
 * AOP Aspect สำหรับตรวจสอบ role authorization
 * ทำงานร่วมกับ @RequireRole annotation
 */
@Aspect
@Component
public class RoleAuthorizationAspect {

    @Autowired
    private CurrentUserService currentUserService;

    /**
     * Around advice สำหรับ method ที่มี @RequireRole annotation
     */
    @Around("@annotation(requireRole)")
    public Object checkRole(ProceedingJoinPoint joinPoint, RequireRole requireRole) throws Throwable {
        // ตรวจสอบ role ก่อนเรียก method
        currentUserService.requireRoles(requireRole.value(), requireRole.requireAll());

        // ถ้าผ่านการตรวจสอบแล้ว ให้เรียก method ต่อไป
        return joinPoint.proceed();
    }

    /**
     * Around advice สำหรับ class ที่มี @RequireRole annotation
     */
    @Around("@within(requireRole)")
    public Object checkClassRole(ProceedingJoinPoint joinPoint, RequireRole requireRole) throws Throwable {
        // ตรวจสอบว่า method นี้มี @RequireRole annotation หรือไม่
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        RequireRole methodRequireRole = signature.getMethod().getAnnotation(RequireRole.class);

        // ถ้า method มี annotation อยู่แล้ว ให้ข้าม (จะถูกจัดการโดย method-level
        // advice)
        if (methodRequireRole != null) {
            return joinPoint.proceed();
        }

        // ตรวจสอบ role ตาม class-level annotation
        currentUserService.requireRoles(requireRole.value(), requireRole.requireAll());

        return joinPoint.proceed();
    }
}
