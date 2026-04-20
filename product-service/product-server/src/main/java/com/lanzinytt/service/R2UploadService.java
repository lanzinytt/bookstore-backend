package com.lanzinytt.service;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.lanzinytt.properties.R2Properties;
import com.lanzinytt.vo.PresignedUrlVO;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.S3Configuration;

/**
 * R2文件上传服务
 * 用于生成预签名URL，支持前端直接上传文件到Cloudflare R2
 */
@Service
@Slf4j
@ConditionalOnProperty(prefix = "r2", name = "account-id")
public class R2UploadService {
    
    @Autowired
    private R2Properties r2Properties;
    
    /**
     * 生成图书封面上传的预签名URL
     * 
     * @param originalFilename 原始文件名（用于获取扩展名）
     * @param contentType 内容类型（如 image/jpeg）
     * @return 包含上传URL和访问URL的PresignedUrlVO
     */
    public PresignedUrlVO generateBookCoverUploadUrl(String originalFilename, String contentType) {
        try {
            // 提取文件扩展名
            String ext = getFileExtension(originalFilename);
            
            // 生成唯一的文件名：books/timestamp-uuid.ext
            String key = String.format("books/%d-%s.%s", 
                System.currentTimeMillis(), 
                UUID.randomUUID().toString(), 
                ext);
            
            log.info("生成R2预签名URL，目标key: {}", key);
            
            // 构建R2端点（不包含 bucket name，SDK 会自动处理）
            String endpoint = String.format("https://%s%s", 
                r2Properties.getAccountId(), 
                r2Properties.getEndpointDomain());
            
            // 创建预签名请求
            try (S3Presigner presigner = S3Presigner.builder()
                    .region(Region.of("auto")) // R2必须使用auto区域
                    .endpointOverride(java.net.URI.create(endpoint))
                    .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(
                            r2Properties.getAccessKeyId(),
                            r2Properties.getSecretAccessKey()
                        )
                    ))
                    .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(false) // 使用 virtual-hosted style，不启用 path style
                        .build())
                    .build()) {
                
                PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                        .bucket(r2Properties.getBucketName())
                        .key(key)
                        .contentType(contentType)
                        .build();
                
                PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                        .signatureDuration(java.time.Duration.ofSeconds(r2Properties.getPresignedUrlExpiration()))
                        .putObjectRequest(putObjectRequest)
                        .build();
                
                PresignedPutObjectRequest presignedRequest = presigner.presignPutObject(presignRequest);
                String uploadUrl = presignedRequest.url().toString();
                
                log.info("预签名URL生成成功。上传URL有效期: {} 秒", r2Properties.getPresignedUrlExpiration());
                
                return PresignedUrlVO.builder()
                        .uploadUrl(uploadUrl)
                        .expiresIn(r2Properties.getPresignedUrlExpiration())
                        .build();
                
            }
        } catch (Exception e) {
            log.error("生成R2预签名URL失败", e);
            throw new RuntimeException("生成上传URL失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 提取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "bin";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}
