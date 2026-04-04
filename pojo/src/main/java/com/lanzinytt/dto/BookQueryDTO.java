package com.lanzinytt.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "搜索书本")
public class BookQueryDTO {
    @Schema(description = "标题模糊搜索")
    private String titleLike;
    
    @Schema(description = "作者模糊搜索")
    private String authorLike;
    
    @Schema(description = "分类列表")
    private List<Long> categoryIdList;
    
    @Schema(description = "出版商列表")
    private List<Long> publisherIdList;
    
    @Schema(description = "页数")
    private Integer page;
    
    @Schema(description = "页大小")
    private Integer pageSize;
    
    @Schema(description = "排序方法")
    // TODO Const记录
    private Integer sortByMethod;
}
