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
            log.info("获取用户眼健康趋势，用户ID: {}, 天数: {}", userId, days);

            // 计算开始日期
            LocalDate startDate = LocalDate.now().minusDays(days);

            // 查询指定时间范围内的分析记录
            List<EyeHealthAnalysis> analyses = lambdaQuery()
                .eq(EyeHealthAnalysis::getUserId, userId)
                .ge(EyeHealthAnalysis::getAnalysisDate, startDate)
                .orderByAsc(EyeHealthAnalysis::getAnalysisDate)
                .list();

            log.info("获取到 {} 条眼健康趋势记录", analyses.size());
            return analyses;

        } catch (Exception e) {
            log.error("获取眼健康趋势失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public String generateEyeHealthAdvice(Long userId) {
        try {
            log.info("生成眼健康建议，用户ID: {}", userId);

            // 获取用户最近的眼健康记录
            List<EyeHealthRecord> records = eyeHealthRecordService.getRecentRecords(userId, 30);

            // 计算健康评分
            Integer healthScore = calculateEyeHealthScore(userId);

            // 分析眼疲劳风险
            String fatigueRisk = analyzeEyeFatigueRisk(userId);

            // 生成个性化建议
            StringBuilder advice = new StringBuilder();

            // 基于健康评分的建议
            if (healthScore >= 80) {
                advice.append("您的眼健康状况良好！继续保持良好的用眼习惯。");
            } else if (healthScore >= 60) {
                advice.append("您的眼健康状况一般，建议适当调整用眼习惯。");
            } else {
                advice.append("您的眼健康状况需要关注，建议及时调整用眼习惯并考虑就医检查。");
            }

            // 基于疲劳风险的建议
            if ("高风险".equals(fatigueRisk)) {
                advice.append(" 检测到眼疲劳风险较高，建议：1）减少连续用眼时间；2）增加护眼操练习；3）适当使用护眼产品。");
            } else if ("中等风险".equals(fatigueRisk)) {
                advice.append(" 检测到中等眼疲劳风险，建议：1）每45分钟休息一次；2）定期进行护眼操；3）保持良好的作息。");
            } else {
                advice.append(" 眼疲劳风险较低，继续保持良好的用眼习惯。");
            }

            // 基于用眼习惯的建议
            List<EyeHealthRecord> usageRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_USAGE_TIME.equals(r.getRecordType()))
                .collect(Collectors.toList());

            if (!usageRecords.isEmpty()) {
                double avgUsageTime = usageRecords.stream()
                    .mapToDouble(r -> r.getUsageDuration() != null ? r.getUsageDuration() / 60.0 : 8.0)
                    .average()
                    .orElse(8.0);

                if (avgUsageTime > 10) {
                    advice.append(" 您的日均用眼时间过长，建议控制在8小时以内。");
                } else if (avgUsageTime > 8) {
                    advice.append(" 建议适当减少用眼时间，增加休息频率。");
                }
            }

            // 基于护眼操完成情况的建议
            List<EyeHealthRecord> exerciseRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_EYE_EXERCISE.equals(r.getRecordType()))
                .collect(Collectors.toList());

            if (exerciseRecords.isEmpty()) {
                advice.append(" 建议开始进行护眼操练习，每天至少2次。");
            } else if (exerciseRecords.size() < 15) {
                advice.append(" 建议增加护眼操练习频率，每天至少3次。");
            }

            return advice.toString();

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
            log.info("分析眼疲劳风险，用户ID: {}", userId);

            // 获取用户最近的眼健康记录
            List<EyeHealthRecord> records = eyeHealthRecordService.getRecentRecords(userId, 30);

            // 分析眼疲劳记录
            List<EyeHealthRecord> fatigueRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_EYE_FATIGUE.equals(r.getRecordType()))
                .collect(Collectors.toList());

            if (fatigueRecords.isEmpty()) {
                return "数据不足";
            }

            // 计算平均疲劳等级
            double avgFatigue = fatigueRecords.stream()
                .mapToDouble(r -> r.getFatigueLevel() != null ? r.getFatigueLevel() : 3.0)
                .average()
                .orElse(3.0);

            // 分析用眼时长
            List<EyeHealthRecord> usageRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_USAGE_TIME.equals(r.getRecordType()))
                .collect(Collectors.toList());

            double avgUsageTime = 8.0; // 默认8小时
            if (!usageRecords.isEmpty()) {
                avgUsageTime = usageRecords.stream()
                    .mapToDouble(r -> r.getUsageDuration() != null ? r.getUsageDuration() / 60.0 : 8.0)
                    .average()
                    .orElse(8.0);
            }

            // 分析护眼操完成情况
            List<EyeHealthRecord> exerciseRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_EYE_EXERCISE.equals(r.getRecordType()))
                .collect(Collectors.toList());

            double exerciseRate = exerciseRecords.size() / 30.0; // 30天内完成率

            // 风险评估逻辑
            int riskScore = 0;

            // 疲劳等级评分
            if (avgFatigue >= 7) {
                riskScore += 40; // 高疲劳
            } else if (avgFatigue >= 5) {
                riskScore += 20; // 中等疲劳
            }

            // 用眼时长评分
            if (avgUsageTime >= 12) {
                riskScore += 30; // 超长用眼
            } else if (avgUsageTime >= 10) {
                riskScore += 20; // 长用眼
            } else if (avgUsageTime >= 8) {
                riskScore += 10; // 正常用眼
            }

            // 护眼操完成率评分
            if (exerciseRate < 0.2) {
                riskScore += 20; // 很少做护眼操
            } else if (exerciseRate < 0.5) {
                riskScore += 10; // 偶尔做护眼操
            }

            // 风险等级判断
            if (riskScore >= 60) {
                return "高风险";
            } else if (riskScore >= 30) {
                return "中等风险";
            } else {
                return "低风险";
            }

        } catch (Exception e) {
            log.error("分析眼疲劳风险失败，用户ID: {}", userId, e);
            return "风险分析失败";
        }
    }

    @Override
    public Map<String, Object> getEyeHealthStatistics(Long userId, LocalDate startDate, LocalDate endDate) {
        try {
            log.info("获取眼健康统计，用户ID: {}, 开始日期: {}, 结束日期: {}", userId, startDate, endDate);

            // 获取指定时间范围内的眼健康记录
            List<EyeHealthRecord> records = eyeHealthRecordService.getRecentRecords(userId,
                (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate));

            Map<String, Object> statistics = new HashMap<>();

            // 基础统计
            statistics.put("totalRecords", records.size());
            statistics.put("startDate", startDate.toString());
            statistics.put("endDate", endDate.toString());

            // 各类型记录统计
            long visionTests = records.stream().filter(r -> EyeHealthRecord.TYPE_VISION_TEST.equals(r.getRecordType())).count();
            long fatigueRecords = records.stream().filter(r -> EyeHealthRecord.TYPE_EYE_FATIGUE.equals(r.getRecordType())).count();
            long exerciseRecords = records.stream().filter(r -> EyeHealthRecord.TYPE_EYE_EXERCISE.equals(r.getRecordType())).count();
            long usageTimeRecords = records.stream().filter(r -> EyeHealthRecord.TYPE_USAGE_TIME.equals(r.getRecordType())).count();

            statistics.put("visionTests", visionTests);
            statistics.put("fatigueRecords", fatigueRecords);
            statistics.put("exerciseRecords", exerciseRecords);
            statistics.put("usageTimeRecords", usageTimeRecords);

            // 健康评分统计
            List<EyeHealthAnalysis> analyses = lambdaQuery()
                .eq(EyeHealthAnalysis::getUserId, userId)
                .ge(EyeHealthAnalysis::getAnalysisDate, startDate)
                .le(EyeHealthAnalysis::getAnalysisDate, endDate)
                .list();

            if (!analyses.isEmpty()) {
                double avgScore = analyses.stream()
                    .mapToInt(EyeHealthAnalysis::getHealthScore)
                    .average()
                    .orElse(0.0);

                int maxScore = analyses.stream()
                    .mapToInt(EyeHealthAnalysis::getHealthScore)
                    .max()
                    .orElse(0);

                int minScore = analyses.stream()
                    .mapToInt(EyeHealthAnalysis::getHealthScore)
                    .min()
                    .orElse(0);

                statistics.put("averageScore", avgScore);
                statistics.put("maxScore", maxScore);
                statistics.put("minScore", minScore);

                // 风险等级统计
                long highRisk = analyses.stream().filter(a -> EyeHealthAnalysis.RISK_HIGH.equals(a.getRiskLevel())).count();
                long mediumRisk = analyses.stream().filter(a -> EyeHealthAnalysis.RISK_MEDIUM.equals(a.getRiskLevel())).count();
                long lowRisk = analyses.stream().filter(a -> EyeHealthAnalysis.RISK_LOW.equals(a.getRiskLevel())).count();

                statistics.put("highRiskCount", highRisk);
                statistics.put("mediumRiskCount", mediumRisk);
                statistics.put("lowRiskCount", lowRisk);

                // 主要风险等级
                String mainRiskLevel = "unknown";
                if (highRisk > mediumRisk && highRisk > lowRisk) {
                    mainRiskLevel = EyeHealthAnalysis.RISK_HIGH;
                } else if (mediumRisk > lowRisk) {
                    mainRiskLevel = EyeHealthAnalysis.RISK_MEDIUM;
                } else if (lowRisk > 0) {
                    mainRiskLevel = EyeHealthAnalysis.RISK_LOW;
                }
                statistics.put("riskLevel", mainRiskLevel);
            } else {
                statistics.put("averageScore", 0);
                statistics.put("maxScore", 0);
                statistics.put("minScore", 0);
                statistics.put("riskLevel", "unknown");
            }

            // 用眼习惯统计
            List<EyeHealthRecord> usageRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_USAGE_TIME.equals(r.getRecordType()))
                .collect(Collectors.toList());

            if (!usageRecords.isEmpty()) {
                double avgUsageTime = usageRecords.stream()
                    .mapToDouble(r -> r.getUsageDuration() != null ? r.getUsageDuration() / 60.0 : 8.0)
                    .average()
                    .orElse(8.0);

                int maxUsageTime = usageRecords.stream()
                    .mapToInt(r -> r.getUsageDuration() != null ? r.getUsageDuration() / 60 : 8)
                    .max()
                    .orElse(8);

                statistics.put("averageUsageTime", avgUsageTime);
                statistics.put("maxUsageTime", maxUsageTime);
            } else {
                statistics.put("averageUsageTime", 0);
                statistics.put("maxUsageTime", 0);
            }

            // 护眼操完成率统计
            long totalDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            double exerciseCompletionRate = exerciseRecords / (double) totalDays;
            statistics.put("exerciseCompletionRate", Math.min(1.0, exerciseCompletionRate));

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
    private double calculateAverageVision(String leftEyeVision, String rightEyeVision) {
        if ((leftEyeVision == null || leftEyeVision.trim().isEmpty()) && 
            (rightEyeVision == null || rightEyeVision.trim().isEmpty())) {
            return 1.0; // 默认视力
        }
        
        double left = 1.0;
        double right = 1.0;
        
        try {
            if (leftEyeVision != null && !leftEyeVision.trim().isEmpty()) {
                left = Double.parseDouble(leftEyeVision.trim());
            }
        } catch (NumberFormatException e) {
            log.warn("无法解析左眼视力值: {}", leftEyeVision);
        }
        
        try {
            if (rightEyeVision != null && !rightEyeVision.trim().isEmpty()) {
                right = Double.parseDouble(rightEyeVision.trim());
            }
        } catch (NumberFormatException e) {
            log.warn("无法解析右眼视力值: {}", rightEyeVision);
        }
        
        if (leftEyeVision == null || leftEyeVision.trim().isEmpty()) {
            return right;
        }
        
        if (rightEyeVision == null || rightEyeVision.trim().isEmpty()) {
            return left;
        }
        
        return (left + right) / 2.0;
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
