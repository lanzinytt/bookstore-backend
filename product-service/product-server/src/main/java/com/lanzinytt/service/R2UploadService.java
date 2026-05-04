package com.lanzinytt.service;

import com.lanzinytt.vo.PresignedUrlVO;

/**
 * R2文件上传服务
 */
public interface R2UploadService {

    /**
     * 生成图书封面上传的预签名URL
     *
     * @param originalFilename 原始文件名
     * @param contentType 内容类型（如 image/jpeg）
     * @return 预签名URL信息
     */
    PresignedUrlVO generateBookCoverUploadUrl(String originalFilename, String contentType);
}
