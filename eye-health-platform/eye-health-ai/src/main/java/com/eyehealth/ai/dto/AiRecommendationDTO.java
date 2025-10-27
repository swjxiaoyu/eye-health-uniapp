package com.eyehealth.ai.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI推荐DTO
 */
@Data
public class AiRecommendationDTO {
    
    /**
     * 推荐ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 推荐类型
     */
    private String recommendationType;
    
    /**
     * 推荐内容
     */
    private String content;
    
    /**
     * 推荐商品ID
     */
    private Long goodsId;
    
    /**
     * 推荐商品名称
     */
    private String goodsName;
    
    /**
     * 推荐商品价格
     */
    private BigDecimal goodsPrice;
    
    /**
     * 推荐商品图片
     */
    private String goodsImage;
    
    /**
     * 推荐理由
     */
    private String reason;
    
    /**
     * 推荐分数
     */
    private Integer score;
    
    /**
     * 是否已查看
     */
    private Boolean isViewed;
    
    /**
     * 是否已采纳
     */
    private Boolean isAdopted;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}
