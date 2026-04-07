package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单分页查询参数")
public class OrderQueryDTO {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "页数")
    private Integer page;

    @Schema(description = "页大小")
    private Integer pageSize;
}
