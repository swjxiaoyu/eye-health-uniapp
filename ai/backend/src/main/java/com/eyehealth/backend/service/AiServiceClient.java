package com.eyehealth.backend.service;

import com.eyehealth.backend.dto.AnalysisResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class AiServiceClient {
    
    @Value("${app.ai-service.url:http://ai-service:8000}")
    private String aiServiceUrl;
    
    @Value("${app.api.key:demo-api-key}")
    private String apiKey;
    
    private final RestTemplate restTemplate;
    
    public AiServiceClient() {
        this.restTemplate = new RestTemplate();
    }
    
    public AnalysisResponse analyzeImage(MultipartFile image) throws IOException {
        try {
            log.info("Sending image to AI service: {}", aiServiceUrl);
            
            // 创建临时文件
            File tempFile = File.createTempFile("upload-", "-" + image.getOriginalFilename());
            image.transferTo(tempFile);
            
            // 构建请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("X-API-Key", apiKey);
            
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("image", new FileSystemResource(tempFile));
            
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            
            // 发送请求
            ResponseEntity<AnalysisResponse> response = restTemplate.exchange(
                aiServiceUrl + "/api/v1/analyze",
                HttpMethod.POST,
                requestEntity,
                AnalysisResponse.class
            );
            
            // 清理临时文件
            tempFile.delete();
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("AI service response received successfully");
                return response.getBody();
            } else {
                log.error("AI service returned error: {}", response.getStatusCode());
                throw new RuntimeException("AI service returned error: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            log.error("Error calling AI service", e);
            throw new RuntimeException("Failed to analyze image: " + e.getMessage(), e);
        }
    }
}


