package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.EyeHealthRecord;
import com.eyehealth.ai.mapper.EyeHealthRecordMapper;
import com.eyehealth.ai.service.EyeHealthRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    public void recordVisionTest(Long userId, BigDecimal leftEyeVision, BigDecimal rightEyeVision, String notes) {
        try {
            log.info("记录视力检测结果，用户ID: {}, 左眼: {}, 右眼: {}", userId, leftEyeVision, rightEyeVision);
            
            EyeHealthRecord record = new EyeHealthRecord();
            record.setUserId(userId);
            record.setRecordType(EyeHealthRecord.TYPE_VISION_TEST);
            record.setLeftEyeVision(leftEyeVision);
            record.setRightEyeVision(rightEyeVision);
            record.setRecordTime(LocalDateTime.now());
            record.setNotes(notes);
            
            save(record);
            log.info("视力检测结果记录成功");
            
        } catch (Exception e) {
            log.error("记录视力检测结果失败，用户ID: {}", userId, e);
            throw new RuntimeException("记录视力检测结果失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void recordEyeFatigue(Long userId, Integer fatigueLevel, String symptoms) {
        try {
            log.info("记录眼疲劳程度，用户ID: {}, 疲劳等级: {}", userId, fatigueLevel);
            
            EyeHealthRecord record = new EyeHealthRecord();
            record.setUserId(userId);
            record.setRecordType(EyeHealthRecord.TYPE_EYE_FATIGUE);
            record.setFatigueLevel(fatigueLevel);
            record.setSymptoms(symptoms);
            record.setRecordTime(LocalDateTime.now());
            
            save(record);
            log.info("眼疲劳记录保存成功");
            
        } catch (Exception e) {
            log.error("记录眼疲劳程度失败，用户ID: {}", userId, e);
            throw new RuntimeException("记录眼疲劳程度失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void recordUsageTime(Long userId, Integer duration, String activity) {
        try {
            log.info("记录用眼时长，用户ID: {}, 时长: {}分钟", userId, duration);
            
            EyeHealthRecord record = new EyeHealthRecord();
            record.setUserId(userId);
            record.setRecordType(EyeHealthRecord.TYPE_USAGE_TIME);
            record.setUsageDuration(duration);
            record.setNotes(activity);
            record.setRecordTime(LocalDateTime.now());
            
            save(record);
            log.info("用眼时长记录保存成功");
            
        } catch (Exception e) {
            log.error("记录用眼时长失败，用户ID: {}", userId, e);
            throw new RuntimeException("记录用眼时长失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void recordEyeExercise(Long userId, Integer exerciseCount, String exerciseType) {
        try {
            log.info("记录护眼操完成情况，用户ID: {}, 完成次数: {}", userId, exerciseCount);
            
            EyeHealthRecord record = new EyeHealthRecord();
            record.setUserId(userId);
            record.setRecordType(EyeHealthRecord.TYPE_EYE_EXERCISE);
            record.setExerciseCount(exerciseCount);
            record.setNotes(exerciseType);
            record.setRecordTime(LocalDateTime.now());
            
            save(record);
            log.info("护眼操记录保存成功");
            
        } catch (Exception e) {
            log.error("记录护眼操完成情况失败，用户ID: {}", userId, e);
            throw new RuntimeException("记录护眼操完成情况失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<EyeHealthRecord> getRecentRecords(Long userId, int days) {
        try {
            log.info("获取用户最近的眼健康记录，用户ID: {}, 天数: {}", userId, days);
            
            // 计算开始时间
            LocalDateTime startTime = LocalDateTime.now().minusDays(days);
            
            // 调用Mapper查询最近记录
            List<EyeHealthRecord> records = baseMapper.selectRecentRecords(userId, startTime);
            
            log.info("获取到 {} 条眼健康记录", records.size());
            return records;
            
        } catch (Exception e) {
            log.error("获取用户眼健康记录失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public Map<String, Object> getRecordStatistics(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("获取眼健康记录统计，用户ID: {}, 开始时间: {}, 结束时间: {}", userId, startTime, endTime);
            
            // 获取指定时间范围内的记录
            List<EyeHealthRecord> records = baseMapper.selectRecentRecords(userId, startTime);
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalRecords", records.size());
            
            // 统计各类型记录数量
            long visionTests = records.stream().filter(r -> EyeHealthRecord.TYPE_VISION_TEST.equals(r.getRecordType())).count();
            long fatigueRecords = records.stream().filter(r -> EyeHealthRecord.TYPE_EYE_FATIGUE.equals(r.getRecordType())).count();
            long exerciseRecords = records.stream().filter(r -> EyeHealthRecord.TYPE_EYE_EXERCISE.equals(r.getRecordType())).count();
            long usageTimeRecords = records.stream().filter(r -> EyeHealthRecord.TYPE_USAGE_TIME.equals(r.getRecordType())).count();
            
            statistics.put("visionTests", visionTests);
            statistics.put("fatigueRecords", fatigueRecords);
            statistics.put("exerciseRecords", exerciseRecords);
            statistics.put("usageTimeRecords", usageTimeRecords);
            
            return statistics;
            
        } catch (Exception e) {
            log.error("获取眼健康记录统计失败，用户ID: {}", userId, e);
            return new HashMap<>();
        }
    }

    @Override
    public Map<String, Object> analyzeUsageHabits(Long userId, int days) {
        try {
            log.info("分析用眼习惯，用户ID: {}, 天数: {}", userId, days);
            
            // 获取最近记录
            List<EyeHealthRecord> records = getRecentRecords(userId, days);
            
            Map<String, Object> analysis = new HashMap<>();
            
            // 分析用眼时长
            List<EyeHealthRecord> usageRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_USAGE_TIME.equals(r.getRecordType()))
                .collect(Collectors.toList());
            
            if (!usageRecords.isEmpty()) {
                double avgUsageTime = usageRecords.stream()
                    .mapToInt(EyeHealthRecord::getUsageDuration)
                    .average()
                    .orElse(0.0);
                
                int maxUsageTime = usageRecords.stream()
                    .mapToInt(EyeHealthRecord::getUsageDuration)
                    .max()
                    .orElse(0);
                
                analysis.put("averageUsageTime", avgUsageTime);
                analysis.put("maxUsageTime", maxUsageTime);
            } else {
                analysis.put("averageUsageTime", 0);
                analysis.put("maxUsageTime", 0);
            }
            
            // 分析护眼操完成率
            List<EyeHealthRecord> exerciseRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_EYE_EXERCISE.equals(r.getRecordType()))
                .collect(Collectors.toList());
            
            double exerciseCompletionRate = exerciseRecords.size() / (double) days;
            analysis.put("exerciseCompletionRate", Math.min(1.0, exerciseCompletionRate));
            
            // 分析疲劳趋势
            List<EyeHealthRecord> fatigueRecords = records.stream()
                .filter(r -> EyeHealthRecord.TYPE_EYE_FATIGUE.equals(r.getRecordType()))
                .collect(Collectors.toList());
            
            if (!fatigueRecords.isEmpty()) {
                double avgFatigue = fatigueRecords.stream()
                    .mapToInt(EyeHealthRecord::getFatigueLevel)
                    .average()
                    .orElse(3.0);
                
                if (avgFatigue > 5) {
                    analysis.put("fatigueTrend", "上升");
                } else if (avgFatigue < 3) {
                    analysis.put("fatigueTrend", "下降");
                } else {
                    analysis.put("fatigueTrend", "稳定");
                }
            } else {
                analysis.put("fatigueTrend", "稳定");
            }
            
            return analysis;
            
        } catch (Exception e) {
            log.error("分析用眼习惯失败，用户ID: {}", userId, e);
            return new HashMap<>();
        }
    }
}
