package com.eyehealth.upload.util;

import com.eyehealth.upload.config.MinioConfig;
import io.minio.*;
import io.minio.http.Method;
import io.minio.errors.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * MinIO 工具类
 */
@Slf4j
@Component
public class MinioUtil {
    
    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final String bucketName = "eye";
    
    @Autowired
    public MinioUtil(MinioClient minioClient, MinioConfig minioConfig) {
        this.minioClient = minioClient;
        this.minioConfig = minioConfig;
    }
    
    /**
     * 上传文件
     * 
     * @param file 文件
     * @param folder 文件夹名称（如：goods-reviews）
     * @return 文件URL
     */
    public String uploadFile(MultipartFile file, String folder) {
        try {
            // 确保 bucket 存在
            ensureBucketExists(bucketName);
            
            // 生成文件名
            String fileName = generateFileName(file.getOriginalFilename());
            String objectName = folder + "/" + fileName;
            
            // 获取文件输入流
            InputStream inputStream = file.getInputStream();
            
            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            
            // 生成预签名URL（有效期为7天）用于访问私有文件
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(604800) // 7天有效期（秒）
                            .build()
            );
            
            log.info("文件上传成功: {}", url);
            
            return url;
            
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除文件
     * 
     * @param url 文件URL
     */
    public void deleteFile(String url) {
        try {
            // 从URL中提取对象名称
            String objectName = extractObjectNameFromUrl(url);
            
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            
            log.info("文件删除成功: {}", url);
            
        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 确保 bucket 存在
     */
    private void ensureBucketExists(String bucketName) {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("创建 bucket: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("检查 bucket 失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 生成文件名
     */
    private String generateFileName(String originalFilename) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String extension = "";
        
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        return timestamp + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
    }
    
    /**
     * 从URL中提取对象名称
     * 支持普通URL和预签名URL
     */
    private String extractObjectNameFromUrl(String url) {
        try {
            // 去除查询参数（预签名URL可能包含）
            String cleanUrl = url.split("\\?")[0];
            
            // 查找bucket后面的路径
            // 格式: http://host:port/bucket/object 或 /bucket/object
            int bucketIndex = cleanUrl.indexOf("/" + bucketName + "/");
            if (bucketIndex != -1) {
                return cleanUrl.substring(bucketIndex + bucketName.length() + 2);
            }
        } catch (Exception e) {
            log.error("从URL提取对象名称失败: {}", e.getMessage());
        }
        return url;
    }
}

