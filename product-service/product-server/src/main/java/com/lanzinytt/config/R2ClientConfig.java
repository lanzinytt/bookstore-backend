package com.lanzinytt.config;

import java.net.URI;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lanzinytt.properties.R2Properties;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * R2客户端配置类
 * 初始化AWS S3预签名客户端用于Cloudflare R2
 */
@Configuration
@ConditionalOnProperty(prefix = "r2", name = "account-id")
@Slf4j
public class R2ClientConfig {
    
    @Bean
    public S3Presigner s3Presigner(R2Properties r2Properties) {
        log.info("开始构建R2预签名客户端");
        
        return S3Presigner.builder()
                .region(Region.of("auto")) // R2必须使用auto区域
                .endpointOverride(buildEndpoint(r2Properties))
                .credentialsProvider(StaticCredentialsProvider.create(buildCredentials(r2Properties)))
                .serviceConfiguration(buildS3Configuration())
                .build();
    }

    private URI buildEndpoint(R2Properties r2Properties) {
        return URI.create(String.format("https://%s%s",
                r2Properties.getAccountId(),
                r2Properties.getEndpointDomain()));
    }

    private AwsBasicCredentials buildCredentials(R2Properties r2Properties) {
        return AwsBasicCredentials.create(
                r2Properties.getAccessKeyId(),
                r2Properties.getSecretAccessKey());
    }

    private S3Configuration buildS3Configuration() {
        return S3Configuration.builder()
                .pathStyleAccessEnabled(false) // 使用 virtual-hosted style，不启用 path style
                .build();
    }
}
