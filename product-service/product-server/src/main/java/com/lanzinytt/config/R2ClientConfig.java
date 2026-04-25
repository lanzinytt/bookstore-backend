package com.lanzinytt.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lanzinytt.properties.R2Properties;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

/**
 * R2客户端配置类
 * 初始化AWS S3客户端用于Cloudflare R2
 */
@Configuration
@ConditionalOnProperty(prefix = "r2", name = "account-id")
@Slf4j
public class R2ClientConfig {
    
    @Bean
    public S3Client s3Client(R2Properties r2Properties) {
        // 构建R2端点（不包含 bucket name，SDK 会自动处理）
        log.info("开始构建R2存储器Clinet");
        String endpoint = String.format("https://%s%s", 
            r2Properties.getAccountId(), 
            r2Properties.getEndpointDomain());
        
        return S3Client.builder()
                .region(Region.of("auto")) // R2必须使用auto区域
                .endpointOverride(java.net.URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(
                        r2Properties.getAccessKeyId(),
                        r2Properties.getSecretAccessKey()
                    )
                ))
                .serviceConfiguration(S3Configuration.builder()
                    .pathStyleAccessEnabled(false) // 使用 virtual-hosted style，不启用 path style
                    .build())
                .build();
    }
}
