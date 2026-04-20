package com.lanzinytt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "图书封面上传请求")
public class BookCoverUploadRequestDTO {
    
    @Schema(description = "原始文件名，用于提取文件扩展名", example = "cover.jpg")
    private String filename;
    
    @Schema(description = "文件MIME类型", example = "image/jpeg")
    private String contentType;
}
