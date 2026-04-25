package com.lanzinytt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单提交响应VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单提交响应")
public class OrderSubmitVO {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单状态（0=待支付，1=已支付，2=已发货，3=已收货）")
    private Integer status;

    @Schema(description = "提交时间戳")
    private Long timestamp;

    @Schema(description = "订单确认信息")
    private String message;
}
