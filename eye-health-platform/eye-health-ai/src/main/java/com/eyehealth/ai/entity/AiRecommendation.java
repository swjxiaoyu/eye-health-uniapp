package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * AI推荐实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_recommendation")
public class AiRecommendation extends BaseEntity {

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
     * 推荐商品ID（如果有）
     */
    private Long goodsId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品价格
     */
    private BigDecimal goodsPrice;

    /**
     * 商品图片
     */
    private String goodsImage;

    /**
     * 推荐理由
     */
    private String reason;

    /**
     * 优先级
     */
    private Integer priority;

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

    // 推荐类型常量
    public static final String TYPE_PRODUCT = "product";
    public static final String TYPE_ADVICE = "advice";
    public static final String TYPE_EXERCISE = "exercise";
    public static final String TYPE_DIET = "diet";
}

