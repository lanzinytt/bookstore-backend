package com.lanzinytt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "图书分页列表项")
public class BookItemVO {
	@Schema(description = "图书ID")
	private Long id;

	@Schema(description = "标题")
	private String title;

	@Schema(description = "作者")
	private String author;

	@Schema(description = "分类ID")
	private Long categoryId;

	@Schema(description = "分类名称")
	private String categoryName;

	@Schema(description = "出版商ID")
	private Long publisherId;

	@Schema(description = "出版商名称")
	private String publisherName;

	@Schema(description = "价格")
	private Long price;

	@Schema(description = "库存")
	private Long stock;

	@Schema(description = "图书描述")
	private String description;

	@Schema(description = "图书封面图片URL")
	private String imageUrl;
}
