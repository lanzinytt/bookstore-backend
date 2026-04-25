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
@Schema(description = "订单项目DTO")
public class OrderItemDTO {

    @Schema(description = "图书ID")
    private Long bookId;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "成交单价(单位：分)")
    private Long unitPrice;
}
