package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.EyeHealthAnalysis;
import com.eyehealth.ai.entity.EyeHealthRecord;
import com.eyehealth.ai.mapper.EyeHealthAnalysisMapper;
import com.eyehealth.ai.service.EyeHealthAnalysisService;
import com.eyehealth.ai.service.EyeHealthRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 眼健康分析服务实现类
 */
@Service
@Slf4j
public class EyeHealthAnalysisServiceImpl extends ServiceImpl<EyeHealthAnalysisMapper, EyeHealthAnalysis> implements EyeHealthAnalysisService {

    @Autowired
    private EyeHealthRecordService eyeHealthRecordService;

    @Override
    public EyeHealthAnalysis analyzeUserEyeHealth(Long userId, String analysisType) {
        try {
            log.info("开始分析用户眼健康数据，用户ID: {}, 分析类型: {}", userId, analysisType);
            
            // 获取用户最近的眼健康记录
            List<EyeHealthRecord> records = eyeHealthRecordService.getRecentRecords(userId, 30);
            
            // 创建分析结果
            EyeHealthAnalysis analysis = new EyeHealthAnalysis();
            analysis.setUserId(userId);
            analysis.setAnalysisType(analysisType);
            analysis.setAnalysisDate(LocalDate.now());
            
            // 计算健康评分
            Integer healthScore = calculateEyeHealthScore(userId);
            analysis.setHealthScore(healthScore);
            
            // 分析视力趋势
            String visionTrend = analyzeVisionTrend(records);
            analysis.setVisionTrend(visionTrend);
            
            // 计算眼疲劳指数
            BigDecimal fatigueIndex = calculateFatigueIndex(records);
            analysis.setFatigueIndex(fatigueIndex);
            
            // 计算用眼习惯评分
            Integer usageHabitScore = calculateUsageHabitScore(records);
            analysis.setUsageHabitScore(usageHabitScore);
            
            // 计算护眼操完成率
            BigDecimal exerciseCompletionRate = calculateExerciseCompletionRate(records);
            analysis.setExerciseCompletionRate(exerciseCompletionRate);
            
            // 评估风险等级
            String riskLevel = evaluateRiskLevel(healthScore, fatigueIndex);
            analysis.setRiskLevel(riskLevel);
            
            // 生成主要问题和改善建议
            List<String> mainIssues = identifyMainIssues(records, healthScore);
            analysis.setMainIssues(String.join(",", mainIssues));
            
            List<String> suggestions = generateImprovementSuggestions(mainIssues, riskLevel);
            analysis.setImprovementSuggestions(String.join(",", suggestions));
            
            // 保存分析结果
            save(analysis);
            
            log.info("眼健康分析完成，用户ID: {}, 健康评分: {}, 风险等级: {}", userId, healthScore, riskLevel);
            return analysis;
            
        } catch (Exception e) {
            log.error("眼健康分析失败，用户ID: {}", userId, e);
            throw new RuntimeException("眼健康分析失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<EyeHealthAnalysis> getUserEyeHealthTrend(Long userId, int days) {
        try {
            // TODO: 实现获取用户眼健康趋势
            log.info("获取用户眼健康趋势，用户ID: {}, 天数: {}", userId, days);
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("获取眼健康趋势失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public String generateEyeHealthAdvice(Long userId) {
        try {
            // TODO: 实现生成眼健康建议
            log.info("生成眼健康建议，用户ID: {}", userId);
            return "请保持良好的用眼习惯，定期进行视力检查，适当休息眼睛。";
        } catch (Exception e) {
            log.error("生成眼健康建议失败，用户ID: {}", userId, e);
            return "建议生成失败，请稍后重试。";
        }
    }

    @Override
    public Integer calculateEyeHealthScore(Long userId) {
        try {
            log.info("计算眼健康评分，用户ID: {}", userId);
            
            // 获取用户最近的眼健康记录
            List<EyeHealthRecord> records = eyeHealthRecordService.getRecentRecords(userId, 30);
            
            int baseScore = 70; // 基础分数
            
            // 根据视力检测记录计算分数
            List<EyeHealthRecord> visionRecords = records.stream()
                .filter(r -> "vision_test".equals(r.getRecordType()))
                .collect(Collectors.toList());
            
            if (!visionRecords.isEmpty()) {
                // 计算平均视力
                double avgVision = visionRecords.stream()
                    .mapToDouble(r -> calculateAverageVision(r.getLeftEyeVision(), r.getRightEyeVision()))
                    .average()
                    .orElse(1.0);
                
                // 视力评分 (1.0 = 100分, 0.8 = 80分, 0.6 = 60分)
                int visionScore = (int) (avgVision * 100);
                baseScore = Math.min(100, visionScore);
            }
            
            // 根据眼疲劳记录调整分数
            List<EyeHealthRecord> fatigueRecords = records.stream()
                .filter(r -> "eye_fatigue".equals(r.getRecordType()))
                .collect(Collectors.toList());
            
            if (!fatigueRecords.isEmpty()) {
                double avgFatigue = fatigueRecords.stream()
                    .mapToDouble(r -> r.getFatigueLevel() != null ? r.getFatigueLevel() : 3.0)
                    .average()
                    .orElse(3.0);
                
                // 疲劳等级越高，分数越低
                int fatiguePenalty = (int) ((avgFatigue - 3) * 10);
                baseScore = Math.max(0, baseScore - fatiguePenalty);
            }
            
            // 根据用眼时长调整分数
            List<EyeHealthRecord> usageRecords = records.stream()
                .filter(r -> "usage_time".equals(r.getRecordType()))
                .collect(Collectors.toList());
            
            if (!usageRecords.isEmpty()) {
                double avgUsageTime = usageRecords.stream()
                    .mapToDouble(r -> r.getUsageDuration() != null ? r.getUsageDuration() / 60.0 : 8.0) // 转换为小时
                    .average()
                    .orElse(8.0);
                
                // 用眼时长超过8小时扣分
                if (avgUsageTime > 8) {
                    int usagePenalty = (int) ((avgUsageTime - 8) * 5);
                    baseScore = Math.max(0, baseScore - usagePenalty);
                }
            }
            
            // 根据护眼操完成率加分
            List<EyeHealthRecord> exerciseRecords = records.stream()
                .filter(r -> "eye_exercise".equals(r.getRecordType()))
                .collect(Collectors.toList());
            
            if (!exerciseRecords.isEmpty()) {
                double completionRate = exerciseRecords.size() / 30.0; // 30天内完成率
                int exerciseBonus = (int) (completionRate * 20);
                baseScore = Math.min(100, baseScore + exerciseBonus);
            }
            
            return Math.max(0, Math.min(100, baseScore));
            
        } catch (Exception e) {
            log.error("计算眼健康评分失败，用户ID: {}", userId, e);
            return 70; // 默认评分
        }
    }

    @Override
    public String analyzeEyeFatigueRisk(Long userId) {
        try {
            // TODO: 实现眼疲劳风险分析
            log.info("分析眼疲劳风险，用户ID: {}", userId);
            return "中等风险";
        } catch (Exception e) {
            log.error("分析眼疲劳风险失败，用户ID: {}", userId, e);
            return "风险分析失败";
        }
    }

    @Override
    public Map<String, Object> getEyeHealthStatistics(Long userId, LocalDate startDate, LocalDate endDate) {
        try {
            // TODO: 实现眼健康数据统计
            log.info("获取眼健康统计，用户ID: {}, 开始日期: {}, 结束日期: {}", userId, startDate, endDate);
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalRecords", 0);
            statistics.put("averageScore", 0);
            statistics.put("riskLevel", "unknown");
            return statistics;
        } catch (Exception e) {
            log.error("获取眼健康统计失败，用户ID: {}", userId, e);
            return new HashMap<>();
        }
    }

    /**
     * 分析视力趋势
     */
    private String analyzeVisionTrend(List<EyeHealthRecord> records) {
        List<EyeHealthRecord> visionRecords = records.stream()
            .filter(r -> EyeHealthRecord.TYPE_VISION_TEST.equals(r.getRecordType()))
            .sorted((r1, r2) -> r1.getRecordTime().compareTo(r2.getRecordTime()))
            .collect(Collectors.toList());
        
        if (visionRecords.size() < 2) {
            return "数据不足";
        }
        
        // 计算最近两次视力检测的平均视力
        double recentVision = calculateAverageVision(
            visionRecords.get(visionRecords.size() - 1).getLeftEyeVision(),
            visionRecords.get(visionRecords.size() - 1).getRightEyeVision()
        );
        
        double previousVision = calculateAverageVision(
            visionRecords.get(visionRecords.size() - 2).getLeftEyeVision(),
            visionRecords.get(visionRecords.size() - 2).getRightEyeVision()
        );
        
        double change = recentVision - previousVision;
        
        if (change > 0.1) {
            return "改善";
        } else if (change < -0.1) {
            return "下降";
        } else {
            return "稳定";
        }
    }

    /**
     * 计算眼疲劳指数
     */
    private BigDecimal calculateFatigueIndex(List<EyeHealthRecord> records) {
        List<EyeHealthRecord> fatigueRecords = records.stream()
            .filter(r -> EyeHealthRecord.TYPE_EYE_FATIGUE.equals(r.getRecordType()))
            .collect(Collectors.toList());
        
        if (fatigueRecords.isEmpty()) {
            return new BigDecimal("3.0"); // 默认中等疲劳
        }
        
        double avgFatigue = fatigueRecords.stream()
            .mapToDouble(r -> r.getFatigueLevel() != null ? r.getFatigueLevel() : 3.0)
            .average()
            .orElse(3.0);
        
        return new BigDecimal(String.valueOf(avgFatigue));
    }

    /**
     * 计算用眼习惯评分
     */
    private Integer calculateUsageHabitScore(List<EyeHealthRecord> records) {
        int score = 100; // 基础分数
        
        // 分析用眼时长
        List<EyeHealthRecord> usageRecords = records.stream()
            .filter(r -> EyeHealthRecord.TYPE_USAGE_TIME.equals(r.getRecordType()))
            .collect(Collectors.toList());
        
        if (!usageRecords.isEmpty()) {
            double avgUsageTime = usageRecords.stream()
                .mapToDouble(r -> r.getUsageDuration() != null ? r.getUsageDuration() / 60.0 : 8.0)
                .average()
                .orElse(8.0);
            
            // 用眼时长评分
            if (avgUsageTime > 10) {
                score -= 30; // 超过10小时扣30分
            } else if (avgUsageTime > 8) {
                score -= 15; // 超过8小时扣15分
            }
        }
        
        // 分析护眼操完成情况
        List<EyeHealthRecord> exerciseRecords = records.stream()
            .filter(r -> EyeHealthRecord.TYPE_EYE_EXERCISE.equals(r.getRecordType()))
            .collect(Collectors.toList());
        
        if (!exerciseRecords.isEmpty()) {
            double completionRate = exerciseRecords.size() / 30.0; // 30天内完成率
            if (completionRate < 0.3) {
                score -= 20; // 完成率低于30%扣20分
            } else if (completionRate > 0.7) {
                score += 10; // 完成率高于70%加10分
            }
        }
        
        return Math.max(0, Math.min(100, score));
    }

    /**
     * 计算平均视力
     */
    private double calculateAverageVision(BigDecimal leftEyeVision, BigDecimal rightEyeVision) {
        if (leftEyeVision == null && rightEyeVision == null) {
            return 1.0; // 默认视力
        }
        
        if (leftEyeVision == null) {
            return rightEyeVision.doubleValue();
        }
        
        if (rightEyeVision == null) {
            return leftEyeVision.doubleValue();
        }
        
        return (leftEyeVision.doubleValue() + rightEyeVision.doubleValue()) / 2.0;
    }
    
    /**
     * 计算护眼操完成率
     */
    private BigDecimal calculateExerciseCompletionRate(List<EyeHealthRecord> records) {
        List<EyeHealthRecord> exerciseRecords = records.stream()
            .filter(r -> EyeHealthRecord.TYPE_EYE_EXERCISE.equals(r.getRecordType()))
            .collect(Collectors.toList());
        
        if (exerciseRecords.isEmpty()) {
            return new BigDecimal("0.0");
        }
        
        // 计算30天内的完成率
        double completionRate = exerciseRecords.size() / 30.0;
        return new BigDecimal(String.valueOf(Math.min(1.0, completionRate)));
    }

    /**
     * 评估风险等级
     */
    private String evaluateRiskLevel(Integer healthScore, BigDecimal fatigueIndex) {
        if (healthScore >= 80 && fatigueIndex.compareTo(new BigDecimal("3.0")) <= 0) {
            return EyeHealthAnalysis.RISK_LOW;
        } else if (healthScore >= 60 && fatigueIndex.compareTo(new BigDecimal("4.0")) <= 0) {
            return EyeHealthAnalysis.RISK_MEDIUM;
        } else {
            return EyeHealthAnalysis.RISK_HIGH;
        }
    }

    /**
     * 识别主要问题
     */
    private List<String> identifyMainIssues(List<EyeHealthRecord> records, Integer healthScore) {
        List<String> issues = new ArrayList<>();
        
        if (healthScore < 70) {
            issues.add("眼健康评分偏低");
        }
        
        // TODO: 根据记录数据识别更多问题
        if (issues.isEmpty()) {
            issues.add("暂无主要问题");
        }
        
        return issues;
    }

    /**
     * 生成改善建议
     */
    private List<String> generateImprovementSuggestions(List<String> mainIssues, String riskLevel) {
        List<String> suggestions = new ArrayList<>();
        
        if (mainIssues.contains("眼健康评分偏低")) {
            suggestions.add("建议增加护眼操练习");
            suggestions.add("注意用眼时间，适当休息");
        }
        
        if (EyeHealthAnalysis.RISK_HIGH.equals(riskLevel)) {
            suggestions.add("建议及时就医检查");
        }
        
        if (suggestions.isEmpty()) {
            suggestions.add("继续保持良好的用眼习惯");
        }
        
        return suggestions;
    }
}
