package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 眼健康记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("eye_health_record")
public class EyeHealthRecord extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 记录类型：vision_test/eye_fatigue/usage_duration/exercise
     */
    private String recordType;

    /**
     * 左眼视力
     */
    private String leftEyeVision;

    /**
     * 右眼视力
     */
    private String rightEyeVision;

    /**
     * 眼疲劳等级 1-5
     */
    private Integer fatigueLevel;

    /**
     * 用眼时长（分钟）
     */
    private Integer usageDuration;

    /**
     * 症状描述
     */
    private String symptoms;

    /**
     * 记录时间
     */
    private LocalDateTime recordTime;

    // 记录类型常量
    public static final String TYPE_VISION_TEST = "vision_test";
    public static final String TYPE_EYE_FATIGUE = "eye_fatigue";
    public static final String TYPE_USAGE_TIME = "usage_time";
    public static final String TYPE_EYE_EXERCISE = "eye_exercise";
}


