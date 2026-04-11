package com.lanzinytt.vo;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "请求邀请码时返回数据格式")
public class ShareCodeVO {
    @Schema(description = "邀请码")
    private String code;

    @Schema(description = "邀请过期时间")
    private LocalDateTime expiresAt;

    @Schema(description = "可用状态")
    private boolean status;
}
