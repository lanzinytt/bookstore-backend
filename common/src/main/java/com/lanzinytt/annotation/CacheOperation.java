package com.lanzinytt.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 缓存操作注解
 * 用于标注需要进行缓存操作的方法
 * 
 * 使用方式：
 * - SELECT/QUERY: 先检查缓存，缓存存在则返回缓存数据，否则查询数据库
 * - INSERT: 不缓存
 * - UPDATE: 清除相关缓存
 * - DELETE: 清除相关缓存
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CacheOperation {

    /**
     * 操作类型：SELECT, INSERT, UPDATE, DELETE
     */
    OperationType type() default OperationType.SELECT;

    /**
     * 缓存 key 的静态前缀
     * 例如：book:, customer:
     * 最终 key = keyPrefix + keySpEl (SpEL 解析结果)
     */
    String keyPrefix();

    /**
     * SpEL 动态表达式，用于构建缓存 key 的动态部分
     * 例如：#id, #entity.id
     * 仅在 useSpEl = true 时生效
     */
    String keySpEl() default "";

    /**
     * 是否启用 SpEL 表达式解析
     * 当 useSpEl = true 时，keySpEl 会被解析为动态值拼接到 keyPrefix 后
     */
    boolean useSpEl() default false;

    /**
     * 缓存过期时间（单位：秒），仅对 SELECT 操作有效
     * 默认 3600 秒（1小时）
     */
    long expire() default 3600;

    enum OperationType {
        SELECT, INSERT, UPDATE, DELETE
    }
}
