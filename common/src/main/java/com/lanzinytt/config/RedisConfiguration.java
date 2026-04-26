package com.lanzinytt.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import lombok.extern.slf4j.Slf4j;

/**
 * Redis 配置类
 * 自动配置 RedisTemplate，支持 JSON 序列化
 */
@Configuration
@Slf4j
public class RedisConfiguration {

    @Bean
    @ConditionalOnProperty(name = "spring.data.redis.host")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        log.info("Redis 已启用，正在初始化 RedisTemplate...");

        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        // 使用 GenericJackson2JsonRedisSerializer 序列化 value
        // 相比 Jackson2JsonRedisSerializer，它会自动在 JSON 中保存 @class 类型信息
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // key 采用 String 的序列化方式
        redisTemplate.setKeySerializer(stringSerializer);
        // value 采用 GenericJackson 的序列化方式
        redisTemplate.setValueSerializer(jsonSerializer);

        // Hash key 采用 String 的序列化方式
        redisTemplate.setHashKeySerializer(stringSerializer);
        // Hash value 采用 GenericJackson 的序列化方式
        redisTemplate.setHashValueSerializer(jsonSerializer);

        redisTemplate.afterPropertiesSet();

        log.info("RedisTemplate 初始化完成");
        return redisTemplate;
    }
}
