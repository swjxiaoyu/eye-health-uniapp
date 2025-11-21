package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 眼健康分析实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("eye_health_analysis")
public class EyeHealthAnalysis extends BaseEntity {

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
     * 健康评分 1-100
     */
    private Integer healthScore;

    /**
     * 视力趋势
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
    private String mainIssues;

    /**
     * 改善建议
     */
    private String improvementSuggestions;

    // 风险等级常量
    public static final String RISK_LOW = "low";
    public static final String RISK_MEDIUM = "medium";
    public static final String RISK_HIGH = "high";
}


