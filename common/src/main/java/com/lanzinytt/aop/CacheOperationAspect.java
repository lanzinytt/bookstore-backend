package com.lanzinytt.aop;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 缓存操作 AOP 拦截器
 * 根据 @CacheOperation 注解自动处理缓存逻辑
 *
 * 序列化方案：
 * - 使用 StringRedisTemplate 存储 JSON 字符串
 * - 使用独立的 ObjectMapper（带 @class 类型信息和 JavaTimeModule）保证反序列化类型正确
 */
@Aspect
@Component
@Slf4j
public class CacheOperationAspect {

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    private final SpelExpressionParser spelParser = new SpelExpressionParser();

    /**
     * 独立的 ObjectMapper，专用于 Redis 缓存序列化
     * - JavaTimeModule: 支持 LocalDateTime
     * - NON_FINAL default-typing: 在 JSON 中嵌入 @class 类型信息，保证反序列化还原为原类型
     */
    private static final ObjectMapper objectMapper = new ObjectMapper();
    static {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );
    }

    @Around("@annotation(cacheOp)")
    public Object cacheOperationAround(ProceedingJoinPoint joinPoint, CacheOperation cacheOp) throws Throwable {
        // 如果 Redis 未配置，直接执行原方法
        if (stringRedisTemplate == null) {
            log.warn("Redis 未配置，@CacheOperation 注解将被忽略");
            return joinPoint.proceed();
        }

        OperationType opType = cacheOp.type();
        String keyPrefix = cacheOp.keyPrefix();
        String keySpEl = cacheOp.keySpEl();

        // 解析缓存 key
        String cacheKey = resolveCacheKey(keyPrefix, keySpEl, joinPoint, cacheOp.useSpEl());

        log.info("缓存操作 - 类型: {}, Key: {}", opType, cacheKey);

        switch (opType) {
            case SELECT:
                return handleSelect(joinPoint, cacheKey, cacheOp.expire());
            case UPDATE:
                return handleUpdateDelete(joinPoint, cacheKey);
            case DELETE:
                return handleUpdateDelete(joinPoint, cacheKey);
            case INSERT:
                return handleInsert(joinPoint, cacheKey, cacheOp.expire());
            default:
                return joinPoint.proceed();
        }
    }

    /**
     * 处理查询操作 - 先检查缓存
     */
    private Object handleSelect(ProceedingJoinPoint joinPoint, String cacheKey, long expire) throws Throwable {
        try {
            // 尝试从缓存获取 JSON
            String cachedJson = stringRedisTemplate.opsForValue().get(Objects.requireNonNull(cacheKey));
            if (cachedJson != null) {
                log.info("缓存命中 - Key: {}", cacheKey);
                return deserializeFromCache(cachedJson, joinPoint);
            }
        } catch (Exception e) {
            log.warn("从缓存获取数据失败，Key: {}", cacheKey, e);
        }

        // 缓存未命中，执行原方法
        Object result = joinPoint.proceed();

        // 将结果序列化为 JSON 存入缓存
        if (result != null) {
            try {
                String json = objectMapper.writeValueAsString(result);
                stringRedisTemplate.opsForValue().set(Objects.requireNonNull(cacheKey), Objects.requireNonNull(json), expire, TimeUnit.SECONDS);
                log.info("数据已缓存 - Key: {}, 过期时间: {} 秒", cacheKey, expire);
            } catch (Exception e) {
                log.warn("缓存数据失败，Key: {}", cacheKey, e);
            }
        }

        return result;
    }

    /**
     * 将缓存的 JSON 按方法返回类型反序列化为正确的 Java 对象
     * 支持普通类型（如 Book）和泛型类型（如 PageVO&lt;BookItemVO&gt;）
     */
    private Object deserializeFromCache(String json, ProceedingJoinPoint joinPoint) throws Exception {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Type genericReturnType = signature.getMethod().getGenericReturnType();

        if (genericReturnType instanceof Class<?>) {
            // 简单返回类型：Book, Order 等
            return objectMapper.readValue(json, (Class<?>) genericReturnType);
        } else if (genericReturnType instanceof ParameterizedType) {
            // 泛型返回类型：PageVO<BookItemVO>, Result<PageVO<Order>> 等
            JavaType javaType = objectMapper.getTypeFactory().constructType(genericReturnType);
            return objectMapper.readValue(json, javaType);
        }

        return objectMapper.readValue(json, Object.class);
    }

    /**
     * 处理更新/删除操作 - 清除缓存
     */
    private Object handleUpdateDelete(ProceedingJoinPoint joinPoint, String cacheKey) throws Throwable {
        try {
            // 清除缓存（支持通配符 key）
            var keys = stringRedisTemplate.keys(cacheKey + "*");
            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
                log.info("缓存已清除 - Key 前缀: {}, 数量: {}", cacheKey, keys.size());
            }
        } catch (Exception e) {
            log.warn("清除缓存失败，Key: {}", cacheKey, e);
        }

        // 执行原方法
        return joinPoint.proceed();
    }

    /**
     * 处理插入操作 - 执行插入后写入单对象缓存，并清除列表/分页缓存
     */
    private Object handleInsert(ProceedingJoinPoint joinPoint, String cacheKey, long expire) throws Throwable {
        Object result = joinPoint.proceed();

        try {
            invalidateCollectionCaches(cacheKey);
            cacheInsertResult(cacheKey, result, expire);
        } catch (Exception e) {
            log.warn("处理插入缓存失败，Key: {}", cacheKey, e);
        }

        return result;
    }

    /**
     * INSERT 后清理分页/列表缓存，例如 book:page:*、book:list:*
     */
    private void invalidateCollectionCaches(String cacheKey) {
        String basePrefix = getBasePrefix(cacheKey);
        deleteByPattern(basePrefix + "page:*");
        deleteByPattern(basePrefix + "list:*");
    }

    /**
     * INSERT 如果返回对象非空，则尝试写回单对象缓存
     */
    private void cacheInsertResult(String cacheKey, Object result, long expire) {
        if (result == null || isCollectionCacheKey(cacheKey)) {
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(result);
            stringRedisTemplate.opsForValue().set(Objects.requireNonNull(cacheKey), Objects.requireNonNull(json), expire, TimeUnit.SECONDS);
            log.info("插入结果已缓存 - Key: {}, 过期时间: {} 秒", cacheKey, expire);
        } catch (Exception e) {
            log.warn("缓存插入结果失败，Key: {}", cacheKey, e);
        }
    }

    private void deleteByPattern(String pattern) {
        var keys = stringRedisTemplate.keys(Objects.requireNonNull(pattern));
        if (keys != null && !keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
            log.info("集合缓存已清除 - Pattern: {}, 数量: {}", pattern, keys.size());
        }
    }

    private boolean isCollectionCacheKey(String cacheKey) {
        return cacheKey.contains(":page:") || cacheKey.contains(":list:");
    }

    private String getBasePrefix(String cacheKey) {
        if (cacheKey.contains(":page:")) {
            return cacheKey.substring(0, cacheKey.indexOf(":page:") + 1);
        }
        if (cacheKey.contains(":list:")) {
            return cacheKey.substring(0, cacheKey.indexOf(":list:") + 1);
        }

        int secondColonIndex = cacheKey.indexOf(':', cacheKey.indexOf(':') + 1);
        if (secondColonIndex > 0) {
            return cacheKey.substring(0, secondColonIndex + 1);
        }

        int firstColonIndex = cacheKey.indexOf(':');
        return firstColonIndex >= 0 ? cacheKey.substring(0, firstColonIndex + 1) : cacheKey;
    }

    /**
     * 解析缓存 key
     * 最终 key = keyPrefix + keySpEl (SpEL 表达式解析结果)
     * 当 useSpEl = false 时，直接返回 keyPrefix
     */
    private String resolveCacheKey(String keyPrefix, String keySpEl, ProceedingJoinPoint joinPoint, boolean useSpEl) {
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
                context.setVariable(Objects.requireNonNull(paramNames[i]), args[i]);
            }

            // 解析 SpEL 动态表达式
            String dynamicPart = Objects.requireNonNull(spelParser.parseExpression(keySpEl).getValue(context, String.class));
            return keyPrefix + dynamicPart;
        } catch (Exception e) {
            log.warn("SpEL 表达式解析失败，keyPrefix: {}, keySpEl: {}", keyPrefix, keySpEl, e);
            return keyPrefix;
        }
    }
}
