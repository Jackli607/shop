package com.nancy.aspect;

import com.nancy.anno.GatewayRequiresPermissions;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 权限校验 AOP 切面
 * 仅网关来源的请求进行 Shiro 权限检查
 */
@Aspect
@Component
public class GatewayPermissionAspect {

    private static final Logger log = LoggerFactory.getLogger(GatewayPermissionAspect.class);

    @Around("@annotation(gatewayPerm)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, GatewayRequiresPermissions gatewayPerm) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();
        String source = request.getHeader("X-Request-Source");

        if ("gateway-service".equalsIgnoreCase(source)) {
            Subject subject = SecurityUtils.getSubject();
            subject.checkPermission(gatewayPerm.value());
        } else {
            log.info("内部 Feign 调用，跳过权限校验: {}#{}",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName());
        }
        return joinPoint.proceed();
    }
}
