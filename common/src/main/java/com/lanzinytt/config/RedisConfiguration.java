package com.lanzinytt.config;

import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

/**
 * Redis 配置类
 * 缓存序列化由 CacheOperationAspect 中的独立 ObjectMapper 负责，
 * 使用 StringRedisTemplate 存储 JSON 字符串，避免 ClassCastException。
 * StringRedisTemplate 由 Spring Boot 自动配置。
 */
@Configuration
@Slf4j
public class RedisConfiguration {

}
