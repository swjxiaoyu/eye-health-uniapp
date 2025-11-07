package com.eyehealth.ai.tools;

import com.eyehealth.ai.service.EyeHealthAnalysisService;
import com.eyehealth.ai.service.EyeHealthRecordService;
import com.eyehealth.goods.service.GoodsService;
import com.eyehealth.goods.vo.GoodsVO;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 眼健康AI工具类
 * 提供眼健康相关的AI工具函数
 */
@Component
@Slf4j
public class EyeHealthTools {

    @Resource
    private EyeHealthAnalysisService eyeHealthAnalysisService;
    
    @Resource
    private EyeHealthRecordService eyeHealthRecordService;
    
    @Resource
    private GoodsService goodsService;

    /**
     * 获取用户的眼健康数据摘要
     */
    @Tool(description = "获取用户的眼健康数据摘要，包括健康评分、疲劳等级、用眼习惯等")
    public Map<String, Object> getEyeHealthData(@JsonProperty("userId") Long userId) {
        try {
            log.info("获取用户眼健康数据，用户ID: {}", userId);
            
            Map<String, Object> result = new HashMap<>();
            
            // 计算眼健康评分
            Integer healthScore = eyeHealthAnalysisService.calculateEyeHealthScore(userId);
            result.put("healthScore", healthScore);
            
            // 分析眼疲劳风险
            String fatigueRisk = eyeHealthAnalysisService.analyzeEyeFatigueRisk(userId);
            result.put("fatigueRisk", fatigueRisk);
            
            // 获取眼健康记录统计
            Map<String, Object> recordStats = eyeHealthRecordService.getRecordStatistics(
                userId, 
                java.time.LocalDateTime.now().minusDays(30),
                java.time.LocalDateTime.now()
            );
            result.put("recordStatistics", recordStats);
            
            // 获取用眼习惯分析
            Map<String, Object> usageHabits = eyeHealthRecordService.analyzeUsageHabits(userId, 30);
            result.put("usageHabits", usageHabits);
            
            return result;
            
        } catch (Exception e) {
            log.error("获取用户眼健康数据失败，用户ID: {}", userId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "获取眼健康数据失败: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 分析用户眼健康状况
     */
    @Tool(description = "分析用户眼健康状况，提供详细的分析报告和建议")
    public Map<String, Object> analyzeEyeHealth(@JsonProperty("userId")  Long userId, @JsonProperty("analysisType") String analysisType) {
        try {
            log.info("分析用户眼健康状况，用户ID: {}, 分析类型: {}", userId, analysisType);
            
            // 执行眼健康分析
            var analysis = eyeHealthAnalysisService.analyzeUserEyeHealth(userId, analysisType);
            
            Map<String, Object> result = new HashMap<>();
            result.put("healthScore", analysis.getHealthScore());
            result.put("visionTrend", analysis.getVisionTrend());
            result.put("fatigueIndex", analysis.getFatigueIndex());
            result.put("usageHabitScore", analysis.getUsageHabitScore());
            result.put("exerciseCompletionRate", analysis.getExerciseCompletionRate());
            result.put("riskLevel", analysis.getRiskLevel());
            result.put("mainIssues", analysis.getMainIssues());
            result.put("improvementSuggestions", analysis.getImprovementSuggestions());
            result.put("analysisDate", analysis.getAnalysisDate());
            
            return result;
            
        } catch (Exception e) {
            log.error("分析用户眼健康状况失败，用户ID: {}", userId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "眼健康分析失败: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 获取眼健康趋势分析
     */
    @Tool(description = "获取用户眼健康趋势分析，显示健康评分变化趋势")
    public Map<String, Object> getEyeHealthTrend(@JsonProperty("userId") Long userId, @JsonProperty("days") Integer days) {
        try {
            log.info("获取用户眼健康趋势，用户ID: {}, 天数: {}", userId, days);
            
            if (days == null || days < 1) {
                days = 30; // 默认30天
            }
            
            // 获取眼健康趋势数据
            var trendData = eyeHealthAnalysisService.getUserEyeHealthTrend(userId, days);
            
            Map<String, Object> result = new HashMap<>();
            result.put("trendData", trendData);
            result.put("days", days);
            result.put("dataCount", trendData.size());
            
            // 计算趋势变化
            if (trendData.size() >= 2) {
                var latest = trendData.get(trendData.size() - 1);
                var previous = trendData.get(trendData.size() - 2);
                
                int scoreChange = latest.getHealthScore() - previous.getHealthScore();
                result.put("scoreChange", scoreChange);
                result.put("trendDirection", scoreChange > 0 ? "改善" : (scoreChange < 0 ? "下降" : "稳定"));
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("获取眼健康趋势失败，用户ID: {}", userId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "获取眼健康趋势失败: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 生成眼健康建议
     */
    @Tool(description = "根据用户眼健康状况生成个性化建议")
    public Map<String, Object> generateEyeHealthAdvice(@JsonProperty("userId") Long userId) {
        try {
            log.info("生成眼健康建议，用户ID: {}", userId);
            
            // 生成个性化建议
            String advice = eyeHealthAnalysisService.generateEyeHealthAdvice(userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("advice", advice);
            result.put("userId", userId);
            result.put("generatedAt", LocalDate.now());
            
            return result;
            
        } catch (Exception e) {
            log.error("生成眼健康建议失败，用户ID: {}", userId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "生成眼健康建议失败: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 推荐护眼产品
     */
    @Tool(description = "根据用户眼健康状况推荐护眼产品")
    public Map<String, Object> recommendProducts(@JsonProperty("userId") Long userId, @JsonProperty("reason") String reason) {
        try {
            log.info("推荐护眼产品，用户ID: {}, 原因: {}", userId, reason);
            
            // 获取推荐商品
            List<GoodsVO> recommendedGoods = goodsService.getRecommendGoods(5);
            
            Map<String, Object> result = new HashMap<>();
            result.put("recommendedProducts", recommendedGoods);
            result.put("reason", reason);
            result.put("userId", userId);
            result.put("productCount", recommendedGoods.size());
            
            return result;
            
        } catch (Exception e) {
            log.error("推荐护眼产品失败，用户ID: {}", userId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "推荐护眼产品失败: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 搜索护眼产品
     */
    @Tool(description = "搜索特定护眼产品，支持关键词搜索")
    public Map<String, Object> searchProducts(@JsonProperty("keyword") String keyword, @JsonProperty("limit") Integer limit) {
        try {
            log.info("搜索护眼产品，关键词: {}, 限制: {}", keyword, limit);
            
            if (limit == null || limit < 1) {
                limit = 10; // 默认10个
            }
            
            // 搜索商品
            List<GoodsVO> searchResults = goodsService.searchGoods(keyword, 1, limit);
            
            Map<String, Object> result = new HashMap<>();
            result.put("searchResults", searchResults);
            result.put("keyword", keyword);
            result.put("resultCount", searchResults.size());
            
            return result;
            
        } catch (Exception e) {
            log.error("搜索护眼产品失败，关键词: {}", keyword, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "搜索护眼产品失败: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 获取眼健康统计数据
     */
    @Tool(description = "获取用户眼健康统计数据，包括评分统计、记录统计等")
    public Map<String, Object> getEyeHealthStatistics(@JsonProperty("userId") Long userId, @JsonProperty("days") Integer days) {
        try {
            log.info("获取眼健康统计数据，用户ID: {}, 天数: {}", userId, days);
            
            if (days == null || days < 1) {
                days = 30; // 默认30天
            }
            
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(days);
            
            // 获取统计数据
            Map<String, Object> statistics = eyeHealthAnalysisService.getEyeHealthStatistics(userId, startDate, endDate);
            
            Map<String, Object> result = new HashMap<>();
            result.put("statistics", statistics);
            result.put("userId", userId);
            result.put("period", days + "天");
            result.put("startDate", startDate);
            result.put("endDate", endDate);
            
            return result;
            
        } catch (Exception e) {
            log.error("获取眼健康统计数据失败，用户ID: {}", userId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "获取眼健康统计数据失败: " + e.getMessage());
            return errorResult;
        }
    }
}