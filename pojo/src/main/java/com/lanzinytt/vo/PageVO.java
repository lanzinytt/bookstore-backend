package com.lanzinytt.vo;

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
@Schema(description = "分页返回数据")
public class PageVO<T> {
    @Schema(description = "当前页")
    private Long page;

    @Schema(description = "每页数量")
    private Long pageSize;

    @Schema(description = "总记录数")
    private Long total;

    @Schema(description = "总页数")
    private Long totalPages;

    @Schema(description = "分页数据列表")
    private List<T> list;
}
