package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.EyeHealthRecord;
import com.eyehealth.ai.mapper.EyeHealthRecordMapper;
import com.eyehealth.ai.service.EyeHealthRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 眼健康记录服务实现类
 */
@Service
@Slf4j
public class EyeHealthRecordServiceImpl extends ServiceImpl<EyeHealthRecordMapper, EyeHealthRecord> implements EyeHealthRecordService {

    @Override
    public List<EyeHealthRecord> getRecentRecords(Long userId, int days) {
        try {
            log.info("获取用户最近的眼健康记录，用户ID: {}, 天数: {}", userId, days);
            
            LocalDateTime startTime = LocalDateTime.now().minusDays(days);
            
            LambdaQueryWrapper<EyeHealthRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(EyeHealthRecord::getUserId, userId)
                    .ge(EyeHealthRecord::getRecordTime, startTime)
                    .orderByDesc(EyeHealthRecord::getRecordTime);
            
            List<EyeHealthRecord> records = list(queryWrapper);
            log.info("获取到 {} 条记录", records.size());
            return records;
            
        } catch (Exception e) {
            log.error("获取眼健康记录失败，用户ID: {}", userId, e);
            return List.of();
        }
    }

    @Override
    public Map<String, Object> getRecordStatistics(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("获取眼健康记录统计，用户ID: {}, 时间范围: {} - {}", userId, startTime, endTime);
            
            LambdaQueryWrapper<EyeHealthRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(EyeHealthRecord::getUserId, userId)
                    .ge(EyeHealthRecord::getRecordTime, startTime)
                    .le(EyeHealthRecord::getRecordTime, endTime);
            
            List<EyeHealthRecord> records = list(queryWrapper);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalRecords", records.size());
            stats.put("visionTestCount", records.stream().filter(r -> "vision_test".equals(r.getRecordType())).count());
            stats.put("fatigueCount", records.stream().filter(r -> "eye_fatigue".equals(r.getRecordType())).count());
            stats.put("usageCount", records.stream().filter(r -> "usage_duration".equals(r.getRecordType())).count());
            
            return stats;
            
        } catch (Exception e) {
            log.error("获取记录统计失败，用户ID: {}", userId, e);
            return new HashMap<>();
        }
    }

    @Override
    public Map<String, Object> analyzeUsageHabits(Long userId, int days) {
        try {
            log.info("分析用眼习惯，用户ID: {}, 天数: {}", userId, days);
            
            List<EyeHealthRecord> records = getRecentRecords(userId, days);
            
            List<EyeHealthRecord> usageRecords = records.stream()
                    .filter(r -> "usage_duration".equals(r.getRecordType()))
                    .collect(Collectors.toList());
            
            Map<String, Object> habits = new HashMap<>();
            if (!usageRecords.isEmpty()) {
                double avgDuration = usageRecords.stream()
                        .mapToInt(r -> r.getUsageDuration() != null ? r.getUsageDuration() : 0)
                        .average()
                        .orElse(0.0);
                habits.put("averageUsageDuration", avgDuration);
                habits.put("totalUsageTime", usageRecords.stream().mapToInt(r -> r.getUsageDuration() != null ? r.getUsageDuration() : 0).sum());
            } else {
                habits.put("averageUsageDuration", 0.0);
                habits.put("totalUsageTime", 0);
            }
            
            return habits;
            
        } catch (Exception e) {
            log.error("分析用眼习惯失败，用户ID: {}", userId, e);
            return new HashMap<>();
        }
    }
}







