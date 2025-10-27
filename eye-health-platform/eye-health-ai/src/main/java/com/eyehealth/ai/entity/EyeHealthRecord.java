package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 眼健康记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("eye_health_record")
public class EyeHealthRecord extends BaseEntity {
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 记录类型：vision_test/eye_fatigue/eye_exercise/usage_time
     */
    @TableField("record_type")
    private String recordType;
    
    /**
     * 左眼视力
     */
    @TableField("left_eye_vision")
    private BigDecimal leftEyeVision;
    
    /**
     * 右眼视力
     */
    @TableField("right_eye_vision")
    private BigDecimal rightEyeVision;
    
    /**
     * 眼疲劳程度 1-5级
     */
    @TableField("fatigue_level")
    private Integer fatigueLevel;
    
    /**
     * 用眼时长(分钟)
     */
    @TableField("usage_duration")
    private Integer usageDuration;
    
    /**
     * 护眼操完成次数
     */
    @TableField("exercise_count")
    private Integer exerciseCount;
    
    /**
     * 眼压
     */
    @TableField("eye_pressure")
    private BigDecimal eyePressure;
    
    /**
     * 症状描述
     */
    @TableField("symptoms")
    private String symptoms;
    
    /**
     * 记录时间
     */
    @TableField("record_time")
    private LocalDateTime recordTime;
    
    /**
     * 备注
     */
    @TableField("notes")
    private String notes;
    
    // 记录类型常量
    public static final String TYPE_VISION_TEST = "vision_test";
    public static final String TYPE_EYE_FATIGUE = "eye_fatigue";
    public static final String TYPE_EYE_EXERCISE = "eye_exercise";
    public static final String TYPE_USAGE_TIME = "usage_time";
}
