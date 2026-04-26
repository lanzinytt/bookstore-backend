package com.lanzinytt.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.context.BaseContext;
import com.lanzinytt.exception.BaseException;

import lombok.extern.slf4j.Slf4j;

/**
 * 管理员权限验证 AOP 切面
 * 拦截所有被 @AdminOnly 注解标记的方法或类，自动校验当前用户角色权限
 * 若角色权限值低于注解要求，则抛出 BaseException 交由全局异常处理器返回 403
 */
@Aspect
@Component
@Slf4j
public class AdminOnlyAspect {

    @Around("@within(com.lanzinytt.annotation.AdminOnly) || @annotation(com.lanzinytt.annotation.AdminOnly)")
    public Object checkAdminPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        // 1. 优先获取方法上的 @AdminOnly 注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AdminOnly adminOnly = signature.getMethod().getAnnotation(AdminOnly.class);

        // 2. 如果方法上没有，则获取类上的 @AdminOnly 注解
        if (adminOnly == null) {
            adminOnly = joinPoint.getTarget().getClass().getAnnotation(AdminOnly.class);
        }

        // 3. 没有注解则直接放行（理论上不会发生，因为 pointcut 已拦截）
        if (adminOnly == null) {
            return joinPoint.proceed();
        }

        // 4. 获取当前用户角色
        Integer currentRole = BaseContext.getCurrentRole();
        int requiredRole = adminOnly.value();

        log.debug("权限检查 - 需要角色值: {}, 当前角色值: {}", requiredRole, currentRole);

        // 5. 权限校验：角色为 null 或低于要求则拒绝
        if (currentRole == null || currentRole < requiredRole) {
            log.warn("权限不足: 需要角色值 {}, 实际角色值 {}", requiredRole, currentRole);
            throw new BaseException("权限不足，需要管理员级别 " + requiredRole + "，当前级别 " + currentRole);
        }

        // 6. 权限通过，执行原方法
        return joinPoint.proceed();
    }
}
