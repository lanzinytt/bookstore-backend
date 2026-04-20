package com.lanzinytt.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预签名URL返回对象
 * 用于前端获取R2文件上传的签名URL
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "R2预签名URL响应")
public class PresignedUrlVO {
    
    @Schema(description = "上传URL - 前端使用此URL进行PUT请求上传文件")
    private String uploadUrl;
    @Schema(description = "URL过期时间（秒）")
    @JsonProperty("expires_in")
    private Integer expiresIn;
}
