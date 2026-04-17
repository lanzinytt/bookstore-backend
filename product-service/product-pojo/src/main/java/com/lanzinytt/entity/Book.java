package com.lanzinytt.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("book")
@Schema(description = "图书")
public class Book {
    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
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

    @Schema(description = "描述")
    private String description;

    @Schema(description = "图书封面图片URL")
    private String imageUrl;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
