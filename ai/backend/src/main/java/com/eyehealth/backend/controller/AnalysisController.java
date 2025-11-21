package com.eyehealth.backend.controller;

import com.eyehealth.backend.dto.AnalysisResponse;
import com.eyehealth.backend.service.AiServiceClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Eye Health Analysis API", description = "眼健康分析 API")
@Slf4j
public class AnalysisController {
    
    private final AiServiceClient aiServiceClient;
    
    public AnalysisController(AiServiceClient aiServiceClient) {
        this.aiServiceClient = aiServiceClient;
    }
    
    @PostMapping("/analyze")
    @Operation(summary = "分析眼睛图片", description = "上传眼睛图片，获取 AI 分析结果")
    public ResponseEntity<AnalysisResponse> analyzeImage(
            @RequestParam("image") MultipartFile image,
            @RequestHeader(value = "X-API-Key", required = false) String apiKey
    ) {
        try {
            log.info("Received image analysis request, file size: {} bytes", image.getSize());
            
            // 验证文件
            if (image.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            // 验证文件大小（10MB）
            if (image.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
            }
            
            // 验证文件类型
            String contentType = image.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().build();
            }
            
            // 调用 AI 服务
            AnalysisResponse response = aiServiceClient.analyzeImage(image);
            
            log.info("Analysis completed successfully, image_id: {}", response.getImage_id());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error analyzing image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务健康状态")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "healthy", "service", "backend"));
    }
}
