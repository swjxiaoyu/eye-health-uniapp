package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 眼睛扫描记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("eye_scan_record")
public class EyeScanRecord extends BaseEntity {
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 扫描图片URL
     */
    @TableField("image_url")
    private String imageUrl;
    
    /**
     * AI分析结果
     */
    @TableField("analysis_result")
    private String analysisResult;
    
    /**
     * 健康评分 1-100
     */
    @TableField("health_score")
    private Integer healthScore;
    
    /**
     * 风险等级：low/medium/high
     */
    @TableField("risk_level")
    private String riskLevel;
    
    /**
     * 识别出的症状
     */
    @TableField("symptoms")
    private String symptoms;
    
    /**
     * 建议
     */
    @TableField("recommendations")
    private String recommendations;
    
    /**
     * 关联的聊天会话ID（用于后续对话）
     */
    @TableField("session_id")
    private Long sessionId;
    
    // 风险等级常量
    public static final String RISK_LOW = "low";
    public static final String RISK_MEDIUM = "medium";
    public static final String RISK_HIGH = "high";
}


