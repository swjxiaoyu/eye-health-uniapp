package com.eyehealth.goods.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品评价实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("goods_review")
public class GoodsReview extends BaseEntity {
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 商品ID
     */
    private Long goodsId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 评分(1-5)
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String comment;
    
    /**
     * 评价标签，逗号分隔
     */
    private String tags;
    
    /**
     * 评价图片，JSON格式
     */
    private String images;
    
    /**
     * 状态 1-正常 0-删除
     */
    private Integer status;
}

