package com.eyehealth.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.ai.entity.AiRecommendation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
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
    
    /**
     * 查询用户最近的推荐记录（用于读取优先策略）
     * @param userId 用户ID
     * @param recommendationType 推荐类型
     * @param hours 时间范围（小时数，如24表示24小时内）
     * @return 推荐列表
     */
    List<AiRecommendation> selectRecentRecommendations(@Param("userId") Long userId,
                                                        @Param("recommendationType") String recommendationType,
                                                        @Param("hours") Integer hours);
    
    /**
     * 查询是否存在相同的推荐记录（用于去重）
     * @param userId 用户ID
     * @param goodsId 商品ID（可为null）
     * @param recommendationType 推荐类型
     * @param dateStart 日期开始时间（当天0点）
     * @param dateEnd 日期结束时间（当天23:59:59）
     * @return 推荐记录
     */
    AiRecommendation selectExistingRecommendation(@Param("userId") Long userId,
                                                   @Param("goodsId") Long goodsId,
                                                   @Param("recommendationType") String recommendationType,
                                                   @Param("dateStart") LocalDateTime dateStart,
                                                   @Param("dateEnd") LocalDateTime dateEnd);
    
    /**
     * 清理过期的推荐记录
     * @param days 保留天数（如30表示删除30天前的记录）
     * @return 删除的记录数
     */
    int deleteExpiredRecommendations(@Param("days") Integer days);
}
