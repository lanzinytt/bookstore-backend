package com.lanzinytt.dto;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "提交订单DTO")
public class OrderSubmitDTO {

    @Schema(description = "账户ID")
    private Long customerId;

    @Schema(description = "订单日期 (ISO 8601格式)")
    private LocalDateTime orderDate;

    @Schema(description = "订单总金额 (单位：分)")
    private Long totalAmount;

    @Schema(description = "订单备注（可选）")
    private String remarks;

    @Schema(description = "收货地址（用于创建物流信息）")
    private String shippingAddress;

    @Schema(description = "订单项目数组")
    private List<OrderItemDTO> items;
}
