package com.lanzinytt.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Component
@ConfigurationProperties(prefix = "bookstore.jwt")
@Data
@Schema(description = "JWT属性超参")
public class JwtProperties {
    @Schema(description = "签名密码")
    private String SignSecretKey;

    @Schema(description = "签名过期时长")
    private long SignTtl;

    @Schema(description = "签名名称")
    private String SignTokenName;
}
