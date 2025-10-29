package com.eyehealth.goods.service;

import com.eyehealth.goods.dto.GoodsReviewDTO;
import com.eyehealth.goods.vo.GoodsReviewVO;

import java.util.List;

/**
 * 商品评价服务接口
 */
public interface GoodsReviewService {
    
    /**
     * 提交商品评价
     */
    GoodsReviewVO submitReview(Long userId, GoodsReviewDTO reviewDTO);
    
    /**
     * 获取订单的评价列表
     */
    List<GoodsReviewVO> getReviewsByOrderId(Long orderId);
    
    /**
     * 获取商品的评价列表
     */
    List<GoodsReviewVO> getReviewsByGoodsId(Long goodsId, Integer current, Integer size);
    
    /**
     * 获取用户的评价列表
     */
    List<GoodsReviewVO> getReviewsByUserId(Long userId);
    
    /**
     * 获取评价详情
     */
    GoodsReviewVO getReviewById(Long reviewId);
    
    /**
     * 删除评价
     */
    void deleteReview(Long reviewId);
}

