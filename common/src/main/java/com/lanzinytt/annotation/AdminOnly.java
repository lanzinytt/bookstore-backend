package com.lanzinytt.annotation;

import java.lang.annotation.*;

/**
 * 管理员权限验证注解
 * 可用于类或方法上，AdminOnlyAspect 切面会根据当前用户的 role 与注解值进行比较
 * 若 role < @AdminOnly(value) 则抛出 BaseException，由全局异常处理器统一处理
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AdminOnly {
    /**
     * 所需的最低角色权限值
     * 0 = 普通用户
     * 1 = 普通管理员
     * 2 = 超级管理员
     */
    int value() default 1;
}
