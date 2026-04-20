package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户插入或更改书本时传递数据")
public class BookDTO {
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "标题")
    private String title;
    
    @Schema(description = "作者")
    private String author;
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "出版商ID")
    private Long publisherId;
    
    @Schema(description = "价格")
    private Long price;
    
    @Schema(description = "库存")
    private Long stock;

    @Schema(description = "图书描述")
    private String description;

    @Schema(description = "图书封面图片URL")
    private String imageUrl;
}
