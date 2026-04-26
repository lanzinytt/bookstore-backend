package com.lanzinytt.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

import lombok.extern.slf4j.Slf4j;

/**
 * 缓存操作 AOP 拦截器
 * 根据 @CacheOperation 注解自动处理缓存逻辑
 */
@Aspect
@Component
@Slf4j
public class CacheOperationAspect {

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private final SpelExpressionParser spelParser = new SpelExpressionParser();

    @Around("@annotation(cacheOp)")
    public Object cacheOperationAround(ProceedingJoinPoint joinPoint, CacheOperation cacheOp) throws Throwable {
        // 如果 Redis 未配置，直接执行原方法
        if (redisTemplate == null) {
            log.warn("Redis 未配置，@CacheOperation 注解将被忽略");
            return joinPoint.proceed();
        }

        OperationType opType = cacheOp.type();
        String keyPrefix = cacheOp.keyPrefix();

        // 解析缓存 key
        String cacheKey = resolveCacheKey(keyPrefix, joinPoint, cacheOp.useSpEl());

        log.debug("缓存操作 - 类型: {}, Key: {}", opType, cacheKey);

        switch (opType) {
            case SELECT:
                return handleSelect(joinPoint, cacheKey, cacheOp.expire());
            case UPDATE:
                return handleUpdateDelete(joinPoint, cacheKey);
            case DELETE:
                return handleUpdateDelete(joinPoint, cacheKey);
            case INSERT:
            default:
                return joinPoint.proceed();
        }
    }

    /**
     * 处理查询操作 - 先检查缓存
     */
    private Object handleSelect(ProceedingJoinPoint joinPoint, String cacheKey, long expire) throws Throwable {
        try {
            // 尝试从缓存获取
            Object cachedData = redisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                log.debug("缓存命中 - Key: {}", cacheKey);
                return cachedData;
            }
        } catch (Exception e) {
            log.warn("从缓存获取数据失败，Key: {}", cacheKey, e);
        }

        // 缓存未命中，执行原方法
        Object result = joinPoint.proceed();

        // 将结果存入缓存
        if (result != null) {
            try {
                redisTemplate.opsForValue().set(cacheKey, result, java.time.Duration.ofSeconds(expire));
                log.debug("数据已缓存 - Key: {}, 过期时间: {} 秒", cacheKey, expire);
            } catch (Exception e) {
                log.warn("缓存数据失败，Key: {}", cacheKey, e);
            }
        }

        return result;
    }

    /**
     * 处理更新/删除操作 - 清除缓存
     */
    private Object handleUpdateDelete(ProceedingJoinPoint joinPoint, String cacheKey) throws Throwable {
        try {
            // 清除缓存（支持通配符 key）
            redisTemplate.delete(redisTemplate.keys(cacheKey + "*"));
            log.debug("缓存已清除 - Key 前缀: {}", cacheKey);
        } catch (Exception e) {
            log.warn("清除缓存失败，Key: {}", cacheKey, e);
        }

        // 执行原方法
        return joinPoint.proceed();
    }

    /**
     * 解析缓存 key
     * 支持简单 key 和 SpEL 表达式
     */
    private String resolveCacheKey(String keyPrefix, ProceedingJoinPoint joinPoint, boolean useSpEl) {
        if (!useSpEl) {
            return keyPrefix;
        }

        try {
            // 获取方法参数名和值
            MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = methodSignature.getParameterNames();
            Object[] args = joinPoint.getArgs();

            // 构建 SpEL 评估上下文
            EvaluationContext context = new StandardEvaluationContext();
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }

            // 解析表达式
            return spelParser.parseExpression(keyPrefix).getValue(context, String.class);
        } catch (Exception e) {
            log.warn("SpEL 表达式解析失败，keyPrefix: {}", keyPrefix, e);
            return keyPrefix;
        }
    }
}
