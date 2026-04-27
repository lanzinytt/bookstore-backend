package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "秒杀订单提交DTO")
public class SeckillOrderSubmitDTO {

    @Schema(description = "秒杀请求ID")
    private String requestId;

    @Schema(description = "秒杀活动ID")
    private Long activityId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "图书ID")
    private Long bookId;

    @Schema(description = "秒杀成交价（单位：分）")
    private Long seckillPrice;
}