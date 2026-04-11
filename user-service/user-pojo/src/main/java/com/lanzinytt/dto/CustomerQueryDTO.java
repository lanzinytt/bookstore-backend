package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "客户分页查询参数")
public class CustomerQueryDTO {

    @Schema(description = "账户ID")
    private Long accountId;

    @Schema(description = "页数")
    private Integer page;

    @Schema(description = "页大小")
    private Integer pageSize;
}
