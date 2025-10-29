package com.eyehealth.goods.dto;

import lombok.Data;

import java.util.List;

/**
 * 商品评价DTO
 */
@Data
public class GoodsReviewDTO {
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 商品ID
     */
    private Long goodsId;
    
    /**
     * 评分(1-5)
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String comment;
    
    /**
     * 评价标签列表
     */
    private List<String> tags;
    
    /**
     * 评价图片列表
     */
    private List<String> images;
}

