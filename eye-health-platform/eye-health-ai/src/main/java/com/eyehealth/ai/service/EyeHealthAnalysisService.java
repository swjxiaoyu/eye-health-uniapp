package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.EyeHealthAnalysis;
import com.eyehealth.ai.entity.EyeHealthRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 眼健康分析服务接口
 */
public interface EyeHealthAnalysisService extends IService<EyeHealthAnalysis> {
    
    /**
     * 分析用户眼健康数据
     */
    EyeHealthAnalysis analyzeUserEyeHealth(Long userId, String analysisType);
    
    /**
     * 获取用户眼健康趋势
     */
    List<EyeHealthAnalysis> getUserEyeHealthTrend(Long userId, int days);
    
    /**
     * 生成眼健康建议
     */
    String generateEyeHealthAdvice(Long userId);
    
    /**
     * 计算眼健康评分
     */
    Integer calculateEyeHealthScore(Long userId);
    
    /**
     * 分析眼疲劳风险
     */
    String analyzeEyeFatigueRisk(Long userId);
    
    /**
     * 获取眼健康数据统计
     */
    Map<String, Object> getEyeHealthStatistics(Long userId, LocalDate startDate, LocalDate endDate);
}
