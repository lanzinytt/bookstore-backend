package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图书库存更新DTO
 * 用于订单服务调用产品服务更新库存
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "图书库存更新DTO")
public class BookStockUpdateDTO {

    @Schema(description = "图书ID")
    private Long bookId;

    @Schema(description = "销售数量（正数）")
    private Integer quantity;

    @Schema(description = "订单ID（用于事务追踪）")
    private Long orderId;
}
