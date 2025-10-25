package com.eyehealth.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视力检测记录实体类
 */
@Data
@TableName("vision_test_record")
public class VisionTestRecord {
    
    /**
     * 记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 健康档案ID
     */
    private Long profileId;
    
    /**
     * 检测类型
     */
    private String testType;
    
    /**
     * 左眼结果
     */
    private String leftEyeResult;
    
    /**
     * 右眼结果
     */
    private String rightEyeResult;
    
    /**
     * 检测结果JSON
     */
    private String testResult;
    
    /**
     * 检测时间
     */
    private LocalDateTime testTime;
    
    /**
     * 备注
     */
    private String notes;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}
