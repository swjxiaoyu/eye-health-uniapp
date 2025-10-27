package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * AI推荐记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_recommendation")
public class AiRecommendation extends BaseEntity {
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 推荐类型：product/advice/exercise/diet
     */
    @TableField("recommendation_type")
    private String recommendationType;
    
    /**
     * 推荐内容
     */
    @TableField("content")
    private String content;
    
    /**
     * 推荐商品ID（如果是商品推荐）
     */
    @TableField("goods_id")
    private Long goodsId;
    
    /**
     * 推荐商品名称
     */
    @TableField("goods_name")
    private String goodsName;
    
    /**
     * 推荐商品价格
     */
    @TableField("goods_price")
    private BigDecimal goodsPrice;
    
    /**
     * 推荐商品图片
     */
    @TableField("goods_image")
    private String goodsImage;
    
    /**
     * 推荐理由
     */
    @TableField("reason")
    private String reason;
    
    /**
     * 推荐分数 1-10
     */
    @TableField("score")
    private Integer score;
    
    /**
     * 是否已查看
     */
    @TableField("is_viewed")
    private Boolean isViewed;
    
    /**
     * 是否已采纳
     */
    @TableField("is_adopted")
    private Boolean isAdopted;
    
    // 推荐类型常量
    public static final String TYPE_PRODUCT = "product";
    public static final String TYPE_ADVICE = "advice";
    public static final String TYPE_EXERCISE = "exercise";
    public static final String TYPE_DIET = "diet";
}
