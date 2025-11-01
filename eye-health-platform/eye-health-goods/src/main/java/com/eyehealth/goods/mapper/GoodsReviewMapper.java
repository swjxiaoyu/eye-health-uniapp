package com.eyehealth.goods.mapper;

import com.eyehealth.goods.entity.GoodsReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品评价Mapper
 */
@Mapper
public interface GoodsReviewMapper {
    
    /**
     * 插入评价
     */
    int insert(GoodsReview review);
    
    /**
     * 根据ID查询评价
     */
    GoodsReview selectById(@Param("id") Long id);
    
    /**
     * 根据订单ID查询评价列表
     */
    List<GoodsReview> selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据商品ID查询评价列表
     */
    List<GoodsReview> selectByGoodsId(@Param("goodsId") Long goodsId);
    
    /**
     * 根据用户ID查询评价列表
     */
    List<GoodsReview> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据订单ID和商品ID查询评价
     */
    GoodsReview selectByOrderIdAndGoodsId(@Param("orderId") Long orderId, @Param("goodsId") Long goodsId);
    
    /**
     * 更新评价
     */
    int updateById(GoodsReview review);
    
    /**
     * 删除评价
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 后台管理：分页查询评价列表
     */
    List<GoodsReview> selectList(@Param("keyword") String keyword,
                                 @Param("goodsId") Long goodsId,
                                 @Param("userId") Long userId,
                                 @Param("rating") Integer rating,
                                 @Param("offset") Integer offset,
                                 @Param("size") Integer size);
    
    /**
     * 后台管理：统计评价数量
     */
    int count(@Param("keyword") String keyword,
              @Param("goodsId") Long goodsId,
              @Param("userId") Long userId,
              @Param("rating") Integer rating);
}

