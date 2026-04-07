package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物流分页查询参数")
public class ShipmentQueryDTO {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "物流状态")
    private Integer status;

    @Schema(description = "页数")
    private Integer page;

    @Schema(description = "页大小")
    private Integer pageSize;
}
