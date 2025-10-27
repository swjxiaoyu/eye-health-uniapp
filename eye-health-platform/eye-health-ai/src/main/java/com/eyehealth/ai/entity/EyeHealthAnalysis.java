package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 眼健康分析结果实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("eye_health_analysis")
public class EyeHealthAnalysis extends BaseEntity {
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 分析类型：daily/weekly/monthly/trend
     */
    @TableField("analysis_type")
    private String analysisType;
    
    /**
     * 分析日期
     */
    @TableField("analysis_date")
    private LocalDate analysisDate;
    
    /**
     * 整体健康评分 1-100
     */
    @TableField("health_score")
    private Integer healthScore;
    
    /**
     * 视力变化趋势
     */
    @TableField("vision_trend")
    private String visionTrend;
    
    /**
     * 眼疲劳指数
     */
    @TableField("fatigue_index")
    private BigDecimal fatigueIndex;
    
    /**
     * 用眼习惯评分
     */
    @TableField("usage_habit_score")
    private Integer usageHabitScore;
    
    /**
     * 护眼操完成率
     */
    @TableField("exercise_completion_rate")
    private BigDecimal exerciseCompletionRate;
    
    /**
     * 风险等级：low/medium/high
     */
    @TableField("risk_level")
    private String riskLevel;
    
    /**
     * 主要问题
     */
    @TableField("main_issues")
    private String mainIssues;
    
    /**
     * 改善建议
     */
    @TableField("improvement_suggestions")
    private String improvementSuggestions;
    
    /**
     * 分析结果JSON
     */
    @TableField("analysis_result")
    private String analysisResult;
    
    // 分析类型常量
    public static final String TYPE_DAILY = "daily";
    public static final String TYPE_WEEKLY = "weekly";
    public static final String TYPE_MONTHLY = "monthly";
    public static final String TYPE_TREND = "trend";
    
    // 风险等级常量
    public static final String RISK_LOW = "low";
    public static final String RISK_MEDIUM = "medium";
    public static final String RISK_HIGH = "high";
}
