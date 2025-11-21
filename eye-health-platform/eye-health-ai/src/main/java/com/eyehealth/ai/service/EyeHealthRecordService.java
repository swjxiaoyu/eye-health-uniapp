package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.EyeHealthRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 眼健康记录服务接口
 */
public interface EyeHealthRecordService extends IService<EyeHealthRecord> {

    /**
     * 获取最近的记录
     */
    List<EyeHealthRecord> getRecentRecords(Long userId, int days);

    /**
     * 获取记录统计
     */
    Map<String, Object> getRecordStatistics(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 分析用眼习惯
     */
    Map<String, Object> analyzeUsageHabits(Long userId, int days);
}







