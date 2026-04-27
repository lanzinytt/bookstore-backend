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
@Schema(description = "秒杀结果")
public class SeckillResultVO {

    @Schema(description = "请求ID")
    private String requestId;

    @Schema(description = "状态：QUEUEING/SUCCESS/FAILED")
    private String status;

    @Schema(description = "订单ID（成功时返回）")
    private Long orderId;

    @Schema(description = "失败原因")
    private String failReason;
}
