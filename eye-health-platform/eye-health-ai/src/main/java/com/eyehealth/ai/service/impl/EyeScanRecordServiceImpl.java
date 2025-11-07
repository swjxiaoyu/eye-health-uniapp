package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.ChatSession;
import com.eyehealth.ai.entity.EyeScanRecord;
import com.eyehealth.ai.mapper.EyeScanRecordMapper;
import com.eyehealth.ai.service.ChatSessionService;
import com.eyehealth.ai.service.EyeScanRecordService;
import com.eyehealth.ai.service.SmartAgentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;

import java.util.List;

/**
 * 眼睛扫描记录服务实现类
 */
@Service
@Slf4j
public class EyeScanRecordServiceImpl extends ServiceImpl<EyeScanRecordMapper, EyeScanRecord> implements EyeScanRecordService {
    
    @Autowired
    private SmartAgentService smartAgentService;
    
    @Autowired
    private ChatSessionService chatSessionService;
    
    @Override
    public EyeScanRecord scanAndAnalyze(Long userId, String imageUrl) {
        try {
            log.info("开始扫描眼睛并分析，用户ID: {}, 图片URL: {}", userId, imageUrl);
            
            // 构建AI分析提示词
            String prompt = "请仔细分析这张眼睛的照片，识别可能存在的眼健康问题。请关注以下方面：\n" +
                    "1. 眼睛外观（红血丝、眼袋、黑眼圈等）\n" +
                    "2. 可能的症状（干涩、疲劳、发红等）\n" +
                    "3. 健康评分（1-100分）\n" +
                    "4. 风险等级（low/medium/high）\n" +
                    "5. 改善建议\n\n" +
                    "请以专业的医疗角度进行分析，但提醒这只是初步筛查，不能替代专业医生诊断。";
            
            // 调用AI进行多模态分析
            String analysisResult;
            try {
                // 调用AI分析
                analysisResult = smartAgentService.analyzeEyeImage(imageUrl, prompt);
            } catch (Exception e) {
                log.error("AI分析失败", e);
                analysisResult = "图片分析失败，请重新拍照或稍后重试。";
            }
            
            // 解析AI分析结果（简单解析，实际可以更复杂）
            Integer healthScore = extractHealthScore(analysisResult);
            String riskLevel = extractRiskLevel(analysisResult);
            String symptoms = extractSymptoms(analysisResult);
            String recommendations = extractRecommendations(analysisResult);
            
            // 创建或获取扫描会话
            ChatSession session = chatSessionService.findExistingSession(userId, ChatSession.SESSION_TYPE_SCAN);
            if (session == null) {
                session = chatSessionService.createSession(userId, "眼睛扫描分析", ChatSession.SESSION_TYPE_SCAN);
            }
            
            // 创建扫描记录
            EyeScanRecord record = new EyeScanRecord();
            record.setUserId(userId);
            record.setImageUrl(imageUrl);
            record.setAnalysisResult(analysisResult);
            record.setHealthScore(healthScore);
            record.setRiskLevel(riskLevel);
            record.setSymptoms(symptoms);
            record.setRecommendations(recommendations);
            record.setSessionId(session.getId());
            
            // 保存记录
            save(record);
            
            log.info("眼睛扫描分析完成，记录ID: {}, 健康评分: {}, 风险等级: {}", record.getId(), healthScore, riskLevel);
            return record;
            
        } catch (Exception e) {
            log.error("扫描眼睛并分析失败，用户ID: {}", userId, e);
            throw new RuntimeException("扫描分析失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<EyeScanRecord> getUserScanRecords(Long userId) {
        try {
            log.info("获取用户扫描记录列表，用户ID: {}", userId);
            
            LambdaQueryWrapper<EyeScanRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(EyeScanRecord::getUserId, userId)
                    .orderByDesc(EyeScanRecord::getCreatedTime);
            
            List<EyeScanRecord> records = list(queryWrapper);
            
            log.info("获取到 {} 条扫描记录", records.size());
            return records;
            
        } catch (Exception e) {
            log.error("获取用户扫描记录失败，用户ID: {}", userId, e);
            return new java.util.ArrayList<>();
        }
    }
    
    @Override
    public EyeScanRecord getScanRecordById(Long id) {
        try {
            log.info("获取扫描记录详情，记录ID: {}", id);
            return getById(id);
        } catch (Exception e) {
            log.error("获取扫描记录详情失败，记录ID: {}", id, e);
            return null;
        }
    }
    
    /**
     * 从AI分析结果中提取健康评分
     */
    private Integer extractHealthScore(String analysisResult) {
        try {
            // 简单提取，实际可以使用正则表达式或JSON解析
            if (analysisResult.contains("健康评分") || analysisResult.contains("评分")) {
                // 尝试提取数字
                String[] parts = analysisResult.split("[分|:]");
                for (String part : parts) {
                    try {
                        int score = Integer.parseInt(part.trim());
                        if (score >= 0 && score <= 100) {
                            return score;
                        }
                    } catch (NumberFormatException e) {
                        // 继续查找
                    }
                }
            }
            // 默认评分
            return 75;
        } catch (Exception e) {
            log.warn("提取健康评分失败", e);
            return 75;
        }
    }
    
    /**
     * 从AI分析结果中提取风险等级
     */
    private String extractRiskLevel(String analysisResult) {
        try {
            String lowerResult = analysisResult.toLowerCase();
            if (lowerResult.contains("高风险") || lowerResult.contains("high") || lowerResult.contains("严重")) {
                return EyeScanRecord.RISK_HIGH;
            } else if (lowerResult.contains("中等风险") || lowerResult.contains("medium") || lowerResult.contains("一般")) {
                return EyeScanRecord.RISK_MEDIUM;
            } else {
                return EyeScanRecord.RISK_LOW;
            }
        } catch (Exception e) {
            log.warn("提取风险等级失败", e);
            return EyeScanRecord.RISK_MEDIUM;
        }
    }
    
    /**
     * 从AI分析结果中提取症状
     */
    private String extractSymptoms(String analysisResult) {
        try {
            // 简单提取，实际可以更复杂
            if (analysisResult.contains("症状") || analysisResult.contains("问题")) {
                // 提取症状描述
                int start = analysisResult.indexOf("症状");
                int end = analysisResult.indexOf("\n", start);
                if (end == -1) end = Math.min(start + 200, analysisResult.length());
                return analysisResult.substring(Math.max(0, start), end).trim();
            }
            return "未检测到明显症状";
        } catch (Exception e) {
            log.warn("提取症状失败", e);
            return "分析中";
        }
    }
    
    /**
     * 从AI分析结果中提取建议
     */
    private String extractRecommendations(String analysisResult) {
        try {
            // 简单提取，实际可以更复杂
            if (analysisResult.contains("建议") || analysisResult.contains("推荐")) {
                int start = analysisResult.indexOf("建议");
                if (start == -1) start = analysisResult.indexOf("推荐");
                int end = Math.min(start + 300, analysisResult.length());
                return analysisResult.substring(start, end).trim();
            }
            return "保持良好的用眼习惯，定期检查";
        } catch (Exception e) {
            log.warn("提取建议失败", e);
            return "保持良好的用眼习惯";
        }
    }
    
    /**
     * 检测URL的MIME类型
     */
    private MimeType detectMimeTypeFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return MimeTypeUtils.IMAGE_JPEG;
        }
        String lowerUrl = url.toLowerCase();
        if (lowerUrl.endsWith(".png")) {
            return MimeTypeUtils.IMAGE_PNG;
        } else if (lowerUrl.endsWith(".webp")) {
            return new MimeType("image", "webp");
        } else {
            return MimeTypeUtils.IMAGE_JPEG;
        }
    }
}

