package com.lanzinytt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "秒杀请求返回")
public class SeckillAttemptVO {

    @Schema(description = "请求ID")
    private String requestId;

    @Schema(description = "状态，见 SeckillStatusConstant.AttemptStatus")
    private String status;

    @Schema(description = "提示信息")
    private String message;
}
