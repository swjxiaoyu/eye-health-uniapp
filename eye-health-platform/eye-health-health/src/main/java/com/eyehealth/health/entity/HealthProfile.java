package com.eyehealth.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 健康档案实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("health_profile")
public class HealthProfile extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 档案名称
     */
    private String name;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 性别 0-未知 1-男 2-女
     */
    private Integer gender;
    
    /**
     * 身高(cm)
     */
    private BigDecimal height;
    
    /**
     * 体重(kg)
     */
    private BigDecimal weight;
    
    /**
     * 左眼视力
     */
    private BigDecimal leftEyeVision;
    
    /**
     * 右眼视力
     */
    private BigDecimal rightEyeVision;
    
    /**
     * 眼压
     */
    private BigDecimal eyePressure;
    
    /**
     * 眼部疾病史
     */
    private String eyeDiseases;
    
    /**
     * 用药情况
     */
    private String medications;
    
    /**
     * 过敏史
     */
    private String allergies;
    
    /**
     * 备注
     */
    private String notes;
}

