package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.AiRecommendation;

import java.util.List;

/**
 * AI推荐服务接口
 */
public interface AiRecommendationService extends IService<AiRecommendation> {
    
    /**
     * 生成个性化产品推荐
     */
    List<AiRecommendation> generateProductRecommendations(Long userId);
    
    /**
     * 生成护眼建议
     */
    List<AiRecommendation> generateEyeCareAdvice(Long userId);
    
    /**
     * 生成护眼操推荐
     */
    List<AiRecommendation> generateExerciseRecommendations(Long userId);
    
    /**
     * 生成饮食建议
     */
    List<AiRecommendation> generateDietRecommendations(Long userId);
    
    /**
     * 获取用户推荐历史
     */
    List<AiRecommendation> getUserRecommendations(Long userId, String recommendationType);
    
    /**
     * 标记推荐为已查看
     */
    void markAsViewed(Long recommendationId);
    
    /**
     * 标记推荐为已采纳
     */
    void markAsAdopted(Long recommendationId);
    
    /**
     * 根据眼健康数据智能推荐
     */
    List<AiRecommendation> smartRecommendations(Long userId, String symptoms, Integer fatigueLevel);
    
    /**
     * 清理过期的推荐记录
     * @param days 保留天数（如30表示删除30天前的记录）
     * @return 删除的记录数
     */
    int cleanExpiredRecommendations(Integer days);
}
