package com.eyehealth.upload.util;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * MinIO工具类
 */
@Slf4j
@Component
public class MinioUtil {

    @Value("${minio.endpoint:http://localhost:9000}")
    private String endpoint;

    @Value("${minio.accessKey:minioadmin}")
    private String accessKey;

    @Value("${minio.secretKey:minioadmin}")
    private String secretKey;

    @Value("${minio.bucketName:eye-health}")
    private String bucketName;

    private MinioClient minioClient;

    /**
     * 获取MinioClient实例
     */
    private MinioClient getMinioClient() {
        if (minioClient == null) {
            minioClient = MinioClient.builder()
                    .endpoint(endpoint)
                    .credentials(accessKey, secretKey)
                    .build();
        }
        return minioClient;
    }

    /**
     * 确保bucket存在
     */
    private void ensureBucketExists() throws Exception {
        MinioClient client = getMinioClient();
        boolean found = client.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!found) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            log.info("创建bucket: {}", bucketName);
        }
    }

    /**
     * 上传文件
     */
    public String uploadFile(MultipartFile file, String folder) throws Exception {
        ensureBucketExists();

        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = folder + "/" + new SimpleDateFormat("yyyy/MM/dd").format(new Date()) 
                + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

        // 上传文件
        MinioClient client = getMinioClient();
        try (InputStream inputStream = file.getInputStream()) {
            client.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
        }

        // 返回文件URL
        String url = endpoint + "/" + bucketName + "/" + fileName;
        log.info("文件上传成功: {}", url);
        return url;
    }

    /**
     * 删除文件
     */
    public void deleteFile(String url) throws Exception {
        if (url == null || url.isEmpty()) {
            throw new IllegalArgumentException("文件URL不能为空");
        }

        // 从URL中提取对象名称
        String objectName = extractObjectNameFromUrl(url);
        if (objectName == null || objectName.isEmpty()) {
            throw new IllegalArgumentException("无法从URL中提取对象名称: " + url);
        }

        MinioClient client = getMinioClient();
        client.removeObject(RemoveObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .build());

        log.info("文件删除成功: {}", objectName);
    }

    /**
     * 从URL中提取对象名称
     */
    private String extractObjectNameFromUrl(String url) {
        try {
            // 格式: http://localhost:9000/bucket-name/folder/file.ext
            String prefix = endpoint + "/" + bucketName + "/";
            if (url.startsWith(prefix)) {
                return url.substring(prefix.length());
            }
            // 如果URL不包含完整路径，尝试直接使用
            if (url.contains(bucketName + "/")) {
                int index = url.indexOf(bucketName + "/");
                return url.substring(index + bucketName.length() + 1);
            }
            return url;
        } catch (Exception e) {
            log.error("提取对象名称失败: {}", e.getMessage());
            return null;
        }
    }
}







