package com.eyehealth.ai.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 眼健康分析DTO
 */
@Data
public class EyeHealthAnalysisDTO {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 分析类型
     */
    private String analysisType;
    
    /**
     * 分析日期
     */
    private LocalDate analysisDate;
    
    /**
     * 整体健康评分
     */
    private Integer healthScore;
    
    /**
     * 视力变化趋势
     */
    private String visionTrend;
    
    /**
     * 眼疲劳指数
     */
    private BigDecimal fatigueIndex;
    
    /**
     * 用眼习惯评分
     */
    private Integer usageHabitScore;
    
    /**
     * 护眼操完成率
     */
    private BigDecimal exerciseCompletionRate;
    
    /**
     * 风险等级
     */
    private String riskLevel;
    
    /**
     * 主要问题
     */
    private List<String> mainIssues;
    
    /**
     * 改善建议
     */
    private List<String> improvementSuggestions;
    
    /**
     * 详细分析结果
     */
    private String detailedAnalysis;
}
