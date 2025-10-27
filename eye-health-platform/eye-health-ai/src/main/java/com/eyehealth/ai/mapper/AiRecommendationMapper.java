package com.eyehealth.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.ai.entity.AiRecommendation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI推荐Mapper接口
 */
@Mapper
public interface AiRecommendationMapper extends BaseMapper<AiRecommendation> {
    
    /**
     * 查询用户推荐历史
     */
    List<AiRecommendation> selectUserRecommendations(@Param("userId") Long userId, 
                                                     @Param("recommendationType") String recommendationType);
}
