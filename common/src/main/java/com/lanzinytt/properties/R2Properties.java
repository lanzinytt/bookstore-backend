package com.lanzinytt.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * R2配置属性类
 * Cloudflare R2 文件存储配置
 */
@Component
@ConfigurationProperties(prefix = "r2")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class R2Properties {
    
    /**
     * R2账户ID
     */
    private String accountId;
    
    /**
     * 访问密钥ID
     */
    private String accessKeyId;
    
    /**
     * 密钥
     */
    private String secretAccessKey;
    
    /**
     * 存储桶名称
     */
    private String bucketName;
    
    /**
     * 公开域名（用于访问上传的文件）
     */
    private String publicDomain;
    
    /**
     * API端点域名后缀
     */
    private String endpointDomain;
    
    /**
     * 预签名URL过期时间（秒）
     */
    private Integer presignedUrlExpiration;
}
