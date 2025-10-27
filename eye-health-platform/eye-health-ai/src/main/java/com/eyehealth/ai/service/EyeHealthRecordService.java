package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.EyeHealthRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 眼健康记录服务接口
 */
public interface EyeHealthRecordService extends IService<EyeHealthRecord> {
    
    /**
     * 记录视力检测结果
     */
    void recordVisionTest(Long userId, BigDecimal leftEyeVision, BigDecimal rightEyeVision, String notes);
    
    /**
     * 记录眼疲劳程度
     */
    void recordEyeFatigue(Long userId, Integer fatigueLevel, String symptoms);
    
    /**
     * 记录用眼时长
     */
    void recordUsageTime(Long userId, Integer duration, String activity);
    
    /**
     * 记录护眼操完成情况
     */
    void recordEyeExercise(Long userId, Integer exerciseCount, String exerciseType);
    
    /**
     * 获取用户最近的眼健康记录
     */
    List<EyeHealthRecord> getRecentRecords(Long userId, int days);
    
    /**
     * 获取用户眼健康记录统计
     */
    Map<String, Object> getRecordStatistics(Long userId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分析用眼习惯
     */
    Map<String, Object> analyzeUsageHabits(Long userId, int days);
}
