package com.lanzinytt.service.Impl;

import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.lanzinytt.properties.R2Properties;
import com.lanzinytt.service.R2UploadService;
import com.lanzinytt.vo.PresignedUrlVO;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

/**
 * R2文件上传服务实现
 * 用于生成预签名URL，支持前端直接上传文件到Cloudflare R2
 */
@Service
@Slf4j
@ConditionalOnProperty(prefix = "r2", name = "account-id")
public class R2UploadServiceImpl implements R2UploadService {

    private final R2Properties r2Properties;

    private final S3Presigner s3Presigner;

    public R2UploadServiceImpl(R2Properties r2Properties, S3Presigner s3Presigner) {
        this.r2Properties = r2Properties;
        this.s3Presigner = s3Presigner;
    }

    @Override
    public PresignedUrlVO generateBookCoverUploadUrl(String originalFilename, String contentType) {
        try {
            String ext = getFileExtension(originalFilename);

            String key = String.format("books/%d-%s.%s",
                    System.currentTimeMillis(),
                    UUID.randomUUID(),
                    ext);

            log.info("生成R2预签名URL，目标key: {}", key);

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(r2Properties.getBucketName())
                    .key(key)
                    .contentType(contentType)
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(java.time.Duration.ofSeconds(r2Properties.getPresignedUrlExpiration()))
                    .putObjectRequest(putObjectRequest)
                    .build();

            PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);
            String uploadUrl = presignedRequest.url().toString();

            log.info("预签名URL生成成功。上传URL有效期: {} 秒", r2Properties.getPresignedUrlExpiration());

            return PresignedUrlVO.builder()
                    .uploadUrl(uploadUrl)
                    .expiresIn(r2Properties.getPresignedUrlExpiration())
                    .build();
        } catch (Exception e) {
            log.error("生成R2预签名URL失败", e);
            throw new RuntimeException("生成上传URL失败: " + e.getMessage(), e);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "bin";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}