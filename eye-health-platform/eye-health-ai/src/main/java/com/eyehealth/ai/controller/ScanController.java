package com.eyehealth.ai.controller;

import com.eyehealth.ai.entity.EyeScanRecord;
import com.eyehealth.ai.service.EyeScanRecordService;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.upload.util.MinioUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 眼睛扫描控制器
 */
@RestController
@RequestMapping("/scan")
@Slf4j
public class ScanController {
    
    @Autowired
    private EyeScanRecordService eyeScanRecordService;
    
    @Autowired
    private MinioUtil minioUtil;
    
    /**
     * 扫描眼睛接口
     * 接收图片，上传到服务器，然后调用AI分析
     */
    @PostMapping("/eye")
    public ResultVO<Map<String, Object>> scanEye(
            @RequestParam Long userId,
            @RequestParam("file") MultipartFile file) {
        try {
            log.info("收到眼睛扫描请求，用户ID: {}", userId);
            
            if (userId == null) {
                return ResultVO.error("用户ID不能为空");
            }
            
            if (file == null || file.isEmpty()) {
                return ResultVO.error("请上传图片");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResultVO.error("仅支持图片上传");
            }
            
            // 上传图片到 MinIO
            log.info("开始上传图片到 MinIO，文件名: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());
            String imageUrl = minioUtil.uploadFile(file, "eye-scan");
            
            if (imageUrl == null || imageUrl.isEmpty()) {
                return ResultVO.error("图片上传失败");
            }
            
            log.info("图片上传成功，URL: {}", imageUrl);
            
            // 调用AI分析
            log.info("开始AI分析");
            EyeScanRecord record = eyeScanRecordService.scanAndAnalyze(userId, imageUrl);
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("recordId", record.getId());
            result.put("imageUrl", record.getImageUrl());
            result.put("analysisResult", record.getAnalysisResult());
            result.put("healthScore", record.getHealthScore());
            result.put("riskLevel", record.getRiskLevel());
            result.put("symptoms", record.getSymptoms());
            result.put("recommendations", record.getRecommendations());
            result.put("sessionId", record.getSessionId());
            result.put("createdTime", record.getCreatedTime());
            
            log.info("眼睛扫描分析完成，记录ID: {}", record.getId());
            return ResultVO.success(result);
            
        } catch (Exception e) {
            log.error("眼睛扫描失败，用户ID: {}", userId, e);
            return ResultVO.error("扫描失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户扫描记录列表
     */
    @GetMapping("/eye/history")
    public ResultVO<List<EyeScanRecord>> getScanHistory(@RequestParam Long userId) {
        try {
            log.info("获取用户扫描记录列表，用户ID: {}", userId);
            
            if (userId == null) {
                return ResultVO.error("用户ID不能为空");
            }
            
            List<EyeScanRecord> records = eyeScanRecordService.getUserScanRecords(userId);
            
            log.info("获取到 {} 条扫描记录", records.size());
            return ResultVO.success(records);
            
        } catch (Exception e) {
            log.error("获取扫描记录列表失败，用户ID: {}", userId, e);
            return ResultVO.error("获取记录列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取扫描记录详情
     */
    @GetMapping("/eye/{id}")
    public ResultVO<EyeScanRecord> getScanRecord(@PathVariable Long id) {
        try {
            log.info("获取扫描记录详情，记录ID: {}", id);
            
            EyeScanRecord record = eyeScanRecordService.getScanRecordById(id);
            
            if (record == null) {
                return ResultVO.error("记录不存在");
            }
            
            return ResultVO.success(record);
            
        } catch (Exception e) {
            log.error("获取扫描记录详情失败，记录ID: {}", id, e);
            return ResultVO.error("获取记录详情失败: " + e.getMessage());
        }
    }
}

