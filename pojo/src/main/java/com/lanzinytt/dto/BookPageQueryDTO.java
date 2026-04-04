package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "分页查询参数")
public class BookPageQueryDTO {
    @Schema(description = "标题")
    private String title;
    
    @Schema(description = "作者")
    private String author;
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "出版商ID")
    private Long publisherId;
    
    @Schema(description = "当前页码", example = "1")
    private Long page;

    @Schema(description = "每页数量", example = "10")
    private Long pageSize;
}
